# EduBeans - Online Courses

Sistema destinado a uma instituição de ensino e cursos técnicos, permitindo que estudantes com acesso à internet possam estudar a distância, independentemente de sua localização geográfica. A plataforma oferece gerenciamento acadêmico institucional nas modalidades EAD e REMOTO.

Projeto Final da disciplina de Backend (Engenharia de Software, SATC). **Etapa 1: arquitetura do backend.**

## Índice

- [Integrantes](#integrantes)
- [O problema](#o-problema)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Entidades](#entidades)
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
| RN-01 | Unicidade de disciplina na grade curricular: uma mesma disciplina não poderá integrar mais de uma vez a grade curricular de um mesmo curso, independentemente da fase e do status de publicação do curso. | `GradeCursoService`, `GradeCursoRepository` e restrição UNIQUE prevista no banco | `POST /cursos/{idCurso}/grades`, `PATCH /cursos/{idCurso}/grades/{idGrade}` |
| RN-02 | Consistência da carga horária curricular: um curso somente poderá ser publicado quando a soma das cargas horárias dos componentes de sua grade curricular for igual à carga horária total definida para o curso. Durante o planejamento, divergências são permitidas. | `CursoService.publicar`, `GradeCursoRepository` | `POST /cursos/{id}/publicar` |
| RN-03 | Período permitido para enturmação: uma turma somente poderá receber novos alunos enquanto estiver agendada ou com as aulas em andamento. | `EnturmacaoService.cadastrar` | `POST /turmas/{idTurma}/alunos` |
| RN-04 | Situação acadêmica do aluno na turma: a alteração da situação acadêmica do aluno deverá respeitar sua situação atual e o período de execução da turma, conforme as condições detalhadas abaixo. | `EnturmacaoService` | `POST /turmas/{idTurma}/alunos/{idEnturmacao}/{acao}` (seis operações específicas) |
| RN-05 | Exclusão de enturmação: uma enturmação somente poderá ser excluída antes do início das aulas, desde que o aluno permaneça na situação de enturmado. | `EnturmacaoService.remover` | `DELETE /turmas/{idTurma}/alunos/{idEnturmacao}` |
| RN-06 | Planejamento acadêmico da turma: somente o professor responsável pela turma poderá elaborar, atualizar ou excluir seu planejamento acadêmico, desde que a turma esteja no período de planejamento ou com as aulas em andamento. | `PlanejamentoService` | `POST`, `PATCH`, `DELETE /turmas/{idTurma}/planejamento` |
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

- Controle detalhado do cronograma de horários das aulas (dias da semana e horários).
- Exigência de cadastro do PPC (Projeto Pedagógico de Curso) como condição para publicação de cursos.
- Funcionalidades de ensino não demonstradas no contrato atual, como entrega de atividades, videoconferência e lançamento de notas detalhadas.

## Tecnologias

| O quê | Qual |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 3.5 (Web, Validation, Data JPA) |
| Persistência | Hibernate / Jakarta Persistence |
| Banco de dados | PostgreSQL 16, em Docker |
| Migrations | Flyway |
| Segurança | Spring Security, OAuth2 Resource Server, JWT Bearer, BCrypt |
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

**Segurança — Carta C4: Guardião.** A autenticação utiliza JWT Bearer. A autorização combina papéis institucionais (RBAC), relacionamento com o recurso (ReBAC) e atributos como a situação de publicação (ABAC). Os controllers utilizam `@PreAuthorize`; as políticas contextuais do domínio complementam essas verificações. As permissões de curso podem ser concedidas e revogadas pela administração para permitir planejamento colaborativo entre coordenadores.

Cursos nascem em planejamento. Cursos publicados e suas grades ficam visíveis aos membros da instituição; cursos em planejamento permanecem restritos aos responsáveis autorizados e administradores. As permissões delegáveis são `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR` e `REMOVER`.

**Mapa da estrutura.** Os estados indicam a estrutura documentada nas implementações discutidas e no OpenAPI fornecido, não uma certificação de testes executados. As migrations são indicadas por versão quando conhecidas; os nomes e a aplicação das versões locais mais recentes devem ser conferidos antes da entrega.

| Entidade | Migration | Model | Repository | DTOs | Mapper | Service | Controller |
|---|---|---|---|---|---|---|---|
| Usuario | V001 (identidade) | `Usuario`, implementada | `UsuarioRepository` | `UsuarioRequest`, `UsuarioUpdateRequest`, `UsuarioResponse` | Conversão de usuário | `UsuarioService` | `UsuarioController` |
| UsuarioCredencial | V001 | `UsuarioCredencial` | `UsuarioCredencialRepository` | DTOs de autenticação | `UsuarioCredencialMapper` | `AuthService` | `AuthController` |
| RegistroPendente | V001 | `RegistroPendente` | `RegistroPendenteRepository` | `RegisterRequest`, `VerifyEmailRequest`, `ResendVerificationRequest` | Conversão interna | `AuthService` | `AuthController` |
| Curso | V002, V003, V006 | `Curso` | `CursoRepository` | `CursoRequest`, `CursoUpdateRequest`, `CursoResponse`, `CursoDetalheResponse`, `CursoDonoResponse` | `CursoMapper` | `CursoService` | `CursoController` |
| Disciplina | V002 | `Disciplina` | `DisciplinaRepository` | `DisciplinaRequest`, `DisciplinaUpdateRequest`, `DisciplinaResponse` | `DisciplinaMapper` | `DisciplinaService` | `DisciplinaController` |
| GradeCurso | V002 | `GradeCurso` | `GradeCursoRepository` | `GradeCursoRequest`, `GradeCursoUpdateRequest`, `GradeCursoResponse` | `GradeCursoMapper` | `GradeCursoService` | `GradeCursoController` |
| CursoPermissao | V003 | `CursoPermissao` | `CursoPermissaoRepository` | `CursoPermissaoRequest`, `CursoPermissaoResponse` | `CursoPermissaoMapper` | `CursoPermissaoService` | `CursoPermissaoController` |
| Turma | V002 | `Turma` | `TurmaRepository` | `TurmaRequest`, `TurmaUpdateRequest`, `TurmaResponse`, `TurmaProfessorRequest` e DTOs relacionados | `TurmaMapper` | `TurmaService` | `TurmaController` |
| Matricula | V002 | `Matricula` | `MatriculaRepository` | `MatriculaRequest`, `MatriculaUpdateRequest`, `MatriculaResponse` e DTOs relacionados | `MatriculaMapper` | `MatriculaService` | `MatriculaController` |
| Enturmacao | V002, V005 | `Enturmacao` | `EnturmacaoRepository` | `EnturmacaoRequest`, `IniciarEnturmacoesRequest`, `EnturmacaoResponse`, `TurmaColegaResponse`, `EnturmacaoTurmaResponse` | `EnturmacaoMapper` | `EnturmacaoService` | `EnturmacaoController` |
| Planejamento | V002 | `Planejamento` | `PlanejamentoRepository` | `PlanejamentoRequest`, `PlanejamentoUpdateRequest`, `PlanejamentoResponse` | `PlanejamentoMapper` | `PlanejamentoService` | `PlanejamentoController` |

Classes compartilhadas: `PageResponse` e `PageMapper` (paginação), `ErroDTO`, `CampoErroDTO` e `ApiExceptionHandler` (erros), `RecursoNaoEncontradoException` e `RegraDeNegocioException` (exceções de negócio), `UsuarioAtual`, `CursoAuthorization`, `TurmaAuthorization` e `DisciplinaAuthorization` (segurança contextual).

## Entidades

| Entidade | O que representa | Como se relaciona |
|---|---|---|
| **Usuario** | Identidade de uma pessoa na plataforma, com papéis institucionais | Possui papéis, credencial e registros de ativação; pode ser aluno, professor, coordenador ou administrador |
| **UsuarioCredencial** | Credencial de acesso e controle de tentativas de autenticação | Usuario (1:1) |
| **RegistroPendente** | Solicitação de ativação de acesso e verificação de e-mail | Usuario (1:1 no modelo inicial) |
| **Curso** | Formação acadêmica oferecida pela instituição | Usuario responsável (N:1), GradeCurso, Matricula e CursoPermissao (1:N) |
| **Disciplina** | Componente curricular reutilizável | Usuario responsável (N:1), GradeCurso e Turma (1:N) |
| **GradeCurso** | Composição curricular, fase e carga horária da disciplina no curso | Curso e Disciplina (N:1) |
| **CursoPermissao** | Permissão delegada a um coordenador para operar sobre um curso | Curso, Usuario destinatário e Usuario concedente (N:1) |
| **Turma** | Oferta de uma disciplina em determinado período letivo | Disciplina, Usuario responsável e professor opcional (N:1), Enturmacao (1:N), Planejamento (1:0..1) |
| **Matricula** | Vínculo acadêmico entre aluno e curso | Usuario aluno e Curso (N:1), Enturmacao (1:N) |
| **Enturmacao** | Vínculo entre uma matrícula e uma turma, com situação acadêmica própria | Matricula e Turma (N:1) |
| **Planejamento** | Objetivos, metodologia, conteúdo programático e critérios de avaliação | Turma (1:1) |

```mermaid
erDiagram
    USUARIO ||--o| USUARIO_CREDENCIAL : possui
    USUARIO ||--o| REGISTRO_PENDENTE : solicita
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
```

A matrícula é realizada no curso, enquanto a enturmação vincula uma matrícula existente a uma turma. Uma turma é uma oferta de disciplina, podendo atender alunos de diferentes cursos. O professor é vinculado separadamente após a criação da turma.

Os cursos possuem os estados `EM_PLANEJAMENTO` e `PUBLICADO`. O estado da turma é calculado pelas suas datas: `AGENDADA`, `PLANEJAMENTO`, `EM_ANDAMENTO`, `FINALIZACAO` e `ENCERRADA`. A enturmação possui os estados `ENTURMADO`, `CURSANDO`, `APROVADO`, `REPROVADO`, `AFASTADO` e `CANCELADO`.

Atributos, tipos e detalhes adicionais devem ser mantidos em [modelo-de-dominio.md](api-curso-online/docs/modelo-de-dominio.md), que também precisa acompanhar a nova modelagem.

## Rotas

### As que já funcionam

A relação abaixo corresponde às operações expostas no OpenAPI fornecido. A presença no contrato não comprova, isoladamente, a execução bem-sucedida de cada rota.

As listagens paginadas utilizam `page`, `size` e `sort`, com página inicial 0 e tamanho padrão 10. A ordenação é opcional. As respostas paginadas utilizam `PageResponse`, com `content`, `page`, `size`, `totalElements` e `totalPages`. As listagens de grade curricular e permissões retornam listas simples.

As rotas de autenticação são públicas. As demais exigem JWT Bearer e as permissões aplicáveis.

**Autenticação**

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
|---|---|---|---|---|---|
| `POST` | `/auth/verify-email` | Verificar e-mail | — | `200` | `400`, `429` |
| `POST` | `/auth/resend-verification` | Reenviar código de verificação | — | `202` | `400`, `429` |
| `POST` | `/auth/register` | Requisitar criação de conta | — | `202` | `400`, `429` |
| `POST` | `/auth/login` | Autenticar usuário | — | `200` | `400`, `401`, `429` |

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
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno cuja grade contém a disciplina | RN-03 | `201` | `400`, `401`, `403`, `404` |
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
| `DELETE` | `/turmas/{idTurma}/planejamento` | Excluir planejamento acadêmico | RN-06 | `204` | `400`, `401`, `403`, `404` |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento acadêmico | RN-06 | `200` | `400`, `401`, `403`, `404` |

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

O contrato OpenAPI ainda apresenta schemas de sucesso em algumas respostas de erro e não declara o `400` da publicação de curso (RN-02). Esses pontos devem ser sincronizados com o tratamento de exceções. A tabela de rotas reproduz os códigos documentados, acrescentando esse `400` esperado pela regra.

O contrato completo está disponível em `/v3/api-docs` e deverá ser refletido em [docs/contrato-da-api.md](docs/contrato-da-api.md).

## Como executar

Pré-requisitos: JDK 25, Docker com Docker Compose e Git.

```bash
git clone https://github.com/LaurenceFluciano/cursos-online-api.git
cd cursos-online-api/api-curso-online

# Configure as variáveis de ambiente exigidas pela versão local.
# Exemplos de variáveis de segurança (substitua pelos seus valores):
export ADMIN_EMAIL="admin@example.com"
export JWT_SEGREDO="$(openssl rand -hex 32)"

docker compose up -d
./mvnw spring-boot:run
```

No Windows, utilize `mvnw.cmd spring-boot:run` e configure as variáveis de ambiente conforme o terminal utilizado. Execute o Docker Compose no diretório onde estiver o arquivo de configuração. O PostgreSQL utiliza a porta 5437 no ambiente de desenvolvimento descrito. Configure também o serviço de e-mail e as demais variáveis exigidas pelo `application.properties` da versão atual. Não versione segredos reais.

O Flyway aplica as migrations na inicialização. O administrador inicial, quando criado pela migration de identidade, deve ativar seu acesso pelo fluxo de registro e verificação de e-mail.

Com a API no ar:

| Endereço | O que é |
|---|---|
| <http://localhost:8080/swagger-ui.html> | Swagger UI, documentação interativa com Try it out |
| <http://localhost:8080/v3/api-docs> | Contrato OpenAPI em JSON |

Para autenticar no Swagger, execute `POST /auth/login`, copie o `accessToken` e utilize o botão **Authorize**, informando somente o token, sem acrescentar manualmente `Bearer`. No Postman, importe `http://localhost:8080/v3/api-docs` e configure a autenticação Bearer Token nas requisições protegidas.

Para parar: `Ctrl+C` na API e `docker compose stop` no banco. Para reinicializar completamente o banco de desenvolvimento, utilize `docker compose down -v` e suba novamente. **Esse comando apaga os dados armazenados nos volumes do Compose.**

## Situação do projeto

| Parte | Situação |
|---|---|
| Desenho | Modelo acadêmico e regras RN-01 a RN-08 documentados; leitura de turma considera papel, vínculo e período. |
| Estrutura | Camadas e recursos acadêmicos apresentados na implementação; as novas rotas elevam o contrato esperado para 57 operações e 49 schemas. |
| API e regras | RN-07, início em lote, consultas por papel e bloqueios de exclusão descritos no código e no modelo de domínio. Compilação e testes de integração não foram executados nesta alteração. |
| Segurança | JWT Bearer, papéis, delegação de permissões de curso e autorização contextual de turma por responsável, professor e aluno. |
| Documentação | README atualizado com base no OpenAPI fornecido; documentos complementares e anotações de erros precisam acompanhar a versão atual. |

## Documentação

| Documento | O que tem |
|---|---|
| [Modelo de domínio](api-curso-online/docs/modelo-de-dominio.md) | Entidades, relacionamentos, diagrama das tabelas, migrations e detalhamento das alterações de código. |
| [Contrato da API](docs/contrato-da-api.md) | Rotas, DTOs, exemplos de JSON e erros; sincronizar com o OpenAPI atual. |
| [Autoavaliação](docs/autoavaliacao.md) | Critérios da revisão do código, marcados pelo grupo. |
| [Swagger UI](http://localhost:8080/swagger-ui.html) | Documentação interativa da API em execução. |
| [OpenAPI JSON](http://localhost:8080/v3/api-docs) | Contrato gerado pela aplicação em execução. |
