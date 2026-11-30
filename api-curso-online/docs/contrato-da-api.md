# Contrato da API

> O contrato descreve rotas, JSON e status da API. Esta revisão usa o OpenAPI fornecido e a alteração posterior da RN-06, que removeu a exclusão do planejamento.

## Convenções

| Item | Valor |
| --- | --- |
| Endereço base | `http://localhost:8080` |
| Formato | JSON na requisição e na resposta |
| Datas | `yyyy-MM-dd`; instantes em ISO 8601 |
| Erros | Formato `ErroDTO` para validações e regras de negócio; ver Erros |
| Paginação | Usuários, cursos, disciplinas, turmas, matrículas e enturmações: `PageResponse<T>`, `page=0`, `size=10`; `sort=propriedade,asc` ou `desc`, opcional. Grade e permissões retornam listas simples. |
| Autenticação | `Authorization: Bearer <token>` nas rotas protegidas; `/auth/*` documentadas são públicas. |
| Atualização | PATCH parcial; campos nulos normalmente ignorados pelos mappers. |
| Documentação viva | `http://localhost:8080/swagger-ui.html` e `/v3/api-docs` |

## Rotas

Coluna **Funciona**: `documentada` indica que a operação aparece no OpenAPI disponibilizado, sem afirmar que foi testada. São 53 operações após a remoção do DELETE de planejamento.

### Cursos

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos` | Listar cursos | Query `page`, `size`, `sort` | `PageResponseCursoResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/cursos` | Cadastrar curso | `CursoRequest` | `CursoResponse` | `201` | `400`, `401`, `403` | documentada |
| `GET` | `/cursos/{id}` | Consultar detalhes do curso | Nenhuma | `CursoDetalheResponse` | `200` | `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{id}` | Atualizar curso | `CursoUpdateRequest` | `CursoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{id}` | Remover curso | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |
| `POST` | `/cursos/{id}/despublicar` | Despublicar curso | Nenhuma | `CursoResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{id}/publicar` | Publicar curso | Nenhuma | `CursoResponse` | `200` | `400*`, `401`, `403`, `404` | documentada |

Cursos nascem em `EM_PLANEJAMENTO`. A publicação (`PUBLICADO`) exige a RN-02; a despublicação retorna ao planejamento. RN-07 ainda não refletida no DTO de duração. Administradores veem todos; coordenadores veem próprios, publicados e autorizados; alunos e professores veem publicados; usuários sem papéis recebem lista vazia.

### Cursos — Grade Curricular

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos/{idCurso}/grades` | Consultar grade curricular | Nenhuma | `List<GradeCursoResponse>` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{idCurso}/grades` | Adicionar disciplina à grade | `GradeCursoRequest` | `GradeCursoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{idCurso}/grades/{idGrade}` | Atualizar item da grade curricular | `GradeCursoUpdateRequest` | `GradeCursoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{idCurso}/grades/{idGrade}` | Remover disciplina da grade | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |

A RN-01 impede disciplinas repetidas no mesmo curso, inclusive na atualização. A grade depende das permissões do curso.

### Disciplinas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/disciplinas` | Listar disciplinas | Query `page`, `size`, `sort` | `PageResponseDisciplinaResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/disciplinas` | Cadastrar disciplina | `DisciplinaRequest` | `DisciplinaResponse` | `201` | `400`, `401`, `403` | documentada |
| `PATCH` | `/disciplinas/{id}` | Atualizar disciplina | `DisciplinaUpdateRequest` | `DisciplinaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/disciplinas/{id}` | Remover disciplina | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |

Administradores e coordenadores consultam disciplinas; alterações e remoções ficam restritas ao administrador ou proprietário.

### Turmas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas` | Listar turmas | Query `page`, `size`, `sort` | `PageResponseTurmaResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/turmas` | Cadastrar turma | `TurmaRequest` | `TurmaResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{id}` | Consultar turma | Nenhuma | `TurmaResponse` | `200` | `401`, `403`, `404` | documentada |
| `PATCH` | `/turmas/{id}` | Atualizar turma | `TurmaUpdateRequest` | `TurmaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{id}` | Remover turma | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |
| `PUT` | `/turmas/{id}/professor` | Vincular professor à turma | `TurmaProfessorRequest` | `TurmaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{id}/professor` | Desvincular professor da turma | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |

