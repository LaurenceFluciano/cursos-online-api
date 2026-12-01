# EduBeans - Online Courses

Sistema destinado a uma instituição de ensino e cursos técnicos, permitindo que estudantes com acesso à internet possam estudar a distância, independentemente de sua localização geográfica. A plataforma oferece gerenciamento acadêmico institucional nas modalidades EAD e REMOTO.

Projeto Final da disciplina de Backend (Engenharia de Software, SATC). 

- **Etapa 1: arquitetura do backend e implementação da API.**
- **Etapa 2: carta guardião c4 - implementar fluxo de autenticação e autorização para garantir segurança.**

## Índice

- [Integrantes](#integrantes)
- [O problema](#o-problema)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Entidades](#entidades)
- [Migrations](#migrations)
- [Rotas](#rotas)
- [Como executar](#como-executar)
- [Situação do projeto](#situação-do-projeto)
- [Documentação](#documentação)

## Integrantes

| Nome | GitHub |
|---|---|
| Laurence Floriano Luciano | [@LaurenceFluciano](https://github.com/LaurenceFluciano) |
| Antonio Henrique Citadin Benedet | [@TonhoProgram](https://github.com/TonhoProgram) |
| Igor Schug Zizinio | [@Igorzizinio](https://github.com/igorzizinio) |

## O problema

**Tema sorteado:** Educação e Aprendizagem

O software busca permitir que a instituição de ensino técnico amplie seu alcance, reduza custos operacionais e atenda um número maior de estudantes por meio do ensino a distância.

Do ponto de vista do estudante, oferece a possibilidade de estudar mesmo morando longe da instituição, inclusive em regiões remotas, como comunidades ribeirinhas da Amazônia, desde que haja acesso à internet.

**Quem usa o sistema:**

| Quem | O que faz no sistema |
|---|---|
| Alunos | Possuem matrícula em cursos e participam de turmas por meio da enturmação. |
| Coordenadores da instituição | Planejam cursos, organizam grades curriculares e gerenciam recursos acadêmicos conforme suas permissões. |
| Professores | Lecionam nas turmas às quais estão vinculados e elaboram seu planejamento acadêmico. |
| Administradores | Gerenciam usuários, papéis, permissões e recursos acadêmicos institucionais. |

**Regras de negócio.** As regras abaixo expressam restrições do domínio acadêmico, distintas das validações de formato dos DTOs.

| # | Regra | Onde está no código | Rota que usa |
|---|---|---|---|
| RN-01 | Unicidade de disciplina na grade curricular: uma mesma disciplina não poderá integrar mais de uma vez a grade curricular de um mesmo curso, independentemente da fase e do status de publicação do curso. | `GradeCursoService`, `GradeCursoRepository` ; restrição UNIQUE adicional no banco ainda a confirmar | `POST /cursos/{idCurso}/grades`, `PATCH /cursos/{idCurso}/grades/{idGrade}` |
| RN-02 | Consistência da carga horária curricular: um curso somente poderá ser publicado quando a soma das cargas horárias dos componentes de sua grade curricular for igual à carga horária total definida para o curso. Durante o planejamento, divergências são permitidas. | `CursoService.publicar`, `GradeCursoRepository` | `POST /cursos/{id}/publicar` |
| RN-03 | Período permitido para enturmação: uma turma somente poderá receber novos alunos enquanto estiver agendada ou com as aulas em andamento. | `EnturmacaoService.cadastrar` | `POST /turmas/{idTurma}/alunos` |
| RN-04 | Situação acadêmica do aluno na turma: a alteração da situação acadêmica do aluno deverá respeitar sua situação atual e o período de execução da turma, conforme as condições detalhadas abaixo. | `EnturmacaoService` | `POST /turmas/{idTurma}/alunos/{idEnturmacao}/{acao}` (seis operações específicas) |
| RN-05 | Exclusão de enturmação: uma enturmação somente poderá ser excluída antes do início das aulas, desde que o aluno permaneça na situação de enturmado. | `EnturmacaoService.remover` | `DELETE /turmas/{idTurma}/alunos/{idEnturmacao}` |
| RN-06 | Planejamento acadêmico da turma: somente o professor responsável pela turma poderá elaborar ou atualizar seu planejamento acadêmico, desde que a turma esteja no período de planejamento ou com as aulas em andamento. | `PlanejamentoService` | `POST /turmas/{idTurma}/planejamento`, `PATCH /turmas/{idTurma}/planejamento` |
| RN-07 | Compatibilidade entre duração e carga horária do curso: a carga horária total não poderá ultrapassar a duração convertida em horas. A conversão usa 24 h/dia, 168 h/semana, 720 h/mês e 8.760 h/ano. | `CursoService`, `EnumUnidadeDuracao` | `POST /cursos`, `PATCH /cursos/{id}` |
| RN-08 | Limite de vagas da turma: uma turma somente poderá receber novos alunos enquanto houver vagas disponíveis. A quantidade de alunos que ocupam vagas não poderá ultrapassar a capacidade estabelecida para a turma. | `EnturmacaoService` | `POST /turmas/{idTurma}/alunos` |
| RN-09 | Padronização dos horários: os horários de início e término dos períodos de aula deverão respeitar intervalos de cinco minutos, sem segundos ou frações de segundo. | `GradeHorarioTurmaService` | `POST /turmas/{idTurma}/horarios`, `PATCH /turmas/{idTurma}/horarios/{idHorario}` |
| RN-10 | Consistência dos intervalos: o horário de término de um período de aula deverá ser posterior ao horário de início. | `GradeHorarioTurmaService` | `POST /turmas/{idTurma}/horarios`, `PATCH /turmas/{idTurma}/horarios/{idHorario}` |
| RN-11 | Exclusividade dos horários da turma: uma turma não poderá possuir períodos de aula sobrepostos, sendo permitidos períodos consecutivos. | `GradeHorarioTurmaService` | `POST /turmas/{idTurma}/horarios`, `PATCH /turmas/{idTurma}/horarios/{idHorario}` |
| RN-12 | Disponibilidade docente: um professor não poderá ser responsável por aulas simultâneas em diferentes turmas. | `GradeHorarioTurmaService` | `POST /turmas/{idTurma}/horarios`, `PATCH /turmas/{idTurma}/horarios/{idHorario}` |

**Detalhamento da RN-04:**

- **Início:** somente alunos enturmados poderão iniciar a disciplina durante o período de aulas.
- **Aprovação e reprovação:** somente alunos que estejam cursando a disciplina poderão receber resultados acadêmicos, durante o período de aulas ou de finalização da turma.
- **Afastamento:** somente alunos que estejam cursando a disciplina poderão ser afastados durante o período de aulas.
- **Retorno:** somente alunos afastados poderão retornar à disciplina enquanto as aulas estiverem em andamento.
- **Cancelamento:** somente alunos enturmados, cursando ou afastados poderão ter sua enturmação cancelada, desde que a turma ainda não esteja em finalização ou encerrada.

A RN-07 exige `unidadeDuracao` (`DIA`, `SEMANA`, `MES` ou `ANO`) no cadastro e permite alterá-la por PATCH. Para meses e anos, usa-se a convenção fixa de 30 e 365 dias; anos bissextos não alteram o limite calculado.

**Fora do escopo:**

- Geração automática de horários, tratamento de conflitos de alunos e materialização de aulas individuais a partir da grade semanal.
- Exigência de cadastro do PPC (Projeto Pedagógico de Curso) como condição para publicação de cursos.
- Funcionalidades de ensino não demonstradas no contrato e implementação atual, como entrega de atividades, videoconferência e lançamento de notas detalhadas.

## Tecnologias

| O quê | Qual |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 3.5.16 (Web, Validation, Data JPA) |
| Persistência | Hibernate / Jakarta Persistence |
| Banco de dados | PostgreSQL 16, em Docker |
| Migrations | Flyway |
| Segurança | Spring Security, OAuth2 Resource Server, JWT Bearer (HS256), BCrypt, TOTP (HMAC-SHA1), AES-256-GCM |
| QR Code | ZXing Core 3.5.4 (SVG gerado no servidor) |
| Gerenciamento de dependências | Maven / Maven Wrapper |
| Documentação da API | springdoc-openapi (Swagger UI), OpenAPI 3.1 |

## Arquitetura

A API REST é organizada em camadas, com separação entre identidade e domínio acadêmico. O Controller recebe a requisição e os DTOs delimitam o contrato HTTP. O Service coordena as operações, aplica regras de negócio e verifica permissões contextuais. O Mapper converte DTOs em entidades e entidades em DTOs. O Repository realiza o acesso à persistência utilizando as entidades do Model.

O fluxo abaixo representa as responsabilidades das camadas, não uma sequência rígida de chamadas: normalmente o Service invoca o Mapper e o Repository conforme necessário.

```mermaid
flowchart TD
    C[Cliente HTTP] --> S[Spring Security / JWT]
    S --> CT[Controller]
    CT --> D[DTO Request / Validation]
    D --> SV[Service / Regras de negócio]
    SV <--> M[Mapper]
    M <--> E[Model / Entidades JPA]
    SV <--> R[Repository]
    R <--> E
    R <--> DB[(PostgreSQL)]
    SV --> DR[DTO Response]
    DR --> CT
    CT --> C
    F[Flyway] --> DB
    A[Políticas de autorização] --> SV
```

**Segurança — Carta C4: Guardião.** A autenticação utiliza JWT Bearer (HS256), com verificação de e-mail antes da criação da credencial, BCrypt, controle de tentativas e bloqueio temporário. O segundo fator TOTP é opcional e utiliza códigos de seis dígitos com períodos de 30 segundos. O segredo TOTP é criptografado com AES-256-GCM e o QR Code é gerado localmente pelo ZXing. O login com 2FA retorna um JWT de desafio de cinco minutos, sem papéis institucionais; apenas tokens com escopo `acesso` podem acessar os recursos protegidos. O último passo TOTP aceito é registrado para impedir reutilização. A configuração do autenticador expira em dez minutos. A chave JWT pode ser persistida automaticamente; a chave AES deve ser configurada e preservada separadamente. A autorização combina papéis institucionais (RBAC), relacionamento com o recurso (ReBAC) e atributos como a situação de publicação (ABAC). Os controllers protegidos utilizam `@PreAuthorize`; as políticas contextuais do domínio complementam essas verificações. As permissões de curso podem ser concedidas e revogadas pela administração para permitir planejamento colaborativo entre coordenadores.

A recuperação de senha usa operações do tipo `RECUPERACAO_SENHA`, distintas de `CRIACAO_CONTA`, com código de seis dígitos armazenado como hash, validade de 15 minutos e invalidação após três erros. O envio é limitado pelo `RecuperacaoSenhaLimiteService`, e a resposta de solicitação é genérica. A alteração da senha conclui a operação, atualiza a credencial e incrementa `versao_token`. Tokens de acesso e de desafio devem carregar a versão vigente; o decoder compara essa versão com a credencial persistida. A alteração da senha não desativa o TOTP. A validação concorrente da versão após o bloqueio da credencial ainda deve ser revisada.

Cursos nascem em planejamento. Cursos publicados e suas grades ficam visíveis aos membros da instituição; cursos em planejamento permanecem restritos aos responsáveis autorizados e administradores. As permissões delegáveis são `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR` e `REMOVER`.

**Mapa da estrutura.** Os estados indicam a estrutura documentada nas implementações discutidas e no OpenAPI fornecido, não uma certificação de testes executados. O histórico de migrations está descrito na seção Migrations. As alterações de recuperação de senha foram incorporadas ao mapa abaixo.

| Entidade | Migration | Model | Repository | DTOs | Mapper | Service | Controller |
|---|---|---|---|---|---|---|---|
| Usuario | V001 (identidade) | `Usuario`, implementada | `UsuarioRepository` | `UsuarioRequest`, `UsuarioUpdateRequest`, `UsuarioResponse` | Conversão de usuário | `UsuarioService` | `UsuarioController` |
| UsuarioCredencial | V001, V011 | `UsuarioCredencial` | `UsuarioCredencialRepository` | DTOs de autenticação | `UsuarioCredencialMapper` | `UsuarioCredencialService`, `AuthService` | `AuthController` |
| OperacaoPendente | V009, V010 | `OperacaoPendente` | `OperacaoPendenteRepository` | `RegisterRequest`, `VerifyEmailRequest`, `ResendVerificationRequest`, `ForgotPasswordRequest`, `ChangePasswordRequest` | Conversão interna | `OperacaoPendenteService`, `AuthService` | `AuthController` |
| AvisoSegurancaEnvio | V010 | `AvisoSegurancaEnvio` | `AvisoSegurancaEnvioRepository` | Interno | — | `AvisoSegurancaService` | Indireto, via `AuthController` |
| RecuperacaoSenhaLimite | V011 | `RecuperacaoSenhaLimite` (nome da classe a confirmar) | A confirmar | Interno | — | `RecuperacaoSenhaLimiteService` | Indireto, via `AuthController` |
| UsuarioTotp | V008 | `UsuarioTotp` | `UsuarioTotpRepository` | `TotpConfigurarRequest`, `TotpConfiguracaoResponse`, `TotpAtivarRequest`, `TotpDesativarRequest`, `TotpStatusResponse`, `LoginSegundoFatorRequest` | Conversão no serviço; `AuthMapper` para login | `TotpService`, `AuthService` | `TotpController`, `AuthController` |
| Curso | V002, V003, V007 | `Curso` | `CursoRepository` | `CursoRequest`, `CursoUpdateRequest`, `CursoResponse`, `CursoDetalheResponse`, `CursoDonoResponse` | `CursoMapper` | `CursoService` | `CursoController` |
| Disciplina | V002, V003 | `Disciplina` | `DisciplinaRepository` | `DisciplinaRequest`, `DisciplinaUpdateRequest`, `DisciplinaResponse` | `DisciplinaMapper` | `DisciplinaService` | `DisciplinaController` |
| GradeCurso | V002 | `GradeCurso` | `GradeCursoRepository` | `GradeCursoRequest`, `GradeCursoUpdateRequest`, `GradeCursoResponse` | `GradeCursoMapper` | `GradeCursoService` | `GradeCursoController` |
| CursoPermissao | V003 | `CursoPermissao` | `CursoPermissaoRepository` | `CursoPermissaoRequest`, `CursoPermissaoResponse` | `CursoPermissaoMapper` | `CursoPermissaoService` | `CursoPermissaoController` |
| Turma | V002, V004 | `Turma` | `TurmaRepository` | `TurmaRequest`, `TurmaUpdateRequest`, `TurmaResponse`, `TurmaProfessorRequest` e DTOs relacionados | `TurmaMapper` | `TurmaService` | `TurmaController` |
| Matricula | V002 | `Matricula` | `MatriculaRepository` | `MatriculaRequest`, `MatriculaUpdateRequest`, `MatriculaResponse` e DTOs relacionados | `MatriculaMapper` | `MatriculaService` | `MatriculaController` |
| Enturmacao | V002, V005 | `Enturmacao` | `EnturmacaoRepository` | `EnturmacaoRequest`, `IniciarEnturmacoesRequest`, `EnturmacaoResponse`, `TurmaColegaResponse`, `EnturmacaoTurmaResponse` | `EnturmacaoMapper` | `EnturmacaoService` | `EnturmacaoController` |
| GradeHorarioTurma | V006 | `GradeHorarioTurma` | `GradeHorarioTurmaRepository` | `GradeHorarioTurmaRequest`, `GradeHorarioTurmaUpdateRequest`, `GradeHorarioTurmaResponse` | `GradeHorarioTurmaMapper` | `GradeHorarioTurmaService` | `GradeHorarioTurmaController` |
| Planejamento | V002 | `Planejamento` | `PlanejamentoRepository` | `PlanejamentoRequest`, `PlanejamentoUpdateRequest`, `PlanejamentoResponse` | `PlanejamentoMapper` | `PlanejamentoService` | `PlanejamentoController` |

Classes compartilhadas: `PageResponse` e `PageMapper` (paginação), `ErroDTO`, `CampoErroDTO` e `ApiExceptionHandler` (erros), `RecursoNaoEncontradoException` e `RegraDeNegocioException` (exceções de negócio), `UsuarioAtual`, `CursoAuthorization`, `TurmaAuthorization` e `DisciplinaAuthorization` (segurança contextual).

## Entidades

| Entidade | O que representa | Como se relaciona |
|---|---|---|
| **OperacaoPendente** | Solicitação de criação de conta ou recuperação de senha | Usuario (N:1) |
| **AvisoSegurancaEnvio** | Registro de avisos de segurança enviados para limitar a frequência | Usuario (N:1) |
| **RecuperacaoSenhaLimite** | Controle persistente da frequência de solicitações de recuperação de senha | Associação com usuário/e-mail; cardinalidade e FK a confirmar no SQL |
| **Usuario** | Identidade de uma pessoa na plataforma, com papéis institucionais | Possui papéis, credencial, configuração TOTP e operações pendentes; pode ser aluno, professor, coordenador ou administrador |
| **UsuarioCredencial** | Credencial de acesso e controle de tentativas de autenticação e versão dos tokens JWT | Usuario (1:0..1) |
| **UsuarioTotp** | Configuração do autenticador TOTP, segredo criptografado, último passo e datas de configuração e ativação | Usuario (1:0..1); FK para UsuarioCredencial no banco |
| **Curso** | Formação acadêmica oferecida pela instituição | Usuario responsável (N:1), GradeCurso, Matricula e CursoPermissao (1:N) |
| **Disciplina** | Componente curricular reutilizável | Usuario responsável (N:1), GradeCurso e Turma (1:N) |
| **GradeCurso** | Composição curricular, fase e carga horária da disciplina no curso | Curso e Disciplina (N:1) |
| **CursoPermissao** | Permissão delegada a um coordenador para operar sobre um curso | Curso, Usuario destinatário e Usuario concedente (N:1) |
| **Turma** | Oferta de uma disciplina em determinado período letivo | Disciplina, Usuario responsável e professor opcional (N:1), Enturmacao (1:N), Planejamento (1:0..1), GradeHorarioTurma (1:N) |
| **Matricula** | Vínculo acadêmico entre aluno e curso | Usuario aluno e Curso (N:1), Enturmacao (1:N) |
| **Enturmacao** | Vínculo entre uma matrícula e uma turma, com situação acadêmica própria | Matricula e Turma (N:1) |
| **GradeHorarioTurma** | Intervalo semanal de aulas, com dia da semana e horários de início e fim | Turma (N:1) |
| **Planejamento** | Objetivos, metodologia, conteúdo programático e critérios de avaliação | Turma (1:1) |

```mermaid
erDiagram
    USUARIO ||--o| USUARIO_CREDENCIAL : possui
    USUARIO_CREDENCIAL ||--o| USUARIO_TOTP : protege
    USUARIO ||--o{ OPERACAO_PENDENTE : solicita
    USUARIO ||--o{ AVISO_SEGURANCA_ENVIO : recebe
    USUARIO ||--o{ CURSO : responsavel
    USUARIO ||--o{ DISCIPLINA : responsavel
    USUARIO ||--o{ CURSO_PERMISSAO : recebe
    CURSO ||--o{ CURSO_PERMISSAO : possui
    CURSO ||--o{ GRADE_CURSO : contem
    DISCIPLINA ||--o{ GRADE_CURSO : compoe
    DISCIPLINA ||--o{ TURMA : ofertada
    USUARIO ||--o{ TURMA : responsavel
    USUARIO o|--o{ TURMA : leciona
    CURSO ||--o{ MATRICULA : recebe
    USUARIO ||--o{ MATRICULA : aluno
    MATRICULA ||--o{ ENTURMACAO : origina
    TURMA ||--o{ ENTURMACAO : recebe
    TURMA ||--o| PLANEJAMENTO : possui
    TURMA ||--o{ GRADE_HORARIO_TURMA : possui
```

A matrícula é realizada no curso, enquanto a enturmação vincula uma matrícula existente a uma turma. Uma turma é uma oferta de disciplina, podendo atender alunos de diferentes cursos. O professor é vinculado separadamente após a criação da turma.

Os cursos possuem os estados `EM_PLANEJAMENTO` e `PUBLICADO`. O estado da turma é calculado pelas suas datas: `AGENDADA`, `PLANEJAMENTO`, `EM_ANDAMENTO`, `FINALIZACAO` e `ENCERRADA`. A enturmação possui os estados `ENTURMADO`, `CURSANDO`, `APROVADO`, `REPROVADO`, `AFASTADO` e `CANCELADO`.

A entidade RegistroPendente pertence ao histórico da V001 e foi substituída por OperacaoPendente na V009. O diagrama omite a cardinalidade de recuperacao_senha_limite até a confirmação do SQL.

Atributos, tipos e detalhes adicionais devem ser mantidos em [modelo-de-dominio.md](api-curso-online/docs/modelo-de-dominio.md), que também precisa acompanhar a nova modelagem.

## Migrations

As migrations ficam em `api-curso-online/src/main/resources/db/migration` (ou `src/main/resources/db/migration` a partir do módulo da API). O Flyway aplica as versões em ordem e registra o histórico em `flyway_schema_history`.

| Versão | Arquivo | Finalidade |
|---|---|---|
| V001 | `V001__identidade_acesso.sql` | Usuários, papéis, credenciais, registro pendente e administrador inicial. |
| V002 | `V002__criar_dominio_academico.sql` | Curso, disciplina, grade curricular, matrícula, turma, enturmação e planejamento. |
| V003 | `V003__autorizacao_academica.sql` | Status do curso, dono da disciplina e permissões de curso. |
| V004 | `V004__tornar_professor_turma_opcional.sql` | Professor opcional na turma. |
| V005 | `V005__adicionar_status_enturmacao.sql` | Status da enturmação. |
| V006 | `V006__criar_grade_horario_turma.sql` | Grade semanal de horários, restrições e índice. |
| V007 | `V007__adicionar_unidade_duracao_curso.sql` | Unidade de duração do curso; registros anteriores recebem MES. |
| V008 | `V008__criar_usuario_totp.sql` | Configuração TOTP, com FK para usuario_credencial e exclusão em cascata. |
| V009 | `V009__generalizar_operacao_pendente.sql` | Substituição de registro_pendente por operacao_pendente, com ID próprio e tipo de operação. |
| V010 | `V010__seguranca_operacoes_pendentes.sql` | Segurança das operações pendentes e controle de avisos e solicitações. |
| V011 | `V011__recuperacao_senha.sql` | Persistência do controle de recuperação de senha e versionamento da credencial JWT. |

As descrições de V009 a V011 refletem os nomes dos arquivos, o serviço de autenticação e o schema observado; a distribuição exata das alterações deve ser conferida no SQL. A tabela `recuperacao_senha_limite` existe no banco, mas suas restrições e cardinalidade ainda precisam ser verificadas. Não altere migrations já aplicadas: novas alterações devem receber uma versão posterior.

## Rotas

### As que já funcionam

A relação abaixo reúne as operações do contrato acadêmico fornecido e as rotas de horários e autenticação em dois fatores conferidas nos controllers da branch `main`. Inclui também as duas rotas públicas de recuperação de senha identificadas na configuração de segurança e no serviço; seus status devem ser conferidos no controller. A presença no contrato não comprova, isoladamente, a execução bem-sucedida de cada rota.

As listagens paginadas utilizam `page`, `size` e `sort`, com página inicial 0 e tamanho padrão 10. A ordenação é opcional. As respostas paginadas utilizam `PageResponse`, com `content`, `page`, `size`, `totalElements` e `totalPages`. As listagens de grade curricular, permissões e horários retornam listas simples.

As rotas de registro, verificação de e-mail e login (incluindo `/auth/login/2fa`), solicitação de recuperação e redefinição de senha são públicas. As rotas de gerenciamento de 2FA e as demais rotas protegidas exigem JWT Bearer com escopo `acesso` e as permissões aplicáveis.

**Autenticação**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `POST` | `/auth/verify-email` | Verificar e-mail | — | `200` | `400`, `429` |
| `POST` | `/auth/resend-verification` | Reenviar código de verificação | — | `202` | `400`, `429` |
| `POST` | `/auth/register` | Requisitar criação de conta | — | `202` | `400`, `429` |
| `POST` | `/auth/forgot-password` | Solicitar ou reenviar código de recuperação, com resposta genérica | — | `202` | `400` |
| `POST` | `/auth/change-password` | Redefinir senha mediante código de recuperação | — | `204` | `400` |
| `POST` | `/auth/login` | Validar senha e emitir acesso ou desafio | — | `200`, `202` | `400`, `401`, `429` |
| `POST` | `/auth/login/2fa` | Confirmar desafio e código TOTP | — | `200` | `400`, `401`, `429` |
| `GET` | `/auth/2fa/status` | Consultar estado do segundo fator | — | `200` | `401`, `403` |
| `POST` | `/auth/2fa/configurar` | Gerar segredo e QR Code mediante senha | — | `200` | `400`, `401`, `403`, `429` |
| `POST` | `/auth/2fa/ativar` | Validar código e ativar TOTP | — | `200` | `400`, `401`, `403`, `429` |
| `POST` | `/auth/2fa/desativar` | Desativar TOTP mediante senha e código | — | `204` | `400`, `401`, `403`, `429` |

**Usuários**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/usuarios` | Listar usuários | — | `200` | `401`, `403` |
| `POST` | `/usuarios` | Cadastrar usuário | — | `201` | `400`, `401`, `403`, `409` |
| `GET` | `/usuarios/{id}` | Consultar usuário | — | `200` | `401`, `403`, `404` |
| `DELETE` | `/usuarios/{id}` | Remover usuário | — | `204` | `401`, `403`, `404`, `409` |
| `PATCH` | `/usuarios/{id}` | Atualizar usuário | — | `200` | `400`, `401`, `403`, `404`, `409` |
| `GET` | `/usuarios/me` | Consultar meu perfil | — | `200` | `401`, `404` |

**Cursos**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/cursos` | Listar cursos | — | `200` | `401`, `403` |
| `POST` | `/cursos` | Cadastrar curso com unidade de duração | RN-07 | `201` | `400`, `401`, `403` |
| `POST` | `/cursos/{id}/publicar` | Publicar curso | RN-02 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/cursos/{id}/despublicar` | Despublicar curso | — | `200` | `401`, `403`, `404` |
| `GET` | `/cursos/{id}` | Consultar detalhes do curso | — | `200` | `401`, `403`, `404` |
| `DELETE` | `/cursos/{id}` | Remover curso sem itens de grade, matrículas ou turmas vinculadas | — | `204` | `400`, `401`, `403`, `404` |
| `PATCH` | `/cursos/{id}` | Atualizar curso e validar a duração em horas | RN-07 | `200` | `400`, `401`, `403`, `404` |

**Cursos — Permissões**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/cursos/{idCurso}/permissoes` | Listar permissões do curso | — | `200` | `401`, `403`, `404` |
| `POST` | `/cursos/{idCurso}/permissoes` | Conceder permissão | — | `201` | `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/cursos/{idCurso}/permissoes/{idPermissao}` | Revogar permissão | — | `204` | `401`, `403`, `404` |

**Disciplinas**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/disciplinas` | Listar disciplinas | — | `200` | `401`, `403` |
| `POST` | `/disciplinas` | Cadastrar disciplina | — | `201` | `400`, `401`, `403` |
| `DELETE` | `/disciplinas/{id}` | Remover disciplina | — | `204` | `401`, `403`, `404`, `409` |
| `PATCH` | `/disciplinas/{id}` | Atualizar disciplina | — | `200` | `400`, `401`, `403`, `404` |

**Cursos — Grade Curricular**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/cursos/{idCurso}/grades` | Consultar grade curricular | — | `200` | `401`, `403`, `404` |
| `GET` | `/cursos/{idCurso}/grades/{idGrade}` | Consultar item da grade | — | `200` | `401`, `403`, `404` |
| `POST` | `/cursos/{idCurso}/grades` | Adicionar disciplina à grade | RN-01 | `201` | `400`, `401`, `403`, `404` |
| `DELETE` | `/cursos/{idCurso}/grades/{idGrade}` | Remover disciplina da grade sem turma vinculada | — | `204` | `400`, `401`, `403`, `404` |
| `PATCH` | `/cursos/{idCurso}/grades/{idGrade}` | Atualizar item da grade curricular | RN-01 | `200` | `400`, `401`, `403`, `404` |

**Cursos — Matrículas**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/cursos/{idCurso}/matriculas` | Listar matrículas do curso | — | `200` | `401`, `403`, `404` |
| `POST` | `/cursos/{idCurso}/matriculas` | Matricular aluno no curso | — | `201` | `400`, `401`, `403`, `404` |
| `GET` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Consultar matrícula | — | `200` | `401`, `403`, `404` |
| `DELETE` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Remover matrícula sem enturmações | — | `204` | `400`, `401`, `403`, `404` |
| `PATCH` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Atualizar matrícula | — | `200` | `400`, `401`, `403`, `404` |

**Turmas**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `PUT` | `/turmas/{id}/professor` | Vincular professor à turma | — | `200` | `400`, `401`, `403`, `404` |
| `DELETE` | `/turmas/{id}/professor` | Desvincular professor da turma | — | `204` | `401`, `403`, `404` |
| `GET` | `/turmas` | Listar turmas conforme papel e vínculo | — | `200` | `401`, `403` |
| `POST` | `/turmas` | Cadastrar turma | — | `201` | `400`, `401`, `403`, `404` |
| `GET` | `/turmas/{id}` | Consultar turma conforme papel e vínculo | — | `200` | `401`, `403`, `404` |
| `DELETE` | `/turmas/{id}` | Remover turma sem enturmações ou planejamento | — | `204` | `400`, `401`, `403`, `404` |
| `PATCH` | `/turmas/{id}` | Atualizar turma | — | `200` | `400`, `401`, `403`, `404` |

**Turmas — Enturmações**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/turmas/{idTurma}/alunos` | Listar dados dos alunos para gestor ou professor vinculado | — | `200` | `401`, `403`, `404` |
| `GET` | `/turmas/{idTurma}/alunos/colegas` | Aluno consulta somente os nomes dos colegas da própria turma | — | `200` | `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno cuja grade contém a disciplina | RN-03, RN-08 | `201` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/retornar` | Registrar retorno do aluno | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/reprovar` | Reprovar aluno | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` | Iniciar disciplina | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/iniciar` | Iniciar IDs informados ou todos os alunos elegíveis | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/cancelar` | Cancelar enturmação | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/aprovar` | Aprovar aluno | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/afastar` | Afastar aluno | RN-04 | `200` | `400`, `401`, `403`, `404` |
| `GET` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Consultar a enturmação (aluno só consulta a própria) | — | `200` | `401`, `403`, `404` |
| `DELETE` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Excluir enturmação | RN-05 | `204` | `400`, `401`, `403`, `404` |

**Turmas — Planejamento Acadêmico**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/turmas/{idTurma}/planejamento` | Consultar planejamento acadêmico | — | `200` | `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/planejamento` | Cadastrar planejamento acadêmico | RN-06 | `201` | `400`, `401`, `403`, `404` |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento acadêmico | RN-06 | `200` | `400`, `401`, `403`, `404` |

**Turmas — Grade de horários**

As operações de horário são restritas ao papel `ADMIN` na implementação atual. Os intervalos são recorrentes por dia da semana, sem sobreposição na mesma turma. O conflito docente considera os períodos de aulas das turmas e a ocorrência do dia da semana na interseção das datas.

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `GET` | `/turmas/{idTurma}/horarios` | Listar horários da turma | — | `200` | `401`, `403`, `404` |
| `GET` | `/turmas/{idTurma}/horarios/{idHorario}` | Consultar horário | — | `200` | `401`, `403`, `404` |
| `POST` | `/turmas/{idTurma}/horarios` | Cadastrar intervalo semanal | RN-09 a RN-12 | `201` | `400`, `401`, `403`, `404` |
| `PATCH` | `/turmas/{idTurma}/horarios/{idHorario}` | Atualizar intervalo semanal | RN-09 a RN-12 | `200` | `400`, `401`, `403`, `404` |
| `DELETE` | `/turmas/{idTurma}/horarios/{idHorario}` | Remover intervalo semanal | — | `204` | `401`, `403`, `404` |

Exemplo de criação de curso (contrato atual):

```http
POST /cursos
Authorization: Bearer <token>
Content-Type: application/json
{
  "nome": "Desenvolvimento Backend",
  "descricao": "Curso de desenvolvimento de APIs REST",
  "grau": "Técnico",
  "duracao": 12,
  "unidadeDuracao": "MES",
  "cargaHoraria": 800
}
```

Resposta ilustrativa, `201 Created`:

```json
{
  "id": 1,
  "nome": "Desenvolvimento Backend",
  "descricao": "Curso de desenvolvimento de APIs REST",
  "grau": "Técnico",
  "duracao": 12,
  "unidadeDuracao": "MES",
  "cargaHoraria": 800,
  "status": "EM_PLANEJAMENTO",
  "dono": { "id": 2, "nome": "Coordenador" }
}
```

A unidade de duração faz parte do contrato e da persistência do curso.

### Erros

As exceções de negócio e de recurso não encontrado utilizam o formato `ErroDTO` conforme o tratamento centralizado da API. Exemplo ilustrativo de violação da RN-01:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "A disciplina já integra a grade curricular deste curso.",
  "caminho": "/cursos/1/grades",
  "timestamp": "2026-11-30T14:00:00",
  "campos": []
}
```

| Código | Significado |
|---|---|
| 400 | Dados inválidos ou regra de negócio violada |
| 401 | Autenticação ausente ou inválida |
| 403 | Acesso negado |
| 404 | Recurso não encontrado ou indisponível ao usuário |
| 409 | Conflito cadastral, de unicidade ou vínculo impeditivo, quando tratado |
| 429 | Limite de tentativas ou solicitações excedido, conforme operação de autenticação |

O contrato OpenAPI deve permanecer sincronizado com o tratamento centralizado de exceções. Os códigos da tabela incluem erros esperados pelas regras de negócio, mesmo quando não declarados explicitamente nas anotações Swagger.

O contrato completo está disponível em `/v3/api-docs` e deverá ser refletido em [docs/contrato-da-api.md](api-curso-online/docs/contrato-da-api.md).

## Como executar

Pré-requisitos: JDK 25, Docker com Docker Compose, Git e OpenSSL (Linux/macOS). No Windows, os comandos PowerShell abaixo utilizam o gerador criptográfico do .NET, sem necessidade de OpenSSL.

### Linux e macOS

```bash
git clone https://github.com/LaurenceFluciano/cursos-online-api.git
cd cursos-online-api/api-curso-online
# Configure as variáveis de ambiente.
export ADMIN_EMAIL="admin@example.com"
export JWT_SEGREDO="$(openssl rand -hex 32)"
export TOTP_CHAVE="$(openssl rand -base64 32)"
export SENDER_TYPE="console"
docker compose up -d
./mvnw spring-boot:run
```

### Windows (PowerShell)

```powershell
git clone https://github.com/LaurenceFluciano/cursos-online-api.git
cd cursos-online-api/api-curso-online
# Configure as variáveis de ambiente.
$env:ADMIN_EMAIL = "admin@example.com"
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwt = New-Object byte[] 32
$totp = New-Object byte[] 32
$rng.GetBytes($jwt)
$rng.GetBytes($totp)
$rng.Dispose()
$env:JWT_SEGREDO = [Convert]::ToBase64String($jwt)
$env:TOTP_CHAVE = [Convert]::ToBase64String($totp)
$env:SENDER_TYPE = "console"
docker compose up -d
.\mvnw.cmd spring-boot:run
```

**Importante:** gere as chaves criptográficas apenas na configuração inicial

e preserve seus valores para as próximas execuções. A substituição da chave

TOTP impede a validação dos autenticadores anteriormente cadastrados.

A variável `JWT_SEGREDO` é opcional. Quando não informada, a aplicação

gera e armazena automaticamente a chave em `secrets/jwt.key` em sistemas com suporte a permissões POSIX. No Windows, configure `JWT_SEGREDO` explicitamente, como no exemplo acima.

No modo `console`, os códigos de verificação de e-mail são exibidos

no terminal da aplicação.

Execute os comandos no diretório `api-curso-online`. O PostgreSQL utiliza a porta externa 5437. As variáveis definidas nos exemplos valem para o terminal atual; armazene seus valores em local seguro e recarregue-os em novas sessões, sem gerar novas chaves. Não versione segredos reais nem o diretório `secrets/`. O modo `console` destina-se apenas ao desenvolvimento e à avaliação local.

O Flyway aplica as migrations na inicialização. O administrador inicial é criado pela migration de identidade com o e-mail `ADMIN_EMAIL`. Para ativar seu acesso, execute `POST /auth/register` com esse mesmo e-mail, nome e senha; obtenha o código no console e execute `POST /auth/verify-email` com e-mail, senha e código. Depois, realize o login. Alterar `ADMIN_EMAIL` após a migration inicial não altera automaticamente o administrador existente.

Com a API no ar:

| Endereço | O que é |
|---|---|
| <http://localhost:8080/swagger-ui.html> | Swagger UI, documentação interativa com Try it out |
| <http://localhost:8080/v3/api-docs> | Contrato OpenAPI em JSON |

### Autenticação Padrão

Para autenticar no Swagger, caso o segundo fator não esteja ativo, execute `POST /auth/login`, copie o `accessToken` e utilize o botão **Authorize**, informando somente o token, sem acrescentar manualmente `Bearer`. No Postman, importe `http://localhost:8080/v3/api-docs` e configure a autenticação Bearer Token nas requisições protegidas.

Para parar: `Ctrl+C` na API e `docker compose stop` no banco. Para reinicializar completamente o banco de desenvolvimento, utilize `docker compose down -v` e suba novamente. **Esse comando apaga os dados armazenados nos volumes do Compose.**

### Autenticação em dois fatores (2FA)

A aplicação permite habilitar opcionalmente a autenticação em dois fatores

utilizando TOTP, compatível com aplicativos como Google Authenticator,

Microsoft Authenticator e 2FAS.

#### Configuração e ativação

1. Autentique-se normalmente e configure o token de acesso no Swagger.
2. Execute `POST /auth/2fa/configurar`, informando sua senha atual.
3. Adicione a conta ao aplicativo autenticador utilizando o QR Code

   (`qrCodeSvg`) ou informando manualmente o campo `segredo` retornado pela API.

4. Execute `POST /auth/2fa/ativar`, informando o código de seis dígitos

   apresentado pelo aplicativo autenticador.

Para configuração manual do autenticador, utilize o algoritmo SHA-1,

seis dígitos e intervalo de 30 segundos.

#### Login com 2FA ativo

1. Execute `POST /auth/login`, informando o e-mail e a senha.
2. A API retornará `202 Accepted`, indicando que existe um segundo fator

   pendente (`segundoFatorPendente: true`).

3. Copie o valor do campo `desafio`.
4. Execute `POST /auth/login/2fa`, informando o desafio e o código atual

   apresentado pelo aplicativo autenticador:

```json
{
    "desafio": "TOKEN_DE_DESAFIO",
    "codigo": "123456"
}
```

5. Após a validação, a API retornará `200 OK` com o `accessToken`.
6. Utilize o token de acesso no botão **Authorize** do Swagger ou na

   autenticação Bearer Token do Postman.

O desafio possui validade de cinco minutos e não permite acessar os

endpoints protegidos da aplicação.

#### Gerenciamento do segundo fator

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | `/auth/2fa/status` | Consultar o estado do segundo fator |
| POST | `/auth/2fa/configurar` | Gerar o segredo e o QR Code |
| POST | `/auth/2fa/ativar` | Confirmar e ativar o segundo fator |
| POST | `/auth/2fa/desativar` | Desativar mediante senha e código TOTP |

**Observações:**

- Um código TOTP correspondente a um intervalo já utilizado não pode

  ser reutilizado. Aguarde a geração do próximo código.

- Mantenha o relógio do dispositivo autenticador sincronizado.
- Não compartilhe o segredo TOTP, a URI de configuração ou o QR Code.
- Preserve a variável `TOTP_CHAVE` entre as execuções da aplicação.

  Sua substituição impede a validação dos autenticadores já cadastrados.

### Recuperação de senha

1. Execute `POST /auth/forgot-password` com o e-mail cadastrado:

```json
{
  "email": "pessoa@example.com"
}
```

A resposta esperada é `202 Accepted`, com mensagem genérica, inclusive quando a conta não existe ou o envio não é permitido naquele momento. No modo `console`, consulte o código de recuperação no terminal quando houver envio.

2. Execute `POST /auth/change-password`:

```json
{
  "email": "pessoa@example.com",
  "codigo": "123456",
  "novaSenha": "NovaSenhaSegura!2030"
}
```

A resposta esperada é `204 No Content`. O código expira em 15 minutos e é invalidado após três tentativas incorretas. A nova senha deve respeitar a política de senhas da aplicação. A operação concluída não pode ser reutilizada. Um aviso de alteração de senha é solicitado ao serviço de e-mail; falhas de envio são registradas no log.

3. Realize novo login. Os JWTs emitidos com versões anteriores da credencial são rejeitados. Caso o TOTP esteja ativo, conclua também `/auth/login/2fa` com um novo desafio.

Os status HTTP das duas rotas de recuperação são os previstos no fluxo; devem ser conferidos no controller e no OpenAPI atualizado. Não é necessário desativar o segundo fator para recuperar a senha.

## Situação do projeto

| Parte | Situação |
|---|---|
| Desenho | Modelo acadêmico e regras RN-01 a RN-12 documentados; leitura de turma considera papel, vínculo e período. |
| Estrutura | Camadas acadêmicas e de identidade organizadas; 68 operações relacionadas na seção Rotas; migrations V001 a V011 identificadas, com V012 ainda a confirmar. |
| API e regras | RN-07 a RN-12, início em lote, consultas por papel e bloqueios de exclusão incorporados à documentação. Grade de horários exercitada por script HTTP (47 verificações aprovadas, uma não executada). Há testes unitários de autenticação e recuperação de senha; a execução integral da suíte Maven não foi confirmada. A validação de conflitos em alterações de professor/datas e redução de vagas ainda deve ser revisada. |
| Segurança | JWT Bearer, papéis, delegação de permissões, autorização contextual, verificação de e-mail, bloqueio de tentativas, TOTP validado com aplicativo autenticador e criptografia AES-GCM. Recuperação de senha implementada, com limite de envio, código temporário e versionamento JWT. Integração do versionamento com TOTP em revisão; consumo único do desafio e revalidação da versão sob bloqueio ainda pendentes. WebAuthn e multi-tenancy não fazem parte da implementação atual. |
| Documentação | README atualizado com base no contrato fornecido, nas configurações e nos controllers conferidos na branch `main`. Documentos complementares e anotações de erros devem acompanhar a versão atual. |

## Documentação

| Documento | O que tem |
|---|---|
| [Modelo de domínio](api-curso-online/docs/modelo-de-dominio.md) | Entidades, relacionamentos, diagrama das tabelas, migrations e detalhamento das alterações de código. |
| [Contrato da API](api-curso-online/docs/contrato-da-api.md) | Rotas, DTOs, exemplos de JSON e erros; sincronizar com o OpenAPI atual. |
| [Autoavaliação](api-curso-online/docs/autoavaliacao.md) | Critérios da revisão do código, marcados pelo grupo. |
| [Swagger UI](http://localhost:8080/swagger-ui.html) | Documentação interativa da API em execução. |
| [OpenAPI JSON](http://localhost:8080/v3/api-docs) | Contrato gerado pela aplicação em execução. |
