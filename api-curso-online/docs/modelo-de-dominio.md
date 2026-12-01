# Modelo de domínio

## Entidades

Uma tabela por entidade (e uma para a coleção de papéis). A coluna **Regra** distingue o mapeamento persistente, as validações do DTO e as regras do service. Os enums persistidos são representados como texto.

### Usuario

Tabela: `usuario`.

Identidade institucional. Aluno, professor, coordenador e administrador são papéis do mesmo usuário, não entidades independentes.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `nome` | `String` | `nome` | sim | Nome do usuário |
| `email` | `String` | `email` | sim | Único |
| `papeis` | `Set<Papel>` | `usuario_papel` | não | Coleção de papéis, pode estar vazia |

Papéis: `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN`.

### Usuario.papeis

Tabela: `usuario_papel`.

Tabela de coleção de valores (`@ElementCollection`), sem entidade Java independente.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `usuario` | `Long` | `usuario_id` | sim | FK para usuario, parte da PK composta |
| `papel` | `Papel` | `papel` | sim | Enum textual, parte da PK composta |

### UsuarioCredencial

Tabela: `usuario_credencial`.

Credencial de acesso com chave primária compartilhada com o usuário.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `usuario_id` | sim | PK e FK para usuario, via @MapsId |
| `usuario` | `Usuario` | `usuario_id` | sim | Relacionamento 1:1 |
| `senhaHash` | `String` | `senha_hash` | sim | Hash da senha, nunca exposto na API |
| `tentativasFalhas` | `Integer` | `tentativas_falhas` | sim | Inicialmente 0 |
| `bloqueadoAte` | `Instant` | `bloqueado_ate` | não | Instante até o qual o acesso está bloqueado |

### UsuarioTotp

Tabela: `usuario_totp`.

Configuração opcional de autenticação em dois fatores (TOTP). A entidade compartilha a identidade do usuário; no banco, a FK exige uma credencial de acesso existente.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `usuario_id` | sim | PK compartilhada, via `@MapsId` |
| `usuario` | `Usuario` | `usuario_id` | sim | `@OneToOne(fetch = LAZY, optional = false)`; FK SQL para `usuario_credencial(usuario_id)` |
| `segredoCriptografado` | `String` | `segredo_criptografado` | sim | VARCHAR(255); segredo protegido por AES-256-GCM |
| `ultimoPasso` | `Long` | `ultimo_passo` | não | Último passo TOTP aceito; rejeita passos menores ou iguais |
| `configuradoEm` | `Instant` | `configurado_em` | sim | Instante de configuração |
| `ativadoEm` | `Instant` | `ativado_em` | não | Nulo enquanto não ativado; determina `isAtivo()` |

O método `preparar` substitui a configuração pendente e limpa `ativadoEm` e `ultimoPasso`. A configuração expira em dez minutos; a ativação exige um código válido. O segredo é disponibilizado ao usuário na configuração, junto com a URI e o QR Code SVG, mas não nas consultas de status. O TOTP usa seis dígitos, SHA-1 e passos de 30 segundos, com tolerância de um passo adjacente. A chave externa `TOTP_CHAVE` deve ser preservada; não é armazenada nesta tabela.

Quando ativo, o login por senha retorna um desafio JWT de cinco minutos, com escopo `segundo-fator`, em vez do token de acesso. Somente após validar o código é emitido um JWT com escopo `acesso`. O desafio não é uma entidade persistida; seu consumo único ainda não foi implementado. A desativação exige senha e código válidos e remove o registro TOTP. A FK da V008 possui `ON DELETE CASCADE` ao excluir a credencial.

**Distinção JPA/SQL:** `UsuarioTotp.usuario` aponta para `Usuario` em Java, enquanto a FK física aponta para `usuario_credencial`. O documento registra o mapeamento existente, sem propor uma migration adicional como se estivesse aplicada.

### OperacaoPendente

Tabela: `operacao_pendente`.

Operação pendente associada a um usuário, como criação de conta ou recuperação de senha.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK gerada pelo banco |
| `usuario` | `Usuario` | `usuario_id` | sim | Relacionamento N:1 |
| `tipoOperacao` | `TipoOperacao` | `tipo_operacao` | sim | `CRIACAO_CONTA` ou `RECUPERACAO_SENHA` |
| `senhaHash` | `String` | `senha_hash` | não | Hash de senha, quando aplicável |
| `codigoHash` | `String` | `codigo_hash` | não | Hash do código ainda válido |
| `expiraEm` | `Instant` | `expira_em` | sim | Expiração da solicitação |
| `tentativas` | `Integer` | `tentativas` | sim | Inicialmente 0 |
| `tentativasDesde` | `Instant` | `tentativas_desde` | não | Início da janela de tentativas |
| `enviosCodigo` | `Integer` | `envios_codigo` | sim | Envios de código na janela atual |
| `enviosDesde` | `Instant` | `envios_desde` | não | Início da janela de envios |
| `ultimoEnvioEm` | `Instant` | `ultimo_envio_em` | não | Limita a frequência de reenvio |
| `concluidoEm` | `Instant` | `concluido_em` | não | Instante de conclusão da operação |

O enum `TipoOperacao` contém `CRIACAO_CONTA` e `RECUPERACAO_SENHA` e é persistido como texto.