Uma turma está vinculada a uma disciplina e pode nascer sem professor. O professor é gerenciado por PUT/DELETE específicos. Administradores veem todas; coordenadores, suas próprias turmas.

### Cursos — Matrículas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos/{idCurso}/matriculas` | Listar matrículas do curso | Query `page`, `size`, `sort` | `PageResponseMatriculaResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{idCurso}/matriculas` | Matricular aluno no curso | `MatriculaRequest` | `MatriculaResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Consultar matrícula | Nenhuma | `MatriculaResponse` | `200` | `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Atualizar matrícula | `MatriculaUpdateRequest` | `MatriculaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Remover matrícula | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |

A matrícula vincula aluno e curso, sem enturmação automática. Operações administrativas na implementação discutida.

### Turmas — Enturmações

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas/{idTurma}/alunos` | Listar alunos da turma | Query `page`, `size`, `sort` | `PageResponseEnturmacaoResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno | `EnturmacaoRequest` | `EnturmacaoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Consultar aluno enturmado | Nenhuma | `EnturmacaoResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Excluir enturmação | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/afastar` | Afastar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/aprovar` | Aprovar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/cancelar` | Cancelar enturmação | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` | Iniciar disciplina | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/reprovar` | Reprovar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/retornar` | Registrar retorno do aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

RN-03, RN-04 e RN-05 limitam o ingresso, as transições e a exclusão. Cancelar preserva o registro; excluir não. A matrícula no curso permanece existente.

### Turmas — Planejamento Acadêmico

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas/{idTurma}/planejamento` | Consultar planejamento acadêmico | Nenhuma | `PlanejamentoResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/planejamento` | Cadastrar planejamento acadêmico | `PlanejamentoRequest` | `PlanejamentoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento acadêmico | `PlanejamentoUpdateRequest` | `PlanejamentoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

RN-06 atualizada: somente o professor responsável pode criar ou atualizar durante PLANEJAMENTO ou EM_ANDAMENTO. Administrador e professor responsável podem consultar. Não há DELETE.

### Usuários

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/usuarios` | Listar usuários | Query `page`, `size`, `sort` | `PageResponseUsuarioResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/usuarios` | Cadastrar usuário | `UsuarioRequest` | `UsuarioResponse` | `201` | `400`, `401`, `403`, `409` | documentada |
| `GET` | `/usuarios/me` | Consultar meu perfil | Nenhuma | `UsuarioResponse` | `200` | `401`, `404` | documentada |
| `GET` | `/usuarios/{id}` | Consultar usuário | Nenhuma | `UsuarioResponse` | `200` | `401`, `403`, `404` | documentada |
| `PATCH` | `/usuarios/{id}` | Atualizar usuário | `UsuarioUpdateRequest` | `UsuarioResponse` | `200` | `400`, `401`, `403`, `404`, `409` | documentada |
| `DELETE` | `/usuarios/{id}` | Remover usuário | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |

Cadastro, alteração e remoção administrativos. O usuário autenticado consulta seu próprio perfil em `/usuarios/me` independentemente dos papéis.

