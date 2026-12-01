#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8080}"
for cmd in curl jq date; do command -v "$cmd" >/dev/null || { echo "Instale $cmd antes de executar."; exit 1; }; done
read -rp 'E-mail do administrador: ' EMAIL
read -rsp 'Senha: ' SENHA; echo
TMP=$(mktemp)
trap 'rm -f "$TMP"; unset SENHA TOKEN TOKEN_ALUNO' EXIT
TOKEN=$(curl -fsS "$BASE_URL/auth/login" -H 'Content-Type: application/json' -d "$(jq -n --arg e "$EMAIL" --arg s "$SENHA" '{email:$e,senha:$s}')" | jq -er '.accessToken')
export TOKEN BASE_URL
unset SENHA
OK=0; FAIL=0; SKIP=0
# Cada chamada preserva o corpo para extrair IDs ou investigar falhas.
req() {
  local method=$1 path=$2 expected=$3 label=$4 body=${5-} auth=${6-$TOKEN} code
  local -a args=(-sS --connect-timeout 10 --max-time 40 -o "$TMP" -w '%{http_code}' -X "$method")
  [[ -z "$auth" ]] || args+=(-H "Authorization: Bearer $auth")
  [[ -z "$body" ]] || args+=(-H 'Content-Type: application/json' -d "$body")
  if ! code=$(curl "${args[@]}" "$BASE_URL$path"); then code=000; fi
  if [[ "$code" == "$expected" ]]; then
    printf '[OK]   %s (%s)\n' "$label" "$code"; OK=$((OK+1)); return 0
  fi
  printf '[FALHA] %s: esperado %s, recebido %s\n' "$label" "$expected" "$code"
  cat "$TMP"; echo; FAIL=$((FAIL+1)); return 1
}
test_req() { req "$@" || true; }
id() { jq -er '.id | numbers' "$TMP"; }
slot() { jq -nc --arg d "$1" --arg i "$2" --arg f "$3" '{diaSemana:$d,horaInicio:$i,horaFim:$f}'; }
RUN="$(date +%Y%m%d%H%M%S)-$$"
# Datas futuras e coincidentes, com várias ocorrências de cada dia da semana.
D0=$(date -d '+7 days' +%F); D1=$(date -d '+14 days' +%F); D2=$(date -d '+100 days' +%F); D3=$(date -d '+107 days' +%F)
E0=$(date -d '+120 days' +%F); E1=$(date -d '+127 days' +%F); E2=$(date -d '+213 days' +%F); E3=$(date -d '+220 days' +%F)
req GET /usuarios/me 200 'Identificar administrador'
if ! jq -e '.papeis | index("ADMIN") != null' "$TMP" >/dev/null; then echo 'O usuário precisa possuir ADMIN.'; exit 1; fi
req POST /disciplinas 201 'Criar disciplina de teste' "$(jq -nc --arg n "QA Horarios $RUN" '{nome:$n}')"
DISC=$(id)
criar_prof() { req POST /usuarios 201 "Criar professor $1" "$(jq -nc --arg n "QA Professor $1 $RUN" --arg e "qa-prof-$1-$RUN@example.com" '{nome:$n,email:$e,papeis:["PROFESSOR"]}')"; }
criar_prof 1; P1=$(id); criar_prof 2; P2=$(id)
criar_turma() {
  local n=$1 a=$2 b=$3 c=$4 d=$5
  req POST /turmas 201 "Criar turma $n" "$(jq -nc --arg n "QA $n $RUN" --argjson disc "$DISC" --arg a "$a" --arg b "$b" --arg c "$c" --arg d "$d" '{nome:$n,disciplinaId:$disc,modalidade:"REMOTO",periodoLetivo:($b[0:4]+"/1"),tipoPeriodo:"SEMESTRE",turno:"NOTURNO",dataInicio:$a,dataInicioAulas:$b,dataFimAulas:$c,dataFim:$d,cargaHoraria:60,vagas:30}')"
}
criar_turma A "$D0" "$D1" "$D2" "$D3"; A=$(id)
criar_turma B "$D0" "$D1" "$D2" "$D3"; B=$(id)
criar_turma C "$D0" "$D1" "$D2" "$D3"; C=$(id)
criar_turma D "$E0" "$E1" "$E2" "$E3"; D=$(id)
criar_turma E "$D0" "$D1" "$D2" "$D3"; E=$(id)
for pair in "$A:$P1" "$B:$P1" "$C:$P2" "$D:$P1"; do
  req PUT "/turmas/${pair%:*}/professor" 200 "Vincular professor à turma ${pair%:*}" "$(jq -nc --argjson p "${pair#*:}" '{professorId:$p}')"
done
H="/turmas/$A/horarios"; HB="/turmas/$B/horarios"
req GET "$H" 200 'Listar grade vazia'
req POST "$H" 201 'Cadastrar segunda 19:00–19:45' "$(slot MONDAY 19:00 19:45)"; H1=$(id)
req POST "$H" 201 'Cadastrar horário consecutivo' "$(slot MONDAY 19:45 20:30)"; H2=$(id)
test_req POST "$H" 201 'Mesmo horário em outro dia' "$(slot WEDNESDAY 19:00 19:45)"
test_req GET "$H/$H1" 200 'Consultar horário'
test_req PATCH "$H/$H1" 200 'Mover horário para sexta' '{"diaSemana":"FRIDAY"}'
test_req PATCH "$H/$H1" 200 'Atualizar apenas término' '{"horaFim":"20:00"}'
test_req PATCH "$H/$H1" 200 'Atualização vazia não conflita consigo mesma' '{}'
test_req POST "$H" 400 'RN-09: início fora do padrão' "$(slot TUESDAY 19:03 19:45)"
test_req POST "$H" 400 'RN-09: término fora do padrão' "$(slot TUESDAY 19:00 19:47)"
test_req POST "$H" 400 'RN-09: segundos' "$(slot TUESDAY 19:00:30 19:45:30)"
test_req POST "$H" 400 'RN-09: frações de segundo' "$(slot TUESDAY 19:00:00.1 19:45)"
test_req POST "$H" 201 'RN-09: duração de 50 minutos' "$(slot TUESDAY 19:00 19:50)"
test_req POST "$H" 400 'RN-10: intervalo invertido' "$(slot THURSDAY 19:00 18:00)"
test_req POST "$H" 400 'RN-10: intervalo nulo' "$(slot THURSDAY 19:00 19:00)"
test_req PATCH "$H/$H1" 400 'RN-10: PATCH inválido' '{"horaFim":"18:00"}'
test_req POST "$H" 400 'RN-11: sobreposição parcial' "$(slot MONDAY 20:00 20:45)"
test_req POST "$H" 400 'RN-11: duplicidade' "$(slot MONDAY 19:45 20:30)"
test_req POST "$H" 400 'RN-11: intervalo englobante' "$(slot MONDAY 19:00 21:00)"
test_req POST "$H" 400 'RN-11: intervalo contido' "$(slot MONDAY 20:00 20:15)"
test_req PATCH "$H/$H1" 400 'RN-11: PATCH sobreposto' "$(slot MONDAY 20:00 20:45)"
test_req POST "$HB" 400 'RN-12: mesmo professor, mesmo horário' "$(slot MONDAY 19:45 20:30)"
test_req POST "$HB" 201 'RN-12: mesmo professor, horário consecutivo' "$(slot MONDAY 20:30 21:15)"
test_req POST "/turmas/$C/horarios" 201 'RN-12: professores distintos' "$(slot MONDAY 19:45 20:30)"
test_req POST "/turmas/$D/horarios" 201 'RN-12: mesmo professor, datas distintas' "$(slot MONDAY 19:45 20:30)"
test_req POST "/turmas/$E/horarios" 201 'RN-12: turma sem professor' "$(slot MONDAY 19:45 20:30)"
test_req GET /turmas/9223372036854775807/horarios 404 'Turma inexistente'
test_req GET "$H/9223372036854775807" 404 'Horário inexistente'
test_req GET "$HB/$H1" 404 'Horário pertence a outra turma'
test_req GET "$H" 401 'Sem autenticação' '' ''
test_req GET "$H" 401 'Token inválido' '' 'token-invalido'
# Teste de concorrência: os dois POST disputam exatamente o mesmo intervalo livre.
C1=$(mktemp); C2=$(mktemp)
for f in "$C1" "$C2"; do
  curl -sS --max-time 40 -o /dev/null -w '%{http_code}' -X POST "$BASE_URL$H" -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d "$(slot SATURDAY 10:00 10:45)" > "$f" &
done
wait || true
codes=$(printf '%s\n%s\n' "$(cat "$C1")" "$(cat "$C2")" | sort | paste -sd, -); rm -f "$C1" "$C2"
if [[ "$codes" == '201,400' ]]; then echo '[OK] Concorrência: apenas um cadastro'; OK=$((OK+1)); else echo "[FALHA] Concorrência: $codes"; FAIL=$((FAIL+1)); fi
test_req DELETE "$H/$H1" 204 'Excluir horário'
test_req GET "$H/$H1" 404 'Consultar horário excluído'
# Sem fluxo público de ativação automatizado, um token não-admin não pode ser fabricado.
if [[ -n "${TOKEN_ALUNO:-}" ]]; then test_req GET "$H" 403 'Usuário sem papel ADMIN' '' "$TOKEN_ALUNO"; else echo '[PULADO] 403: requer TOKEN_ALUNO de conta ativa'; SKIP=$((SKIP+1)); fi
printf '\nResultado: %s aprovados | %s falhas | %s pulados\n' "$OK" "$FAIL" "$SKIP"
printf 'Dados de teste preservados: disciplina=%s, turmas=%s,%s,%s,%s,%s, professores=%s,%s (prefixo QA, execução %s)\n' "$DISC" "$A" "$B" "$C" "$D" "$E" "$P1" "$P2" "$RUN"
(( FAIL == 0 ))