Ao concluir uma operação, os hashes de código e senha são limpos. O índice parcial `uk_operacao_pendente_ativa` garante uma operação não concluída por usuário e tipo.

### AvisoSegurancaEnvio

Tabela: `aviso_seguranca_envio`.

Histórico de avisos de segurança enviados a contas ativas, usado para limitar a frequência das notificações.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK gerada pelo banco |
| `usuario` | `Usuario` | `usuario_id` | sim | Relacionamento N:1 |
| `enviadoEm` | `Instant` | `enviado_em` | sim | Instante do envio |

### Curso

Tabela: `curso`.

Curso do catálogo institucional, criado em planejamento e publicado mediante as regras acadêmicas.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `nome` | `String` | `nome` | sim | Não vazio no DTO |
| `descricao` | `String` | `descricao` | não | TEXT |
| `grau` | `String` | `grau` | sim | Não vazio no DTO |
| `duracao` | `Integer` | `duracao` | sim | Positiva no DTO |
| `unidadeDuracao` | `EnumUnidadeDuracao` | `unidade_duracao` | sim | `DIA`, `SEMANA`, `MES` ou `ANO`; enum persistido como texto |
| `cargaHoraria` | `Integer` | `carga_horaria` | sim | Positiva no DTO |
| `dono` | `Usuario` | `dono_id` | sim | FK para usuario |
| `status` | `StatusCurso` | `status` | sim | Inicialmente EM_PLANEJAMENTO |

**RN-02:** a publicação exige que a soma das cargas horárias da grade seja igual à carga horária do curso. Divergências são permitidas durante o planejamento.

**RN-07:** a carga horária não pode exceder a duração convertida em horas. A conversão adotada é fixa: 1 dia = 24 horas, 1 semana = 168 horas, 1 mês = 720 horas (30 dias) e 1 ano = 8.760 horas (365 dias). O service aplica a regra no cadastro e no PATCH usando os valores finais do curso, inclusive quando o PATCH altera somente um dos campos.

A exclusão de curso é bloqueada quando uma disciplina da grade está ligada a uma turma, quando ainda há itens na grade ou quando há matrículas. Remova os itens pela rota da grade e preserve os registros acadêmicos antes de tentar remover o curso.

### Disciplina

Tabela: `disciplina`.

Disciplina reutilizável em diferentes cursos e turmas.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `nome` | `String` | `nome` | sim | Não vazio no DTO |
| `dono` | `Usuario` | `dono_id` | sim | FK para usuario |

### GradeCurso

Tabela: `grade_curso`.

Componente curricular que vincula disciplina e curso, com fase e carga horária próprias.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `curso` | `Curso` | `curso_id` | sim | FK para curso |
| `disciplina` | `Disciplina` | `disciplina_id` | sim | FK para disciplina; RN-01 por curso |
| `fase` | `Integer` | `fase` | sim | Positiva no DTO |
| `cargaHoraria` | `Integer` | `carga_horaria` | sim | Positiva no DTO |

**RN-01:** uma disciplina não pode integrar mais de uma vez a grade do mesmo curso, independentemente da fase e da publicação. A V002 não declara uma restrição UNIQUE para esse par; a RN-01 é aplicada no service, com consulta ao repository. Não documentar essa unicidade como constraint SQL existente.

A exclusão de um item da grade, ou a troca de sua disciplina, é bloqueada enquanto existir uma turma vinculada à mesma disciplina. Como `Turma` aponta para `Disciplina` e não para `GradeCurso`, essa verificação é feita pelo identificador da disciplina.

### CursoPermissao

Tabela: `curso_permissao`.

Permissão específica concedida a um coordenador sobre um curso.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `curso` | `Curso` | `curso_id` | sim | FK para curso |
| `usuario` | `Usuario` | `usuario_id` | sim | FK para usuario beneficiário |
| `permissao` | `TipoPermissaoCurso` | `permissao` | sim | Enum textual |
| `concedidoEm` | `Instant` | `concedido_em` | sim | Instante da concessão |
| `concedidoPor` | `Usuario` | `concedido_por_id` | sim | FK para usuario concedente |

Unicidade composta (`curso_id`, `usuario_id`, `permissao`) declarada em JPA. Permissões: `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR`, `REMOVER`.

### Turma

Tabela: `turma`.

Ocorrência de uma disciplina em um período letivo. O professor pode ser vinculado depois da criação.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `dono` | `Usuario` | `dono_id` | sim | FK para usuario |
| `nome` | `String` | `nome` | sim | Até 255 caracteres no DTO |
| `disciplina` | `Disciplina` | `disciplina_id` | sim | FK para disciplina |
| `professor` | `Usuario` | `professor_id` | não | FK para usuario |
| `modalidade` | `Modalidade` | `modalidade` | sim | EAD ou REMOTO |
| `periodoLetivo` | `String` | `periodo_letivo` | sim | Informado na requisição |
| `tipoPeriodo` | `EnumTipoPeriodoTurma` | `tipo_periodo` | sim | Enum textual |
| `turno` | `EnumTurnoTurma` | `turno` | não | Enum textual |
| `dataInicio` | `LocalDate` | `data_inicio` | sim | Início do período administrativo |
| `dataInicioAulas` | `LocalDate` | `data_inicio_aulas` | sim | Início das aulas |
| `dataFimAulas` | `LocalDate` | `data_fim_aulas` | sim | Último dia das aulas |
| `dataFim` | `LocalDate` | `data_fim` | sim | Último dia da finalização |
| `cargaHoraria` | `Integer` | `carga_horaria` | sim | Positiva no DTO |
| `vagas` | `Integer` | `vagas` | sim | Positiva no DTO |
| `status` | `EnumStatusTurma` | `—` | — | Calculado por getStatus(), @Transient |