### Autenticação

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/auth/login` | Autenticar usuário | `LoginRequest` | `LoginResponse` | `200` | `400`, `401`, `429` | documentada |
| `POST` | `/auth/register` | Requisitar criação de conta | `RegisterRequest` | `MensagemResponse` | `202` | `400`, `429` | documentada |
| `POST` | `/auth/resend-verification` | Reenviar código de verificação | `ResendVerificationRequest` | `MensagemResponse` | `202` | `400`, `429` | documentada |
| `POST` | `/auth/verify-email` | Verificar e-mail | `VerifyEmailRequest` | `MensagemResponse` | `200` | `400`, `429` | documentada |

Criação/ativação de conta, confirmação de e-mail, reenvio e login. Não há endpoints de recuperação de senha no OpenAPI fornecido.

### Cursos — Permissões

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos/{idCurso}/permissoes` | Listar permissões do curso | Nenhuma | `List<CursoPermissaoResponse>` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{idCurso}/permissoes` | Conceder permissão | `CursoPermissaoRequest` | `CursoPermissaoResponse` | `201` | `400`, `401`, `403`, `404`, `409` | documentada |
| `DELETE` | `/cursos/{idCurso}/permissoes/{idPermissao}` | Revogar permissão | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |

Somente administradores concedem ou revogam permissões de coordenadores sobre cursos.

### Rotas que não são CRUD

Operações específicas de domínio e rotas CRUD que aplicam as regras de negócio do README.

| Verbo | Caminho | O que faz | Regra | Sucesso | Erros |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/cursos/{idCurso}/grades` | Adicionar disciplina única | RN-01 | 201 | 400, 401, 403, 404 |
| `PATCH` | `/cursos/{idCurso}/grades/{idGrade}` | Atualizar sem duplicar disciplina | RN-01 | 200 | 400, 401, 403, 404 |
| `POST` | `/cursos/{id}/publicar` | Publicar curso com carga horária consistente | RN-02 | 200 | 400*, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno no período permitido | RN-03 | 201 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` | Iniciar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/aprovar` | Aprovar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/reprovar` | Reprovar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/afastar` | Afastar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/retornar` | Retornar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/cancelar` | Cancelar | RN-04 | 200 | 400, 401, 403, 404 |
| `DELETE` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Excluir antes das aulas, se enturmado | RN-05 | 204 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/planejamento` | Elaborar planejamento | RN-06 | 201 | 400, 401, 403, 404 |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento | RN-06 | 200 | 400, 401, 403, 404 |
| `POST / PATCH` | `/cursos` / `/cursos/{id}` | Validar duração e carga horária (pendente) | RN-07 | 201 / 200 | 400 esperado |

\* O HTTP 400 da publicação é previsto pela RN-02, mas não consta na resposta documentada dessa rota no OpenAPI enviado.

## DTOs

O que entra não é igual ao que sai: o cliente não envia identificadores gerados, proprietário, status inicial ou hashes. Os DTOs abaixo foram extraídos dos 46 schemas fornecidos; campos e restrições correspondem ao contrato disponível.

### Cursos

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `CursoRequest` | Entrada | `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `cargaHoraria` (`Integer`) | `nome`: obrigatório; mín. 1 caracteres<br>`descricao`: opcional<br>`grau`: obrigatório; mín. 1 caracteres<br>`duracao`: obrigatório; > 0<br>`cargaHoraria`: obrigatório; > 0 |
| `CursoUpdateRequest` | Entrada | `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `cargaHoraria` (`Integer`) | `nome`: opcional; mín. 1 caracteres<br>`descricao`: opcional<br>`grau`: opcional; mín. 1 caracteres<br>`duracao`: opcional; > 0<br>`cargaHoraria`: opcional; > 0 |
| `CursoResponse` | Saída | `id` (`Long`), `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `cargaHoraria` (`Integer`), `status` (`String`), `dono` (`CursoDonoResponse`) | `status`: `EM_PLANEJAMENTO`, `PUBLICADO` |
| `CursoDetalheResponse` | Saída | `id` (`Long`), `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `cargaHoraria` (`Integer`), `status` (`String`), `dono` (`CursoDonoResponse`), `gradeDoCurso` (`List<GradeCursoResponse>`) | `status`: `EM_PLANEJAMENTO`, `PUBLICADO` |
| `CursoDonoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |

A unidade de duração prevista pela RN-07 não aparece nesses DTOs e não foi adicionada ao contrato vigente.