Modalidades: `EAD`, `REMOTO`. Turnos: `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`.

**Acesso às turmas:** administradores podem consultar todas; coordenadores podem gerenciar as turmas de que são donos; professores podem consultar apenas as próprias turmas nos estados calculados `PLANEJAMENTO` e `EM_ANDAMENTO`; alunos podem consultar as turmas em que possuem enturmação não cancelada. A consulta de colegas tem uma resposta própria que expõe somente os nomes dos demais alunos.

A exclusão de turma é bloqueada explicitamente pelo service se houver enturmações ou planejamento. A grade de horários também referencia a turma por FK sem cascata; ainda falta o tratamento explícito desse vínculo no service. Uma turma pode possuir zero ou muitos horários recorrentes.

| Tipo de período | Meses | Dias letivos mínimos no enum |
|---|---|---|
| BIMESTRE | 2 | 34 |
| TRIMESTRE | 3 | 50 |
| QUADRIMESTRE | 4 | 67 |
| SEMESTRE | 6 | 100 |
| ANUAL | 12 | 200 |

Esses valores estão definidos no enum; Conforme as regras mínimas estabelecidas pela legislação considerar cada intervalo como válido no calendário e período acadêmico.

O status é calculado pela data atual (`LocalDate.now()`), na seguinte ordem:

| Status | Condição |
|---|---|
| AGENDADA | Hoje anterior a `dataInicio` |
| PLANEJAMENTO | Hoje anterior a `dataInicioAulas`, após o início da turma |
| EM_ANDAMENTO | Até `dataFimAulas`, inclusive, após o início das aulas |
| FINALIZACAO | Depois de `dataFimAulas` e até `dataFim`, inclusive |
| ENCERRADA | Depois de `dataFim` |

### GradeHorarioTurma

Tabela: `grade_horario_turma`.

Período semanal recorrente de uma turma, não uma ocorrência individual de aula.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, `GenerationType.IDENTITY` |
| `turma` | `Turma` | `turma_id` | sim | FK para turma, `@ManyToOne(fetch = LAZY, optional = false)` |
| `diaSemana` | `DayOfWeek` | `dia_semana` | sim | Enum Java persistido como VARCHAR(255) |
| `horaInicio` | `LocalTime` | `hora_inicio` | sim | TIME; RN-09 e RN-10 |
| `horaFim` | `LocalTime` | `hora_fim` | sim | TIME; RN-09 e RN-10 |

Valores de `DayOfWeek`: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`.

- **RN-09:** início e fim devem estar em múltiplos de cinco minutos, com segundos e nanos iguais a zero.
- **RN-10:** término estritamente posterior ao início. A V006 também define `CHECK (hora_fim > hora_inicio)`.
- **RN-11:** horários da mesma turma e do mesmo dia não podem se sobrepor. A condição é `inicio < fimExistente && fim > inicioExistente`; horários consecutivos são aceitos. No PATCH, o próprio registro é excluído da comparação.
- **RN-12:** quando há professor vinculado, horários de outras turmas do mesmo docente são verificados considerando a interseção dos períodos de aulas e a existência efetiva do dia da semana nessa interseção. Sem professor, essa verificação é dispensada. Conflitos de alunos não impedem o cadastro.

A V006 define unicidade de `(turma_id, dia_semana, hora_inicio, hora_fim)` e índice de consulta `(turma_id, dia_semana)`. A unicidade não substitui a validação de sobreposição. O service valida os valores finais no PATCH e usa bloqueios de escrita na turma e, para verificar disponibilidade, no professor. A listagem é ordenada por dia e hora inicial; as cinco operações estão restritas ao papel `ADMIN` na versão atual.

**Limitações atuais:** a RN-12 é aplicada ao cadastrar e atualizar horários; ainda é necessário revalidar conflitos ao vincular professor ou alterar datas da turma. A exclusão de turma com horários é impedida pela FK sem cascata; o tratamento explícito dessa condição no service ainda precisa ser acrescentado. Aulas individuais, frequência e atividades não fazem parte do modelo persistido atual.

### Matricula

Tabela: `matricula`.

Vínculo acadêmico entre um usuário aluno e um curso. Não implica enturmação automática.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `numero` | `String` | `numero` | sim | Único, informado na requisição |
| `aluno` | `Usuario` | `aluno_id` | sim | FK para usuario |
| `curso` | `Curso` | `curso_id` | sim | FK para curso |
| `dataMatricula` | `LocalDate` | `data_matricula` | sim | Informada na requisição |

A exclusão da matrícula é bloqueada enquanto existir qualquer enturmação associada, inclusive cancelada, para preservar o histórico acadêmico.

### Enturmacao

Tabela: `enturmacao`.

Vínculo de uma matrícula com uma turma, com situação acadêmica própria.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `matricula` | `Matricula` | `matricula_id` | sim | FK para matricula |
| `turma` | `Turma` | `turma_id` | sim | FK para turma |
| `dataEnturmacao` | `LocalDate` | `data_enturmacao` | sim | Informada na requisição |
| `status` | `EnumStatusEnturmacao` | `status` | sim | Inicialmente ENTURMADO |

Unicidade composta (`matricula_id`, `turma_id`) declarada em JPA. A RN-03 permite novas enturmações em turmas agendadas ou com aulas em andamento. A RN-04 limita as transições de situação acadêmica; a RN-05 restringe a exclusão física a alunos ainda enturmados, antes das aulas.

**RN-08:** o cadastro exige vaga disponível. O service conta as enturmações `ENTURMADO`, `CURSANDO` e `AFASTADO` e rejeita novas inscrições quando a contagem é maior ou igual a `turma.vagas`. `APROVADO`, `REPROVADO` e `CANCELADO` não ocupam vagas segundo essa contagem. A turma é buscada com bloqueio de escrita antes da verificação. Ainda falta proteger a redução de vagas abaixo da ocupação existente no PATCH da turma.

Na criação da enturmação, a disciplina da turma também precisa existir na grade do curso da matrícula. A mesma matrícula não pode ser vinculada duas vezes à mesma turma.

O início individual continua disponível. Uma operação adicional inicia um conjunto de IDs informado ou, com a lista vazia, todas as enturmações ainda `ENTURMADO`; a turma precisa estar `EM_ANDAMENTO`. Na operação em lote, os IDs são conferidos antes da alteração, e uma seleção inválida não inicia parcialmente a turma.

| Operação | Origem | Destino | Período da turma |
|---|---|---|---|
| Iniciar | ENTURMADO | CURSANDO | EM_ANDAMENTO |
| Aprovar | CURSANDO | APROVADO | EM_ANDAMENTO ou FINALIZACAO |
| Reprovar | CURSANDO | REPROVADO | EM_ANDAMENTO ou FINALIZACAO |
| Afastar | CURSANDO | AFASTADO | EM_ANDAMENTO |
| Retornar | AFASTADO | CURSANDO | EM_ANDAMENTO |
| Cancelar | ENTURMADO, CURSANDO ou AFASTADO | CANCELADO | AGENDADA, PLANEJAMENTO ou EM_ANDAMENTO |

Os métodos da entidade atribuem os estados; as restrições são responsabilidade do service.

### Planejamento

Tabela: `planejamento`.

Planejamento acadêmico de uma turma, elaborado pelo professor responsável.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `id` | sim | PK, gerado pelo banco |
| `turma` | `Turma` | `turma_id` | sim | FK única para turma |
| `objetivos` | `String` | `objetivos` | não | TEXT |
| `metodologia` | `String` | `metodologia` | não | TEXT |
| `conteudoProgramatico` | `String` | `conteudo_programatico` | não | TEXT |
| `criteriosAvaliacao` | `String` | `criterios_avaliacao` | não | TEXT |

**RN-06:** somente o professor responsável pode elaborar ou atualizar o planejamento durante o período de planejamento ou com aulas em andamento. Não existe mais endpoint de exclusão do planejamento. A consulta é permitida ao administrador e ao professor responsável.

## Relacionamentos

| De (Origem) | Para (Destino) | Tipo de Relacionamento | No Banco de Dados (FK / Constraints) | No Código Java (JPA Annotation) |
| --- | --- | --- | --- | --- |
| Usuario.papeis | Usuario | N:1 | `usuario_papel.usuario_id` referencia `usuario(id)` | @ElementCollection / @CollectionTable em Usuario |
| UsuarioCredencial | Usuario | 1:1 | `usuario_credencial.usuario_id` referencia `usuario(id)` | @OneToOne / @MapsId |
| OperacaoPendente | Usuario | N:1 | `operacao_pendente.usuario_id` referencia `usuario(id)` | @ManyToOne |
| AvisoSegurancaEnvio | Usuario | N:1 | `aviso_seguranca_envio.usuario_id` referencia `usuario(id)` | @ManyToOne |
| UsuarioTotp | Usuario / UsuarioCredencial | 1:1 (opcional no lado do usuário) | `usuario_totp.usuario_id` referencia `usuario_credencial(usuario_id)`, ON DELETE CASCADE | `@OneToOne` / `@MapsId` para Usuario |
| RegistroPendente | Usuario | 1:1 | `registro_pendente.usuario_id` referencia `usuario(id)` | @OneToOne / @MapsId |
| Curso | Usuario | N:1 | `curso.dono_id` referencia `usuario(id)` | @ManyToOne |
| Disciplina | Usuario | N:1 | `disciplina.dono_id` referencia `usuario(id)` | @ManyToOne |
| GradeCurso | Curso | N:1 | `grade_curso.curso_id` referencia `curso(id)` | @ManyToOne |
| GradeCurso | Disciplina | N:1 | `grade_curso.disciplina_id` referencia `disciplina(id)` | @ManyToOne |
| CursoPermissao | Curso | N:1 | `curso_permissao.curso_id` referencia `curso(id)` | @ManyToOne |
| CursoPermissao | Usuario | N:1 | `curso_permissao.usuario_id` referencia `usuario(id)` | @ManyToOne |
| CursoPermissao | Usuario | N:1 | `curso_permissao.concedido_por_id` referencia `usuario(id)` | @ManyToOne |
| Turma | Usuario | N:1 | `turma.dono_id` referencia `usuario(id)` | @ManyToOne |
| Turma | Disciplina | N:1 | `turma.disciplina_id` referencia `disciplina(id)` | @ManyToOne |
| Turma | Usuario | N:0..1 | `turma.professor_id` referencia `usuario(id)` | @ManyToOne |
| GradeHorarioTurma | Turma | N:1 | `grade_horario_turma.turma_id` referencia `turma(id)` | `@ManyToOne` |
| Matricula | Usuario | N:1 | `matricula.aluno_id` referencia `usuario(id)` | @ManyToOne |
| Matricula | Curso | N:1 | `matricula.curso_id` referencia `curso(id)` | @ManyToOne |
| Enturmacao | Matricula | N:1 | `enturmacao.matricula_id` referencia `matricula(id)` | @ManyToOne |
| Enturmacao | Turma | N:1 | `enturmacao.turma_id` referencia `turma(id)` | @ManyToOne |
| Planejamento | Turma | 1:1 | `planejamento.turma_id` referencia `turma(id)` | @OneToOne |

## Diagrama ER

```mermaid
erDiagram
    usuario {
        BIGINT id PK
        VARCHAR nome
        VARCHAR email UK
    }
    usuario_papel {
        BIGINT usuario_id PK, FK
        VARCHAR papel PK
    }
    usuario_credencial {
        BIGINT usuario_id PK, FK
        VARCHAR senha_hash
        INTEGER tentativas_falhas
        TIMESTAMPTZ bloqueado_ate
    }
    operacao_pendente {
        BIGINT id PK
        BIGINT usuario_id FK
        VARCHAR tipo_operacao
    usuario_totp {
        BIGINT usuario_id PK, FK
        VARCHAR segredo_criptografado
        BIGINT ultimo_passo
        TIMESTAMPTZ configurado_em
        TIMESTAMPTZ ativado_em
    }
    registro_pendente {
        BIGINT usuario_id PK, FK
        VARCHAR senha_hash
        VARCHAR codigo_hash
        TIMESTAMPTZ expira_em
        INTEGER tentativas
        TIMESTAMPTZ concluido_em
    }
    aviso_seguranca_envio {
        BIGINT id PK
        BIGINT usuario_id FK
        TIMESTAMPTZ enviado_em
    }
    curso {
        BIGINT id PK
        VARCHAR nome
        TEXT descricao
        VARCHAR grau
        INTEGER duracao
        VARCHAR unidade_duracao
        INTEGER carga_horaria
        BIGINT dono_id FK
        VARCHAR status
    }
    disciplina {
        BIGINT id PK
        VARCHAR nome
        BIGINT dono_id FK
    }
    grade_curso {
        BIGINT id PK
        BIGINT curso_id FK
        BIGINT disciplina_id FK
        INTEGER fase
        INTEGER carga_horaria
    }
    curso_permissao {
        BIGINT id PK
        BIGINT curso_id FK
        BIGINT usuario_id FK
        VARCHAR permissao
        TIMESTAMPTZ concedido_em
        BIGINT concedido_por_id FK
    }
    turma {
        BIGINT id PK
        BIGINT dono_id FK
        VARCHAR nome
        BIGINT disciplina_id FK
        BIGINT professor_id FK
        VARCHAR modalidade
        VARCHAR periodo_letivo
        VARCHAR tipo_periodo
        VARCHAR turno
        DATE data_inicio
        DATE data_inicio_aulas
        DATE data_fim_aulas
        DATE data_fim
        INTEGER carga_horaria
        INTEGER vagas
    }
    grade_horario_turma {
        BIGINT id PK
        BIGINT turma_id FK
        VARCHAR dia_semana
        TIME hora_inicio
        TIME hora_fim
    }
    matricula {
        BIGINT id PK
        VARCHAR numero UK
        BIGINT aluno_id FK
        BIGINT curso_id FK
        DATE data_matricula
    }
    enturmacao {
        BIGINT id PK
        BIGINT matricula_id FK
        BIGINT turma_id FK
        DATE data_enturmacao
        VARCHAR status
    }
    planejamento {
        BIGINT id PK
        BIGINT turma_id FK, UK
        TEXT objetivos
        TEXT metodologia
        TEXT conteudo_programatico
        TEXT criterios_avaliacao
    }
    usuario ||--o{ usuario_papel : "usuario_id"
    usuario ||--o| usuario_credencial : "usuario_id"
    usuario ||--o{ operacao_pendente : "usuario_id"
    usuario ||--o{ aviso_seguranca_envio : "usuario_id"
    usuario_credencial ||--o| usuario_totp : "usuario_id"
    usuario ||--o| registro_pendente : "usuario_id"
    usuario ||--o{ curso : "dono_id"
    usuario ||--o{ disciplina : "dono_id"
    curso ||--o{ grade_curso : "curso_id"
    disciplina ||--o{ grade_curso : "disciplina_id"
    curso ||--o{ curso_permissao : "curso_id"
    usuario ||--o{ curso_permissao : "usuario_id"
    usuario ||--o{ curso_permissao : "concedido_por_id"
    usuario ||--o{ turma : "dono_id"
    disciplina ||--o{ turma : "disciplina_id"
    usuario o|--o{ turma : "professor_id"
    usuario ||--o{ matricula : "aluno_id"
    curso ||--o{ matricula : "curso_id"
    matricula ||--o{ enturmacao : "matricula_id"
    turma ||--o{ enturmacao : "turma_id"
    turma ||--o{ grade_horario_turma : "turma_id"
    turma ||--o| planejamento : "turma_id"
```

Como ler:

- `||--o{`: um para zero ou muitos.

- `||--o|`: um para zero ou um.

- `o|--o{`: vínculo opcional de um lado, múltiplos registros do outro.

- PK composta de `usuario_papel`: (`usuario_id`, `papel`). As unicidades compostas de `enturmacao` e `curso_permissao` são descritas nas tabelas acima.

> Observação: a matrícula vincula o aluno ao curso; a enturmação vincula essa matrícula à turma. Cancelar uma enturmação preserva seu registro e não cancela a matrícula. A disciplina não pertence exclusivamente a um curso.

## Migrations

As migrations ficam em `src/main/resources/db/migration`. A tabela referenciada deve existir antes da que a referencia.

| Versão | Arquivo | O que cria ou altera |
| --- | --- | --- |
| V001 | `V001__identidade_acesso.sql` | usuario, usuario_papel, usuario_credencial e registro_pendente (renomeada na V006) |
| V002 | `V002__criar_dominio_academico.sql` (histórico) | curso, disciplina, grade_curso, matricula, turma, enturmacao, planejamento |
| V003 | Nome a confirmar | Status do curso, dono da disciplina e curso_permissao |
| V004 | Nome a confirmar | Professor opcional em turma |
| V005 | Nome a confirmar | Status da enturmação |
| V006 | `V006__generalizar_operacao_pendente.sql` | operacao_pendente, tipos de operação e ID próprio |
| V007 | `V007__seguranca_operacoes_pendentes.sql` | unicidade de operação ativa, limites de código e avisos de segurança |
| A confirmar | Migration de credenciais | tentativas_falhas e bloqueado_ate |
| A confirmar | Migration da RN-01 | Unicidade de curso_id e disciplina_id, se aplicada |

O schema suporta `RECUPERACAO_SENHA`; os endpoints e as regras do fluxo de redefinição de senha ainda precisam ser implementados.
| V001 | `V001__identidade_acesso.sql` | usuario, usuario_papel, usuario_credencial, registro_pendente e administrador inicial |
| V002 | `V002__criar_dominio_academico.sql` | curso, disciplina, grade_curso, matricula, turma, enturmacao e planejamento |
| V003 | `V003__autorizacao_academica.sql` | status do curso, dono da disciplina e curso_permissao |
| V004 | `V004__tornar_professor_turma_opcional.sql` | torna professor_id opcional em turma |
| V005 | `V005__adicionar_status_enturmacao.sql` | adiciona o status da enturmação |
| V006 | `V006__criar_grade_horario_turma.sql` | cria grade_horario_turma, FK, unicidade, CHECK e índice |
| V007 | `V007__adicionar_unidade_duracao_curso.sql` | adiciona `curso.unidade_duracao`; registros anteriores recebem `MES`; remove o default |
| V008 | `V008__criar_usuario_totp.sql` | cria usuario_totp com FK para usuario_credencial e exclusão em cascata |

A autorização de turma é contextual e usa os relacionamentos já existentes (`dono_id`, `professor_id`, `enturmacao` e `matricula`). Esta alteração não cria entidade nem tabela `TurmaPermissao`; a tabela `CursoPermissao` existente continua sendo exclusiva das permissões delegadas em cursos.

## Detalhamento das alterações de código

Os caminhos começam na raiz do repositório. As referências de linha da revisão anterior foram removidas para evitar indicar posições desatualizadas; os arquivos identificam os componentes responsáveis.

### 1. Duração e carga horária do curso

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/model/academico/EnumUnidadeDuracao.java` | Criado o enum `DIA`, `SEMANA`, `MES`, `ANO`, com conversão para horas. | Centraliza a convenção usada no cálculo: 24, 168, 720 e 8.760 horas por unidade. Mês e ano são aproximações fixas de 30 e 365 dias. |
| `api-curso-online/src/main/java/api/model/academico/Curso.java` | Adicionado `unidadeDuracao` ao model, ao construtor e aos acessores. | O valor passa a fazer parte do estado persistido do curso, junto com `duracao` e `cargaHoraria`. |
| `api-curso-online/src/main/java/api/dto/academico/curso/CursoRequest.java`; `CursoUpdateRequest.java`; `CursoResponse.java`; `CursoDetalheResponse.java` | Unidade obrigatória na criação, opcional no PATCH e presente nas duas respostas. | Mantém a unidade explícita no JSON de entrada e de saída; o PATCH aceita apenas os campos alterados. |
| `api-curso-online/src/main/java/api/mapper/academico/CursoMapper.java` | Mapeamento da unidade entre DTO, entidade e resposta. | Evita perder o campo na criação, atualização ou leitura do curso. |
| `api-curso-online/src/main/java/api/service/academico/CursoService.java` | RN-07 aplicada no POST e PATCH. No PATCH, o cálculo usa cada valor recebido ou o valor já salvo quando o campo não veio. | Impede que alterações parciais deixem carga horária incompatível. A violação lança `RegraDeNegocioException` e vira HTTP 400 pelo tratamento existente. |
| `api-curso-online/src/main/resources/db/migration/V007__adicionar_unidade_duracao_curso.sql` | Criada a coluna não nula `curso.unidade_duracao`. Registros existentes recebem `MES` durante a migration; depois o default é removido. | Dá um valor inicial aos cursos antigos sem tornar a unidade opcional para novos cadastros. |

### 2. Permissões de turma e consulta de colegas

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/security/TurmaAuthorization.java` | Criadas as verificações contextuais de administrador, coordenador dono, professor responsável e aluno enturmado. | O professor só consulta a turma nos estados `PLANEJAMENTO` e `EM_ANDAMENTO`; o aluno só acessa turma em que tem enturmação não cancelada. Alterações ficam com administrador ou coordenador dono. |
| `api-curso-online/src/main/java/api/repository/academico/TurmaRepository.java` | Adicionadas consultas paginadas de turmas por matrícula de aluno e por professor/datas. | Filtra as listagens no banco e limita as turmas visíveis aos vínculos e períodos descritos acima. |
| `api-curso-online/src/main/java/api/service/academico/TurmaService.java` | Aplicadas as regras à listagem, consulta individual, criação, edição, remoção e vínculo de professor. A vinculação também exige que o usuário tenha o papel `PROFESSOR`. | O controller não é a única barreira: o service confere o usuário atual e a propriedade da turma. As consultas que falham usam a exceção de recurso não encontrado já tratada pela API. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java` | A listagem completa fica para gestor e professor autorizado; o aluno consulta a própria enturmação e uma lista separada de colegas. | A resposta de colegas contém apenas o nome dos demais alunos, sem expor número ou dados da matrícula. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java` | Protegidas a criação, as transições acadêmicas e a exclusão da enturmação com autorização contextual. | As operações que alteram registros exigem administrador ou coordenador dono; as regras de status e período continuam sendo verificadas antes de salvar. |
| `api-curso-online/src/main/java/api/dto/academico/enturmacao/TurmaColegaResponse.java` | Criado DTO de colega com somente o nome. | Mantém a resposta mínima para a permissão concedida ao aluno. |
| `api-curso-online/src/main/java/api/controller/academico/TurmaController.java`; `EnturmacaoController.java` | Revisadas as permissões das rotas de turma e enturmação e adicionada `GET /turmas/{idTurma}/alunos/colegas`. | As rotas de leitura aceitam os papéis previstos e o service verifica o vínculo concreto; rotas de alteração continuam restritas a gestores. |

### 3. Início individual, em lote ou de todos os alunos

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/dto/academico/enturmacao/IniciarEnturmacoesRequest.java` | Criado o DTO com uma lista opcional de IDs positivos. | Uma lista com IDs seleciona alunos; lista vazia inicia todos os alunos ainda elegíveis. |
| `api-curso-online/src/main/java/api/repository/academico/EnturmacaoRepository.java` | Criadas consultas com bloqueio de escrita para selecionar os registros da turma. | O bloqueio evita que duas operações em lote alterem simultaneamente os mesmos registros. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java` | Mantida a rota por aluno e adicionada a operação `iniciarEmLote`. | Confere a turma em andamento, a permissão do gestor, a existência de todos os IDs na mesma turma e o status `ENTURMADO` antes de alterar qualquer registro. A operação é transacional. |
| `api-curso-online/src/main/java/api/controller/academico/EnturmacaoController.java` | Mantida `POST /turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` e adicionada `POST /turmas/{idTurma}/alunos/iniciar`. | A resposta devolve a lista de enturmações alteradas; seleção inválida falha sem iniciar parcialmente. |

Exemplos do corpo da rota em lote:

```json
{ "enturmacaoIds": [4, 5, 6] }
```

Para iniciar todos os que ainda estão `ENTURMADO`:

```json
{ "enturmacaoIds": [] }
```

### 4. Vínculos curriculares e regras de exclusão

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java` | Na criação da enturmação, conferido se a disciplina da turma pertence à grade do curso da matrícula e se o aluno já está na turma. | Evita vínculos acadêmicos incompatíveis e devolve erro de regra antes da restrição de unicidade do banco. |
| `api-curso-online/src/main/java/api/service/academico/CursoService.java`; `TurmaRepository.java` | Exclusão do curso bloqueada se uma disciplina de sua grade estiver em turma, se ainda houver itens de grade ou se houver matrículas. | O vínculo entre curso e turma é indireto: `GradeCurso` e `Turma` apontam para a mesma `Disciplina`. A consulta detecta esse caso sem criar FK nova. |
| `api-curso-online/src/main/java/api/service/academico/GradeCursoService.java`; `GradeCursoController.java` | Adicionada a consulta de um item específico em `GET /cursos/{idCurso}/grades/{idGrade}`. | O service verifica a visibilidade do curso e busca o item limitado ao curso informado, evitando retornar um item de outra grade. |
| `api-curso-online/src/main/java/api/service/academico/GradeCursoService.java`; `TurmaRepository.java` | Exclusão da grade e troca da disciplina bloqueadas quando existe turma usando a disciplina. | A turma não referencia diretamente o item de grade; a checagem usa `disciplina_id`. |
| `api-curso-online/src/main/java/api/service/academico/TurmaService.java`; `EnturmacaoRepository.java`; `PlanejamentoRepository.java` | Exclusão da turma bloqueada quando há enturmações ou planejamento. | Retorna erro de domínio antes de a FK impedir a exclusão no banco. |
| `api-curso-online/src/main/java/api/service/academico/MatriculaService.java`; `EnturmacaoRepository.java` | Exclusão da matrícula bloqueada quando há qualquer enturmação, inclusive cancelada. | Preserva o histórico e evita violação da FK de `enturmacao`. |
| `api-curso-online/src/main/java/api/service/academico/MatriculaService.java` | Consultas de aluno, curso ou matrícula inexistente passaram a lançar `RecursoNaoEncontradoException`. | Mantém os erros 404 no tratamento centralizado da API em vez de lançar exceções HTTP diretamente do service. |
| `api-curso-online/src/main/java/api/controller/academico/CursoController.java`; `GradeCursoController.java`; `MatriculaController.java`; `TurmaController.java` | Documentadas as respostas HTTP 400 para exclusões bloqueadas. | As regras são erros de negócio tratados pelo `ApiExceptionHandler`, não falhas SQL expostas ao cliente. |

A implementação não apaga itens da grade automaticamente ao excluir o curso. A rota de curso exige que os itens sejam removidos separadamente; se algum estiver ligado a uma turma, a própria rota da grade também rejeita a exclusão. Isso evita apagar histórico acadêmico em cascata.

### 5. Capacidade de turma (RN-08)

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `service/academico/EnturmacaoService.java` | `exigirVagaDisponivel` no cadastro | Conta os três estados que ocupam vaga, sob bloqueio da turma; rejeita turma lotada. |
| `repository/academico/EnturmacaoRepository.java` | `countByTurmaIdAndStatusIn` | Consulta a ocupação sem carregar todas as enturmações. |
| `service/academico/TurmaService.java` | Melhoria pendente | Validar redução de capacidade e exclusão com horários vinculados. |

### 6. Grade de horários (RN-09 a RN-12)

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `model/academico/GradeHorarioTurma.java` | Entidade de horário recorrente | Usa DayOfWeek, LocalTime e vínculo obrigatório à turma. |
| `repository/academico/GradeHorarioTurmaRepository.java` | Consultas de horários e conflitos | Identifica intervalos sobrepostos na turma e possíveis conflitos docentes em outras turmas. |
| `dto/academico/horario/GradeHorarioTurmaRequest.java`, `GradeHorarioTurmaUpdateRequest.java`, `GradeHorarioTurmaResponse.java` | Contratos de criação, atualização e leitura | Separa dados recebidos e retornados pela API. |
| `mapper/academico/GradeHorarioTurmaMapper.java` | Conversão e atualização parcial | Preserva os valores não enviados no PATCH. |
| `service/academico/GradeHorarioTurmaService.java` | CRUD e validações | Serializa alterações por turma e valida a disponibilidade do professor com bloqueio pessimista. |
| `controller/academico/GradeHorarioTurmaController.java` | Cinco operações em `/turmas/{idTurma}/horarios` | Acesso administrativo; listagem simples, ordenada. |
| `V006__criar_grade_horario_turma.sql` | Nova tabela e constraints | Persiste horários, impede intervalos invertidos e duplicatas exatas. |

### 7. Autenticação em dois fatores — Carta C4: Guardião

| Arquivo | O que foi feito | Como e por quê |
| --- | --- | --- |
| `model/acesso/UsuarioTotp.java`, `repository/acesso/UsuarioTotpRepository.java` | Configuração TOTP vinculada à identidade | Registra ativação e último passo aceito. |
| `security/Totp.java`, `security/QrCodeSvg.java` | Geração e validação TOTP, URI e QR Code | Integração com aplicativos autenticadores; ZXing para geração local do QR. |
| `security/TotpCriptografia.java` | AES-256-GCM | Protege o segredo persistido com chave externa independente do JWT. |
| `service/acesso/TotpService.java` | Configuração, ativação, validação e desativação | Confere senha quando exigida, bloqueio e reutilização de passo; configuração pendente de dez minutos. |
| `service/acesso/AuthService.java`, `controller/acesso/AuthController.java` | Login em duas etapas | Retorna 202 com desafio se TOTP ativo; `POST /auth/login/2fa` conclui o login. |
| `security/TokenService.java`, `security/SegurancaConfig.java` | Separação dos escopos JWT | Somente `SCOPE_acesso` autoriza rotas protegidas; desafio expira em cinco minutos. |
| `controller/acesso/TotpController.java` | Quatro operações de gerenciamento | Status, configuração, ativação e desativação do próprio segundo fator. |
| `V008__criar_usuario_totp.sql` | Persistência TOTP | Chave compartilhada e FK para credencial com cascata. |

A chave de assinatura JWT pode ser fornecida por `JWT_SEGREDO` ou carregada do arquivo configurado por `JWT_ARQUIVO` (padrão `./secrets/jwt.key`). A geração automática utiliza permissões POSIX; no Windows, prefira fornecer `JWT_SEGREDO`. O segundo fator utiliza `TOTP_CHAVE`, uma chave Base64 de 32 bytes. Nenhuma das chaves deve ser versionada. Revogação de sessões, consumo único do desafio e recuperação de senha não são apresentados como funcionalidades concluídas.

Os caminhos Java abreviados nas subseções 5 a 7 são relativos a `api-curso-online/src/main/java/api/`; migrations ficam em `api-curso-online/src/main/resources/db/migration/`.