### Cursos — Grade Curricular

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `GradeCursoRequest` | Entrada | `disciplinaId` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`) | `disciplinaId`: obrigatório; > 0<br>`fase`: obrigatório; > 0<br>`cargaHoraria`: obrigatório; > 0 |
| `GradeCursoUpdateRequest` | Entrada | `disciplinaId` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`) | `disciplinaId`: opcional; > 0<br>`fase`: opcional; > 0<br>`cargaHoraria`: opcional; > 0 |
| `GradeCursoResponse` | Saída | `id` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`), `disciplina` (`DisciplinaResponse`) | — |

### Disciplinas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `DisciplinaRequest` | Entrada | `nome` (`String`) | `nome`: obrigatório; mín. 1 caracteres |
| `DisciplinaUpdateRequest` | Entrada | `nome` (`String`) | `nome`: opcional; mín. 1 caracteres |
| `DisciplinaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |

### Turmas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `TurmaProfessorRequest` | Entrada | `professorId` (`Long`) | `professorId`: obrigatório; > 0 |
| `TurmaDisciplinaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaDonoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaProfessorResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaResponse` | Saída | `id` (`Long`), `nome` (`String`), `disciplina` (`TurmaDisciplinaResponse`), `professor` (`TurmaProfessorResponse`), `dono` (`TurmaDonoResponse`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`), `status` (`String`) | `modalidade`: `EAD`, `REMOTO`<br>`tipoPeriodo`: `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`status`: `AGENDADA`, `PLANEJAMENTO`, `EM_ANDAMENTO`, `FINALIZACAO`, `ENCERRADA` |
| `TurmaRequest` | Entrada | `nome` (`String`), `disciplinaId` (`Long`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`) | `nome`: obrigatório; máx. 255 caracteres<br>`disciplinaId`: obrigatório; > 0<br>`modalidade`: obrigatório; `EAD`, `REMOTO`<br>`periodoLetivo`: obrigatório; máx. 255 caracteres<br>`tipoPeriodo`: obrigatório; `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: opcional; `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`dataInicio`: obrigatório<br>`dataInicioAulas`: obrigatório<br>`dataFimAulas`: obrigatório<br>`dataFim`: obrigatório<br>`cargaHoraria`: obrigatório; > 0<br>`vagas`: obrigatório; > 0 |
| `TurmaUpdateRequest` | Entrada | `nome` (`String`), `disciplinaId` (`Long`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`) | `nome`: opcional; mín. 1 caracteres; máx. 255 caracteres<br>`disciplinaId`: opcional; > 0<br>`modalidade`: opcional; `EAD`, `REMOTO`<br>`periodoLetivo`: opcional; mín. 1 caracteres; máx. 255 caracteres<br>`tipoPeriodo`: opcional; `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: opcional; `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`dataInicio`: opcional<br>`dataInicioAulas`: opcional<br>`dataFimAulas`: opcional<br>`dataFim`: opcional<br>`cargaHoraria`: opcional; > 0<br>`vagas`: opcional; > 0 |

### Cursos — Matrículas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `MatriculaAlunoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `MatriculaCursoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `MatriculaResponse` | Saída | `id` (`Long`), `numero` (`String`), `aluno` (`MatriculaAlunoResponse`), `curso` (`MatriculaCursoResponse`), `dataMatricula` (`LocalDate`) | — |
| `MatriculaRequest` | Entrada | `numero` (`String`), `alunoId` (`Long`), `dataMatricula` (`LocalDate`) | `numero`: obrigatório; máx. 255 caracteres<br>`alunoId`: obrigatório; > 0<br>`dataMatricula`: obrigatório |
| `MatriculaUpdateRequest` | Entrada | `numero` (`String`), `dataMatricula` (`LocalDate`) | `numero`: opcional; mín. 1 caracteres; máx. 255 caracteres<br>`dataMatricula`: opcional |

### Turmas — Enturmações

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `EnturmacaoRequest` | Entrada | `matriculaId` (`Long`), `dataEnturmacao` (`LocalDate`) | `matriculaId`: obrigatório; > 0<br>`dataEnturmacao`: obrigatório |
| `EnturmacaoResponse` | Saída | `id` (`Long`), `matricula` (`MatriculaResponse`), `turma` (`EnturmacaoTurmaResponse`), `dataEnturmacao` (`LocalDate`), `status` (`String`) | `status`: `ENTURMADO`, `CURSANDO`, `APROVADO`, `REPROVADO`, `AFASTADO`, `CANCELADO` |
| `EnturmacaoTurmaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |

### Turmas — Planejamento Acadêmico

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `PlanejamentoRequest` | Entrada | `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | `objetivos`: opcional<br>`metodologia`: opcional<br>`conteudoProgramatico`: opcional<br>`criteriosAvaliacao`: opcional |
| `PlanejamentoResponse` | Saída | `id` (`Long`), `turmaId` (`Long`), `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | — |
| `PlanejamentoUpdateRequest` | Entrada | `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | `objetivos`: opcional<br>`metodologia`: opcional<br>`conteudoProgramatico`: opcional<br>`criteriosAvaliacao`: opcional |

### Usuários

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `UsuarioRequest` | Entrada | `nome` (`String`), `email` (`String`), `papeis` (`Set<String>`) | `nome`: obrigatório; mín. 1 caracteres<br>`email`: obrigatório; email; mín. 1 caracteres<br>`papeis`: obrigatório; mín. 1 item(ns); `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |
| `UsuarioResponse` | Saída | `id` (`Long`), `nome` (`String`), `email` (`String`), `papeis` (`Set<String>`), `acessoAtivo` (`Boolean`) | `papeis`: `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |
| `UsuarioUpdateRequest` | Entrada | `nome` (`String`), `email` (`String`), `papeis` (`Set<String>`) | `nome`: opcional; mín. 1 caracteres<br>`email`: opcional; email; mín. 1 caracteres<br>`papeis`: opcional; mín. 1 item(ns); `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |

### Autenticação

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `RegisterRequest` | Entrada | `nome` (`String`), `email` (`String`), `senha` (`String`) | `nome`: obrigatório; máx. 255 caracteres<br>`email`: obrigatório; email; máx. 255 caracteres<br>`senha`: obrigatório; password; mín. 12 caracteres; máx. 72 caracteres |
| `VerifyEmailRequest` | Entrada | `email` (`String`), `codigo` (`String`), `senha` (`String`) | `email`: obrigatório; email; mín. 1 caracteres<br>`codigo`: obrigatório; mín. 1 caracteres; padrão `^[0-9]{6}$`<br>`senha`: obrigatório; password; mín. 8 caracteres; máx. 128 caracteres |
| `ResendVerificationRequest` | Entrada | `email` (`String`) | `email`: obrigatório; email; mín. 1 caracteres |
| `LoginRequest` | Entrada | `email` (`String`), `senha` (`String`) | `email`: obrigatório; email; mín. 1 caracteres<br>`senha`: obrigatório; password; mín. 1 caracteres |
| `LoginResponse` | Saída | `accessToken` (`String`), `tokenType` (`String`), `expiresIn` (`Long`) | — |
| `MensagemResponse` | Saída | `mensagem` (`String`) | — |

A descrição de `RegisterRequest` exige pelo menos 12 caracteres e no máximo 72 bytes UTF-8, além de rejeitar senhas comuns ou associadas ao usuário. O código de verificação possui seis dígitos.

### Cursos — Permissões

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `CursoPermissaoRequest` | Entrada | `usuarioId` (`Long`), `permissao` (`String`) | `usuarioId`: obrigatório; > 0<br>`permissao`: obrigatório; `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR`, `REMOVER` |
| `CursoPermissaoResponse` | Saída | `id` (`Long`), `cursoId` (`Long`), `usuarioId` (`Long`), `nomeUsuario` (`String`), `permissao` (`String`), `concedidoEm` (`Instant`), `concedidoPorId` (`Long`) | `permissao`: `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR`, `REMOVER` |

### DTOs de apoio

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `PageResponseUsuarioResponse` | Saída | `content` (`List<UsuarioResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseTurmaResponse` | Saída | `content` (`List<TurmaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseEnturmacaoResponse` | Saída | `content` (`List<EnturmacaoResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseDisciplinaResponse` | Saída | `content` (`List<DisciplinaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseCursoResponse` | Saída | `content` (`List<CursoResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseMatriculaResponse` | Saída | `content` (`List<MatriculaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |

Os seis schemas paginados representam `PageResponse<T>` com `content`, `page`, `size`, `totalElements` e `totalPages`. O `ErroDTO` e `CampoErroDTO` não aparecem nos schemas fornecidos; seu formato é descrito em [Erros](#erros).

## Exemplos

Exemplos ilustrativos, não resultados de testes. IDs referenciam registros previamente existentes. Rotas protegidas exigem JWT válido e permissões adequadas.

### `POST /cursos`

**Requisição:**

```http
POST /cursos
Content-Type: application/json
Authorization: Bearer <token>

{
  "nome": "Desenvolvimento Backend",
  "descricao": "Curso técnico de desenvolvimento",
  "grau": "Técnico",
  "duracao": 12,
  "cargaHoraria": 800
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "nome": "Desenvolvimento Backend",
  "descricao": "Curso técnico de desenvolvimento",
  "grau": "Técnico",
  "duracao": 12,
  "cargaHoraria": 800,
  "status": "EM_PLANEJAMENTO",
  "dono": {
    "id": 2,
    "nome": "Coordenador"
  }
}
```

### `POST /disciplinas`

**Requisição:**

```http
POST /disciplinas
Content-Type: application/json
Authorization: Bearer <token>

{
  "nome": "Programação"
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "nome": "Programação"
}
```

### `POST /cursos/1/grades`

**Requisição:**

```http
POST /cursos/1/grades
Content-Type: application/json
Authorization: Bearer <token>

{
  "disciplinaId": 1,
  "fase": 1,
  "cargaHoraria": 800
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "fase": 1,
  "cargaHoraria": 800,
  "disciplina": {
    "id": 1,
    "nome": "Programação"
  }
}
```

### `POST /turmas`

**Requisição:**

```http
POST /turmas
Content-Type: application/json
Authorization: Bearer <token>

{
  "nome": "Programação A",
  "disciplinaId": 1,
  "modalidade": "REMOTO",
  "periodoLetivo": "2027/1",
  "tipoPeriodo": "SEMESTRE",
  "turno": "NOTURNO",
  "dataInicio": "2027-02-01",
  "dataInicioAulas": "2027-02-15",
  "dataFimAulas": "2027-06-30",
  "dataFim": "2027-07-10",
  "cargaHoraria": 100,
  "vagas": 30
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "nome": "Programação A",
  "modalidade": "REMOTO",
  "periodoLetivo": "2027/1",
  "tipoPeriodo": "SEMESTRE",
  "turno": "NOTURNO",
  "dataInicio": "2027-02-01",
  "dataInicioAulas": "2027-02-15",
  "dataFimAulas": "2027-06-30",
  "dataFim": "2027-07-10",
  "cargaHoraria": 100,
  "vagas": 30,
  "id": 1,
  "disciplina": {
    "id": 1,
    "nome": "Programação"
  },
  "professor": null,
  "dono": {
    "id": 2,
    "nome": "Coordenador"
  },
  "status": "AGENDADA"
}
```

### `POST /cursos/1/matriculas`

**Requisição:**

```http
POST /cursos/1/matriculas
Content-Type: application/json
Authorization: Bearer <token>

{
  "numero": "2027001",
  "alunoId": 3,
  "dataMatricula": "2027-01-20"
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "numero": "2027001",
  "aluno": {
    "id": 3,
    "nome": "Aluno Exemplo"
  },
  "curso": {
    "id": 1,
    "nome": "Desenvolvimento Backend"
  },
  "dataMatricula": "2027-01-20"
}
```

### `POST /turmas/1/alunos`

**Requisição:**

```http
POST /turmas/1/alunos
Content-Type: application/json
Authorization: Bearer <token>

{
  "matriculaId": 1,
  "dataEnturmacao": "2027-01-25"
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "matricula": {
    "id": 1,
    "numero": "2027001",
    "aluno": {
      "id": 3,
      "nome": "Aluno Exemplo"
    },
    "curso": {
      "id": 1,
      "nome": "Desenvolvimento Backend"
    },
    "dataMatricula": "2027-01-20"
  },
  "turma": {
    "id": 1,
    "nome": "Programação A"
  },
  "dataEnturmacao": "2027-01-25",
  "status": "ENTURMADO"
}
```

### `POST /turmas/1/planejamento`

**Requisição:**

```http
POST /turmas/1/planejamento
Content-Type: application/json
Authorization: Bearer <token>

{
  "objetivos": "Compreender programação",
  "metodologia": "Aulas práticas",
  "conteudoProgramatico": "Classes e objetos",
  "criteriosAvaliacao": "Exercícios e projeto"
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "turmaId": 1,
  "objetivos": "Compreender programação",
  "metodologia": "Aulas práticas",
  "conteudoProgramatico": "Classes e objetos",
  "criteriosAvaliacao": "Exercícios e projeto"
}
```

### `POST /usuarios`

**Requisição:**

```http
POST /usuarios
Content-Type: application/json
Authorization: Bearer <token>

{
  "nome": "Aluno Exemplo",
  "email": "aluno@example.com",
  "papeis": [
    "ALUNO"
  ]
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 3,
  "nome": "Aluno Exemplo",
  "email": "aluno@example.com",
  "papeis": [
    "ALUNO"
  ],
  "acessoAtivo": false
}
```

### `POST /cursos/1/permissoes`

**Requisição:**

```http
POST /cursos/1/permissoes
Content-Type: application/json
Authorization: Bearer <token>

{
  "usuarioId": 4,
  "permissao": "EDITAR_GRADE"
}
```

**Resposta ilustrativa — 201 Created:**

```json
{
  "id": 1,
  "cursoId": 1,
  "usuarioId": 4,
  "nomeUsuario": "Coordenador Colaborador",
  "permissao": "EDITAR_GRADE",
  "concedidoEm": "2026-11-30T18:00:00Z",
  "concedidoPorId": 5
}
```

### `POST /auth/register`

**Requisição:**

```http
POST /auth/register
Content-Type: application/json

{
  "nome": "Aluno Exemplo",
  "email": "aluno@example.com",
  "senha": "ExemploSeguro!2027"
}
```

**Resposta ilustrativa — 202 Accepted:**

```json
{
  "mensagem": "Solicitação recebida com sucesso."
}
```

### `POST /auth/login`

**Requisição:**

```http
POST /auth/login
Content-Type: application/json

{
  "email": "aluno@example.com",
  "senha": "ExemploSeguro!2027"
}
```

**Resposta ilustrativa — 200 OK:**

```json
{
  "accessToken": "<JWT>",
  "tokenType": "Bearer",
  "expiresIn": 1800
}
```

## Erros

As exceções de validação, recurso inexistente e regra de negócio são tratadas pelo mecanismo de erros da API. Exemplo ilustrativo de `ErroDTO` para violação da RN-01:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "A disciplina já integra a grade curricular deste curso.",
  "caminho": "/cursos/1/grades",
  "timestamp": "2026-11-30T18:30:00",
  "campos": []
}
```

Para validações de campos, `campos` pode conter objetos como `{"campo": "nome", "mensagem": "Nome é obrigatório"}`.

| Status | Quando acontece neste projeto |
| --- | --- |
| 400 | JSON inválido, validação do DTO ou regra de negócio violada |
| 401 | Credenciais inválidas ou autenticação ausente/inválida |
| 403 | Papel ou permissão insuficiente |
| 404 | Recurso inexistente ou indisponível ao usuário |
| 409 | Conflito cadastral, permissão duplicada ou vínculo impeditivo, conforme a rota |
| 429 | Limite de tentativas ou solicitações, conforme a operação de autenticação |

O OpenAPI enviado apresenta algumas respostas de erro associadas a schemas de sucesso; isso não comprova o formato real dos erros de segurança nem dos conflitos. Conferir o `ApiExceptionHandler`, os handlers de segurança e as anotações Swagger antes de considerar o contrato de erros integralmente validado.

