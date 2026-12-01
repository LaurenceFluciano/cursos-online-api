# Contrato da API

> O contrato descreve as rotas, estruturas JSON, mecanismos de autenticação,
> validações e códigos de resposta HTTP da API EduBeans, conforme a implementação
> consolidada de 01/12/2026.

## Convenções

| Item | Valor |
| --- | --- |
| Endereço base | `http://localhost:8080` |
| Formato | JSON na requisição e na resposta, exceto operações sem conteúdo |
| Datas | `yyyy-MM-dd`; horários locais `HH:mm:ss`; instantes em ISO 8601 |
| Erros | Formato `ErroDTO` para validações e regras de negócio; ver Erros |
| Paginação | Usuários, cursos, disciplinas, turmas, matrículas e enturmações: `PageResponse<T>`, `page=0`, `size=10`; `sort=propriedade,asc` ou `desc`, opcional. Grade curricular, horários, permissões e início em lote retornam listas simples. |
| Autenticação | `Authorization: Bearer <token>` nas rotas protegidas. Registro, verificação de e-mail, reenvio, recuperação de senha, redefinição de senha, login e confirmação do segundo fator são públicos. |
| Segundo fator | As rotas `/auth/2fa/*` exigem JWT com escopo `acesso`. O login com TOTP ativo utiliza um JWT temporário com escopo `segundo-fator`. |
| Versionamento JWT | Os tokens de acesso e de desafio possuem a claim `versao_token`, correspondente à versão da credencial do usuário. A alteração da senha invalida os tokens emitidos anteriormente. |
| Atualização | PATCH parcial; campos nulos normalmente ignorados pelos mappers. |
| Documentação viva | `http://localhost:8080/swagger-ui.html` e `/v3/api-docs` |

## Rotas

O contrato contém **68 operações**, distribuídas em 12 grupos funcionais,
abrangendo identidade, autenticação, segurança, autorização e gerenciamento
acadêmico.

A coluna **Funciona** identifica as operações implementadas na API.

### Cursos

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos` | Listar cursos | Query `page`, `size`, `sort` | `PageResponseCursoResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/cursos` | Cadastrar curso | `CursoRequest` | `CursoResponse` | `201` | `400`, `401`, `403` | documentada |
| `POST` | `/cursos/{id}/publicar` | Publicar curso | Nenhuma | `CursoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{id}/despublicar` | Despublicar curso | Nenhuma | `CursoResponse` | `200` | `401`, `403`, `404` | documentada |
| `GET` | `/cursos/{id}` | Consultar detalhes do curso | Nenhuma | `CursoDetalheResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{id}` | Remover curso | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{id}` | Atualizar curso | `CursoUpdateRequest` | `CursoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

Cursos nascem em `EM_PLANEJAMENTO`. A publicação exige RN-02; a duração exige `unidadeDuracao` (`DIA`, `SEMANA`, `MES`, `ANO`) e validação RN-07. Administradores veem todos; coordenadores veem próprios, publicados e autorizados; alunos e professores veem publicados; usuários sem papéis recebem lista vazia.

### Cursos — Grade Curricular

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos/{idCurso}/grades` | Consultar grade curricular | Nenhuma | `List<GradeCursoResponse>` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{idCurso}/grades` | Adicionar disciplina à grade | `GradeCursoRequest` | `GradeCursoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/cursos/{idCurso}/grades/{idGrade}` | Consultar item da grade | Nenhuma | `GradeCursoResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{idCurso}/grades/{idGrade}` | Remover disciplina da grade | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{idCurso}/grades/{idGrade}` | Atualizar item da grade curricular | `GradeCursoUpdateRequest` | `GradeCursoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

RN-01 impede repetição de disciplina no curso. A grade depende das permissões do curso; exclusão de item vinculado a turma é impedida.

### Disciplinas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/disciplinas` | Listar disciplinas | Query `page`, `size`, `sort` | `PageResponseDisciplinaResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/disciplinas` | Cadastrar disciplina | `DisciplinaRequest` | `DisciplinaResponse` | `201` | `400`, `401`, `403` | documentada |
| `DELETE` | `/disciplinas/{id}` | Remover disciplina | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |
| `PATCH` | `/disciplinas/{id}` | Atualizar disciplina | `DisciplinaUpdateRequest` | `DisciplinaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

Administradores e coordenadores consultam disciplinas; alterações e remoções ficam restritas ao administrador ou proprietário.

### Turmas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `PUT` | `/turmas/{id}/professor` | Vincular professor à turma | `TurmaProfessorRequest` | `TurmaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{id}/professor` | Desvincular professor da turma | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |
| `GET` | `/turmas` | Listar turmas | Query `page`, `size`, `sort` | `PageResponseTurmaResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/turmas` | Cadastrar turma | `TurmaRequest` | `TurmaResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{id}` | Consultar turma | Nenhuma | `TurmaResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{id}` | Remover turma | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/turmas/{id}` | Atualizar turma | `TurmaUpdateRequest` | `TurmaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

Uma turma pode nascer sem professor. Administradores veem todas; coordenadores, as próprias; professores, as vinculadas em planejamento ou andamento; alunos, aquelas com enturmação ativa.

### Cursos — Matrículas

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/cursos/{idCurso}/matriculas` | Listar matrículas do curso | Query `page`, `size`, `sort` | `PageResponseMatriculaResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/cursos/{idCurso}/matriculas` | Matricular aluno no curso | `MatriculaRequest` | `MatriculaResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Consultar matrícula | Nenhuma | `MatriculaResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Remover matrícula | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/cursos/{idCurso}/matriculas/{idMatricula}` | Atualizar matrícula | `MatriculaUpdateRequest` | `MatriculaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

A matrícula vincula aluno e curso sem enturmação automática.

### Turmas — Enturmações

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas/{idTurma}/alunos` | Listar alunos da turma | Query `page`, `size`, `sort` | `PageResponseEnturmacaoResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno | `EnturmacaoRequest` | `EnturmacaoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/retornar` | Registrar retorno do aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/reprovar` | Reprovar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` | Iniciar disciplina | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/cancelar` | Cancelar enturmação | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/aprovar` | Aprovar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/afastar` | Afastar aluno | Nenhuma | `EnturmacaoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/alunos/iniciar` | Iniciar várias disciplinas | `IniciarEnturmacoesRequest` | `List<EnturmacaoResponse>` | `200` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Consultar aluno enturmado | Nenhuma | `EnturmacaoResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Excluir enturmação | Nenhuma | Vazio | `204` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{idTurma}/alunos/colegas` | Consultar colegas da turma | Query `page`, `size`, `sort` | `PageResponseTurmaColegaResponse` | `200` | `401`, `403`, `404` | documentada |

RN-03, RN-04, RN-05 e RN-08 regulam ingresso, transições, exclusão e vagas. A disciplina deve pertencer à grade do curso da matrícula. Cancelar preserva o registro. O início em lote aceita IDs ou lista vazia para todos os elegíveis. A consulta de colegas retorna dados restritos.

### Turmas — Planejamento Acadêmico

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas/{idTurma}/planejamento` | Consultar planejamento acadêmico | Nenhuma | `PlanejamentoResponse` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/planejamento` | Cadastrar planejamento acadêmico | `PlanejamentoRequest` | `PlanejamentoResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento acadêmico | `PlanejamentoUpdateRequest` | `PlanejamentoResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

RN-06: professor responsável cria ou atualiza durante PLANEJAMENTO ou EM_ANDAMENTO; administrador e professor responsável consultam. Não há DELETE.

### Turmas — Grade de Horários

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/turmas/{idTurma}/horarios` | Consultar grade de horários | Nenhuma | `List<GradeHorarioTurmaResponse>` | `200` | `401`, `403`, `404` | documentada |
| `POST` | `/turmas/{idTurma}/horarios` | Adicionar horário à grade | `GradeHorarioTurmaRequest` | `GradeHorarioTurmaResponse` | `201` | `400`, `401`, `403`, `404` | documentada |
| `GET` | `/turmas/{idTurma}/horarios/{idHorario}` | Consultar horário | Nenhuma | `GradeHorarioTurmaResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/turmas/{idTurma}/horarios/{idHorario}` | Remover horário da grade | Nenhuma | Vazio | `204` | `401`, `403`, `404` | documentada |
| `PATCH` | `/turmas/{idTurma}/horarios/{idHorario}` | Atualizar horário da grade | `GradeHorarioTurmaUpdateRequest` | `GradeHorarioTurmaResponse` | `200` | `400`, `401`, `403`, `404` | documentada |

Horários recorrentes, com dia da semana e horas locais. RN-09 a RN-12: múltiplos de cinco minutos, fim posterior ao início, sem sobreposição na turma ou conflito docente. Conflitos entre alunos não impedem cadastro. Na implementação atual, rotas restritas a ADMIN. A RN-12 foi implementada nas mutações de horários; revalidação ao alterar professor ou datas permanece pendente.

### Usuários

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/usuarios` | Listar usuários | Query `page`, `size`, `sort` | `PageResponseUsuarioResponse` | `200` | `401`, `403` | documentada |
| `POST` | `/usuarios` | Cadastrar usuário | `UsuarioRequest` | `UsuarioResponse` | `201` | `400`, `401`, `403`, `409` | documentada |
| `GET` | `/usuarios/{id}` | Consultar usuário | Nenhuma | `UsuarioResponse` | `200` | `401`, `403`, `404` | documentada |
| `DELETE` | `/usuarios/{id}` | Remover usuário | Nenhuma | Vazio | `204` | `401`, `403`, `404`, `409` | documentada |
| `PATCH` | `/usuarios/{id}` | Atualizar usuário | `UsuarioUpdateRequest` | `UsuarioResponse` | `200` | `400`, `401`, `403`, `404`, `409` | documentada |
| `GET` | `/usuarios/me` | Consultar meu perfil | Nenhuma | `UsuarioResponse` | `200` | `401`, `404` | documentada |

Cadastro e gestão administrativos; `/usuarios/me` permite consulta do próprio perfil independentemente dos papéis.

### Autenticação

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/auth/register` | Requisitar criação de conta | `RegisterRequest` | `MensagemResponse` | `202` | `400` | Sim |
| `POST` | `/auth/verify-email` | Verificar e-mail e ativar acesso | `VerifyEmailRequest` | `MensagemResponse` | `200` | `400`, `429` | Sim |
| `POST` | `/auth/resend-verification` | Reenviar código de verificação | `ResendVerificationRequest` | `MensagemResponse` | `202` | `400` | Sim |
| `POST` | `/auth/forgot-password` | Solicitar ou reenviar código de recuperação de senha | `ForgotPasswordRequest` | `MensagemResponse` | `202` | `400` | Sim |
| `POST` | `/auth/change-password` | Redefinir senha mediante código de recuperação | `ChangePasswordRequest` | Vazio | `204` | `400` | Sim |
| `POST` | `/auth/login` | Autenticar usuário | `LoginRequest` | `LoginResponse` | `200`, `202` | `400`, `401`, `429` | Sim |
| `POST` | `/auth/login/2fa` | Confirmar segundo fator de autenticação | `LoginSegundoFatorRequest` | `LoginResponse` | `200` | `400`, `401`, `429` | Sim |

Todas as operações deste grupo são públicas e não exigem JWT de acesso.

O registro, o reenvio de códigos e a recuperação de senha utilizam respostas
genéricas para evitar a enumeração direta de contas.

As operações de verificação são gerenciadas pela entidade `OperacaoPendente`,
que distingue os tipos `CRIACAO_CONTA` e `RECUPERACAO_SENHA`.

#### Criação de conta

- A criação de uma credencial exige verificação do endereço de e-mail.
- Os códigos de verificação possuem seis dígitos e uma determinada validade.
- Os códigos e as senhas são armazenados utilizando BCrypt.
- As solicitações de envio e as tentativas de verificação possuem limites.
- Contas com acesso ativo podem receber avisos de segurança.

#### Recuperação de senha

- A solicitação utiliza o endereço de e-mail do usuário.
- O código de recuperação possui seis dígitos e uma determinada validade.
- A resposta da solicitação é genérica, independentemente da existência da conta.
- O envio de códigos possui controle progressivo de frequência.
- Após várias tentativas incorretas, a operação de recuperação é invalidada.
- O código de recuperação não pode ser utilizado para ativação de conta.
- A nova senha deve respeitar a política de segurança da aplicação.
- A redefinição conclui a operação e invalida seu código.
- As tentativas de autenticação e o bloqueio temporário são reinicializados.
- A versão da credencial JWT é incrementada.
- Os tokens de acesso e desafios emitidos com versões anteriores são invalidados.
- O usuário recebe um aviso de segurança após a alteração da senha.
- A configuração do segundo fator permanece preservada.

#### Autenticação

O login retorna `200 OK` quando a autenticação é concluída diretamente ou
`202 Accepted` quando o usuário possui autenticação em dois fatores ativa.

O desafio JWT possui validade de cinco minutos, escopo `segundo-fator` e
a versão da credencial vigente no momento da autenticação.

Somente após a confirmação do código TOTP é emitido um JWT de acesso
com escopo `acesso` e os respectivos papéis institucionais.

#### Política de senhas

As operações de criação de conta e redefinição de senha aplicam as seguintes
restrições:

- Mínimo de 12 caracteres.
- Máximo de 72 bytes em UTF-8, respeitando o limite do BCrypt.
- Proibição de senhas comuns.
- Proibição de senhas que contenham o endereço de e-mail.
- Proibição de senhas que contenham a parte anterior ao `@` do e-mail,
  quando esta possuir pelo menos quatro caracteres.
- Proibição de senhas compostas exclusivamente por um único caractere repetido.

As senhas são armazenadas exclusivamente na forma de hashes BCrypt.

### Autenticação — Segundo Fator

| Verbo | Caminho | O que faz | Entrada | Saída | Sucesso | Erros | Funciona |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `POST` | `/auth/2fa/desativar` | Desativar segundo fator | `TotpDesativarRequest` | Vazio | `204` | `400`, `401`, `403`, `429` | documentada |
| `POST` | `/auth/2fa/configurar` | Configurar segundo fator | `TotpConfigurarRequest` | `TotpConfiguracaoResponse` | `200` | `400`, `401`, `403`, `429` | documentada |
| `POST` | `/auth/2fa/ativar` | Ativar segundo fator | `TotpAtivarRequest` | `TotpStatusResponse` | `200` | `400`, `401`, `403`, `429` | documentada |
| `GET` | `/auth/2fa/status` | Consultar status do segundo fator | Nenhuma | `TotpStatusResponse` | `200` | `401`, `403`, `429` | documentada |

Todas estas rotas exigem JWT de acesso. Configuração gera segredo e QR Code, sem ativar; confirmação exige código TOTP. Desativação exige senha e código. A configuração pendente expira em dez minutos. Não compartilhe segredo, URI ou QR Code.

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
| `POST` | `/cursos/{id}/publicar` | Publicar curso com carga horária consistente | RN-02 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos` | Enturmar aluno no período permitido e com vaga | RN-03, RN-08 | 201 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` | Iniciar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/aprovar` | Aprovar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/reprovar` | Reprovar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/afastar` | Afastar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/retornar` | Retornar | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/alunos/{idEnturmacao}/cancelar` | Cancelar | RN-04 | 200 | 400, 401, 403, 404 |
| `DELETE` | `/turmas/{idTurma}/alunos/{idEnturmacao}` | Excluir antes das aulas, se enturmado | RN-05 | 204 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/planejamento` | Elaborar planejamento | RN-06 | 201 | 400, 401, 403, 404 |
| `PATCH` | `/turmas/{idTurma}/planejamento` | Atualizar planejamento | RN-06 | 200 | 400, 401, 403, 404 |
| `POST / PATCH` | `/cursos` / `/cursos/{id}` | Validar duração e carga horária | RN-07 | 201 / 200 | 400 |
| `POST` | `/turmas/{idTurma}/alunos/iniciar` | Iniciar em lote | RN-04 | 200 | 400, 401, 403, 404 |
| `POST` | `/turmas/{idTurma}/horarios` | Adicionar horário | RN-09 a RN-12 | 201 | 400, 401, 403, 404 |
| `PATCH` | `/turmas/{idTurma}/horarios/{idHorario}` | Atualizar horário | RN-09 a RN-12 | 200 | 400, 401, 403, 404 |
| `POST` | `/auth/login/2fa` | Confirmar segundo fator | Guardião | 200 | 400, 401, 429 |
| `POST` | `/auth/forgot-password` | Solicitar recuperação de senha com controle de envios | Guardião | 202 | 400 |
| `POST` | `/auth/change-password` | Redefinir senha, consumir código e revogar tokens anteriores | Guardião | 204 | 400 |

## DTOs

O cliente não envia identificadores gerados, proprietário, status inicial,
hashes ou versões internas de credenciais.

São **60 schemas de dados** descritos neste contrato, incluindo os DTOs
acadêmicos, autenticação, recuperação de senha, segundo fator e as
especializações de paginação.

As restrições dos DTOs complementam as regras de negócio e as políticas
de segurança aplicadas pelos serviços.

### Cursos

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `CursoRequest` | Entrada | `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `unidadeDuracao` (`String`), `cargaHoraria` (`Integer`) | `nome`: obrigatório, mín. caracteres 1<br>`descricao`: opcional<br>`grau`: obrigatório, mín. caracteres 1<br>`duracao`: obrigatório, > 0<br>`unidadeDuracao`: obrigatório, `DIA`, `SEMANA`, `MES`, `ANO`<br>`cargaHoraria`: obrigatório, > 0 |
| `CursoDonoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `CursoResponse` | Saída | `id` (`Long`), `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `unidadeDuracao` (`String`), `cargaHoraria` (`Integer`), `status` (`String`), `dono` (`CursoDonoResponse`) | `unidadeDuracao`: `DIA`, `SEMANA`, `MES`, `ANO`<br>`status`: `EM_PLANEJAMENTO`, `PUBLICADO` |
| `CursoUpdateRequest` | Entrada | `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `unidadeDuracao` (`String`), `cargaHoraria` (`Integer`) | `nome`: opcional, mín. caracteres 1<br>`descricao`: opcional<br>`grau`: opcional, mín. caracteres 1<br>`duracao`: opcional, > 0<br>`unidadeDuracao`: opcional, `DIA`, `SEMANA`, `MES`, `ANO`<br>`cargaHoraria`: opcional, > 0 |
| `CursoDetalheResponse` | Saída | `id` (`Long`), `nome` (`String`), `descricao` (`String`), `grau` (`String`), `duracao` (`Integer`), `unidadeDuracao` (`String`), `cargaHoraria` (`Integer`), `status` (`String`), `dono` (`CursoDonoResponse`), `gradeDoCurso` (`List<GradeCursoResponse>`) | `unidadeDuracao`: `DIA`, `SEMANA`, `MES`, `ANO`<br>`status`: `EM_PLANEJAMENTO`, `PUBLICADO` |

### Cursos — Grade Curricular

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `GradeCursoRequest` | Entrada | `disciplinaId` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`) | `disciplinaId`: obrigatório, > 0<br>`fase`: obrigatório, > 0<br>`cargaHoraria`: obrigatório, > 0 |
| `GradeCursoResponse` | Saída | `id` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`), `disciplina` (`DisciplinaResponse`) | — |
| `GradeCursoUpdateRequest` | Entrada | `disciplinaId` (`Long`), `fase` (`Integer`), `cargaHoraria` (`Integer`) | `disciplinaId`: opcional, > 0<br>`fase`: opcional, > 0<br>`cargaHoraria`: opcional, > 0 |

### Disciplinas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `DisciplinaRequest` | Entrada | `nome` (`String`) | `nome`: obrigatório, mín. caracteres 1 |
| `DisciplinaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `DisciplinaUpdateRequest` | Entrada | `nome` (`String`) | `nome`: opcional, mín. caracteres 1 |

### Turmas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `TurmaProfessorRequest` | Entrada | `professorId` (`Long`) | `professorId`: obrigatório, > 0 |
| `TurmaDisciplinaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaDonoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaProfessorResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `TurmaResponse` | Saída | `id` (`Long`), `nome` (`String`), `disciplina` (`TurmaDisciplinaResponse`), `professor` (`TurmaProfessorResponse`), `dono` (`TurmaDonoResponse`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`), `status` (`String`) | `modalidade`: `EAD`, `REMOTO`<br>`tipoPeriodo`: `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`status`: `AGENDADA`, `PLANEJAMENTO`, `EM_ANDAMENTO`, `FINALIZACAO`, `ENCERRADA` |
| `TurmaRequest` | Entrada | `nome` (`String`), `disciplinaId` (`Long`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`) | `nome`: obrigatório, mín. caracteres 0, máx. caracteres 255<br>`disciplinaId`: obrigatório, > 0<br>`modalidade`: obrigatório, `EAD`, `REMOTO`<br>`periodoLetivo`: obrigatório, mín. caracteres 0, máx. caracteres 255<br>`tipoPeriodo`: obrigatório, `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: opcional, `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`dataInicio`: obrigatório<br>`dataInicioAulas`: obrigatório<br>`dataFimAulas`: obrigatório<br>`dataFim`: obrigatório<br>`cargaHoraria`: obrigatório, > 0<br>`vagas`: obrigatório, > 0 |
| `TurmaUpdateRequest` | Entrada | `nome` (`String`), `disciplinaId` (`Long`), `modalidade` (`String`), `periodoLetivo` (`String`), `tipoPeriodo` (`String`), `turno` (`String`), `dataInicio` (`LocalDate`), `dataInicioAulas` (`LocalDate`), `dataFimAulas` (`LocalDate`), `dataFim` (`LocalDate`), `cargaHoraria` (`Integer`), `vagas` (`Integer`) | `nome`: opcional, mín. caracteres 1, máx. caracteres 255<br>`disciplinaId`: opcional, > 0<br>`modalidade`: opcional, `EAD`, `REMOTO`<br>`periodoLetivo`: opcional, mín. caracteres 1, máx. caracteres 255<br>`tipoPeriodo`: opcional, `BIMESTRE`, `TRIMESTRE`, `QUADRIMESTRE`, `SEMESTRE`, `ANUAL`<br>`turno`: opcional, `MATUTINO`, `VESPERTINO`, `NOTURNO`, `INTEGRAL`<br>`dataInicio`: opcional<br>`dataInicioAulas`: opcional<br>`dataFimAulas`: opcional<br>`dataFim`: opcional<br>`cargaHoraria`: opcional, > 0<br>`vagas`: opcional, > 0 |

### Cursos — Matrículas

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `MatriculaAlunoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `MatriculaCursoResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `MatriculaResponse` | Saída | `id` (`Long`), `numero` (`String`), `aluno` (`MatriculaAlunoResponse`), `curso` (`MatriculaCursoResponse`), `dataMatricula` (`LocalDate`) | — |
| `MatriculaRequest` | Entrada | `numero` (`String`), `alunoId` (`Long`), `dataMatricula` (`LocalDate`) | `numero`: obrigatório, mín. caracteres 0, máx. caracteres 255<br>`alunoId`: obrigatório, > 0<br>`dataMatricula`: obrigatório |
| `MatriculaUpdateRequest` | Entrada | `numero` (`String`), `dataMatricula` (`LocalDate`) | `numero`: opcional, mín. caracteres 1, máx. caracteres 255<br>`dataMatricula`: opcional |

### Turmas — Enturmações

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `EnturmacaoRequest` | Entrada | `matriculaId` (`Long`), `dataEnturmacao` (`LocalDate`) | `matriculaId`: obrigatório, > 0<br>`dataEnturmacao`: obrigatório |
| `EnturmacaoResponse` | Saída | `id` (`Long`), `matricula` (`MatriculaResponse`), `turma` (`EnturmacaoTurmaResponse`), `dataEnturmacao` (`LocalDate`), `status` (`String`) | `status`: `ENTURMADO`, `CURSANDO`, `APROVADO`, `REPROVADO`, `AFASTADO`, `CANCELADO` |
| `EnturmacaoTurmaResponse` | Saída | `id` (`Long`), `nome` (`String`) | — |
| `IniciarEnturmacoesRequest` | Entrada | `enturmacaoIds` (`List<Long>`) | `enturmacaoIds`: opcional |
| `TurmaColegaResponse` | Saída | `nome` (`String`) | — |

### Turmas — Planejamento Acadêmico

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `PlanejamentoRequest` | Entrada | `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | `objetivos`: opcional<br>`metodologia`: opcional<br>`conteudoProgramatico`: opcional<br>`criteriosAvaliacao`: opcional |
| `PlanejamentoResponse` | Saída | `id` (`Long`), `turmaId` (`Long`), `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | — |
| `PlanejamentoUpdateRequest` | Entrada | `objetivos` (`String`), `metodologia` (`String`), `conteudoProgramatico` (`String`), `criteriosAvaliacao` (`String`) | `objetivos`: opcional<br>`metodologia`: opcional<br>`conteudoProgramatico`: opcional<br>`criteriosAvaliacao`: opcional |

### Turmas — Grade de Horários

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `GradeHorarioTurmaRequest` | Entrada | `diaSemana` (`String`), `horaInicio` (`LocalTime`), `horaFim` (`LocalTime`) | `diaSemana`: obrigatório, `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`<br>`horaInicio`: obrigatório<br>`horaFim`: obrigatório |
| `GradeHorarioTurmaResponse` | Saída | `id` (`Long`), `turmaId` (`Long`), `diaSemana` (`String`), `horaInicio` (`LocalTime`), `horaFim` (`LocalTime`) | `diaSemana`: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY` |
| `GradeHorarioTurmaUpdateRequest` | Entrada | `diaSemana` (`String`), `horaInicio` (`LocalTime`), `horaFim` (`LocalTime`) | `diaSemana`: opcional, `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`<br>`horaInicio`: opcional<br>`horaFim`: opcional |

### Usuários

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `UsuarioRequest` | Entrada | `nome` (`String`), `email` (`String`), `papeis` (`List<String>`) | `nome`: obrigatório, mín. caracteres 1<br>`email`: obrigatório, mín. caracteres 1, email<br>`papeis`: obrigatório, mín. itens 1, itens únicos, `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |
| `UsuarioResponse` | Saída | `id` (`Long`), `nome` (`String`), `email` (`String`), `papeis` (`List<String>`), `acessoAtivo` (`Boolean`) | `papeis`: itens únicos, `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |
| `UsuarioUpdateRequest` | Entrada | `nome` (`String`), `email` (`String`), `papeis` (`List<String>`) | `nome`: opcional, mín. caracteres 1<br>`email`: opcional, mín. caracteres 1, email<br>`papeis`: opcional, mín. itens 1, itens únicos, `ALUNO`, `PROFESSOR`, `COORDENADOR`, `ADMIN` |

### Autenticação

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `VerifyEmailRequest` | Entrada | `email` (`String`), `codigo` (`String`), `senha` (`String`) | `email`: obrigatório, mín. caracteres 1, email<br>`codigo`: obrigatório, mín. caracteres 1, padrão `^[0-9]{6}$`<br>`senha`: obrigatório, mín. caracteres 8, máx. caracteres 128, password, somente entrada |
| `MensagemResponse` | Saída | `mensagem` (`String`) | — |
| `ResendVerificationRequest` | Entrada | `email` (`String`) | `email`: obrigatório, mín. caracteres 1, email |
| `RegisterRequest` | Entrada | `nome` (`String`), `email` (`String`), `senha` (`String`) | `nome`: obrigatório, mín. caracteres 0, máx. caracteres 255<br>`email`: obrigatório, mín. caracteres 0, máx. caracteres 255, email<br>`senha`: obrigatório, mín. caracteres 12, máx. caracteres 72, password, somente entrada |
| `LoginRequest` | Entrada | `email` (`String`), `senha` (`String`) | `email`: obrigatório, mín. caracteres 1, email<br>`senha`: obrigatório, mín. caracteres 1, password, somente entrada |
| `LoginResponse` | Saída | `accessToken` (`String`), `tokenType` (`String`), `expiresIn` (`Long`), `segundoFatorPendente` (`Boolean`), `desafio` (`String`) | — |
| `LoginSegundoFatorRequest` | Entrada | `desafio` (`String`), `codigo` (`String`) | `desafio`: obrigatório, mín. caracteres 1<br>`codigo`: obrigatório, mín. caracteres 1, padrão `[0-9]{6}` |
| `ForgotPasswordRequest` | Entrada | `email` (`String`) | E-mail obrigatório e válido |
| `ChangePasswordRequest` | Entrada | `email` (`String`), `codigo` (`String`), `novaSenha` (`String`) | E-mail obrigatório e válido; código de recuperação de seis dígitos; nova senha obrigatória, mínimo de 12 caracteres e máximo de 72 bytes, conforme a política de segurança |

`LoginResponse` possui dois formatos: acesso concluído (`accessToken`, `tokenType`, `expiresIn`, `segundoFatorPendente: false`) e desafio pendente (`desafio`, `expiresIn`, `segundoFatorPendente: true`). Campos nulos são omitidos pela implementação.

### Autenticação — Segundo Fator

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `TotpDesativarRequest` | Entrada | `senha` (`String`), `codigo` (`String`) | `senha`: obrigatório, mín. caracteres 1<br>`codigo`: obrigatório, mín. caracteres 1, padrão `[0-9]{6}` |
| `TotpConfigurarRequest` | Entrada | `senha` (`String`) | `senha`: obrigatório, mín. caracteres 1 |
| `TotpAtivarRequest` | Entrada | `codigo` (`String`) | `codigo`: obrigatório, mín. caracteres 1, padrão `[0-9]{6}` |
| `TotpConfiguracaoResponse` | Saída | `segredo` (`String`), `uri` (`String`), `qrCodeSvg` (`String`) | Dados sensíveis; não compartilhar |
| `TotpStatusResponse` | Saída | `ativo` (`boolean`), `ativadoEm` (`Instant`) | `ativadoEm` pode ser nulo |

### Cursos — Permissões

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `CursoPermissaoRequest` | Entrada | `usuarioId` (`Long`), `permissao` (`String`) | `usuarioId`: obrigatório, > 0<br>`permissao`: obrigatório, `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR`, `REMOVER` |
| `CursoPermissaoResponse` | Saída | `id` (`Long`), `cursoId` (`Long`), `usuarioId` (`Long`), `nomeUsuario` (`String`), `permissao` (`String`), `concedidoEm` (`Instant`), `concedidoPorId` (`Long`) | `permissao`: `VISUALIZAR`, `EDITAR_CURSO`, `EDITAR_GRADE`, `PUBLICAR`, `REMOVER` |

### DTOs de apoio

| DTO | Direção | Campos | Validações / observações |
| --- | --- | --- | --- |
| `PageResponseUsuarioResponse` | Saída | `content` (`List<UsuarioResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseTurmaResponse` | Saída | `content` (`List<TurmaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseEnturmacaoResponse` | Saída | `content` (`List<EnturmacaoResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseTurmaColegaResponse` | Saída | `content` (`List<TurmaColegaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseDisciplinaResponse` | Saída | `content` (`List<DisciplinaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseCursoResponse` | Saída | `content` (`List<CursoResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |
| `PageResponseMatriculaResponse` | Saída | `content` (`List<MatriculaResponse>`), `page` (`Integer`), `size` (`Integer`), `totalElements` (`Long`), `totalPages` (`Integer`) | — |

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
  "unidadeDuracao": "MES",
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
  "unidadeDuracao": "MES",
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
  "expiresIn": 1800,
  "segundoFatorPendente": false
}
```

### `POST /turmas/1/horarios`

```http
POST /turmas/1/horarios
Authorization: Bearer <token>
Content-Type: application/json
{"diaSemana":"MONDAY","horaInicio":"19:00:00","horaFim":"19:45:00"}
```

Resposta ilustrativa — `201 Created`:

```json
{"id":1,"turmaId":1,"diaSemana":"MONDAY","horaInicio":"19:00:00","horaFim":"19:45:00"}
```

### `POST /auth/verify-email`

```json
{"email":"aluno@example.com","senha":"ExemploSeguro!2027","codigo":"123456"}
```

Substitua o código pelo recebido. Sucesso: `200 OK`.

### `POST /auth/2fa/configurar`

Com JWT de acesso, envie `{"senha":"ExemploSeguro!2027"}`. A resposta contém `segredo`, `uri` e `qrCodeSvg`; configure o autenticador com TOTP SHA-1, seis dígitos e período de 30 segundos.

### `POST /auth/2fa/ativar`

Com JWT de acesso, envie `{"codigo":"123456"}`, substituindo pelo código atual. Sucesso: `200 OK`, com `ativo: true` e `ativadoEm`.

### `POST /auth/login/2fa`

Com segundo fator ativo, o login normal retorna `202 Accepted`:

```json
{"expiresIn":300,"segundoFatorPendente":true,"desafio":"TOKEN_DE_DESAFIO"}
```

Envie o desafio e um código atual ainda não utilizado:

```json
{"desafio":"TOKEN_DE_DESAFIO","codigo":"123456"}
```

Sucesso: `200 OK` com `accessToken`, `tokenType`, `expiresIn` e
`segundoFatorPendente: false`.

O desafio não deve ser utilizado como Bearer de acesso.

O JWT de desafio possui escopo `segundo-fator`, validade de cinco minutos
e a claim `versao_token`. O servidor valida sua assinatura, emissor,
expiração, escopo e versão da credencial.

A reutilização de intervalos TOTP anteriormente aceitos é impedida
pelo registro do último passo utilizado.

### `POST /auth/2fa/desativar`

Com JWT de acesso, envie `{"senha":"ExemploSeguro!2027","codigo":"123456"}`. Sucesso: `204 No Content`.

### `POST /auth/forgot-password`

Solicita o envio ou reenvio de um código temporário de recuperação de senha.

**Requisição:**

```http
POST /auth/forgot-password
Content-Type: application/json

{
  "email": "aluno@example.com"
}
```

**Resposta — 202 Accepted:**

```json
{
  "mensagem": "Caso seja possível prosseguir, você receberá instruções por e-mail."
}
```

A resposta não informa se o endereço possui uma conta cadastrada.
O envio do código respeita os limites de segurança da aplicação.

### `POST /auth/change-password`

Redefine a senha mediante um código válido de recuperação.

**Requisição:**

```http
POST /auth/change-password
Content-Type: application/json

{
  "email": "aluno@example.com",
  "codigo": "123456",
  "novaSenha": "NovaSenhaSegura!2027"
}
```

**Resposta — 204 No Content**

A resposta não possui corpo.

Após a redefinição:

- A senha anterior deixa de ser válida.
- O código de recuperação é invalidado.
- A operação de recuperação é concluída.
- O contador de falhas de autenticação é reinicializado.
- O bloqueio temporário da conta é removido.
- A versão da credencial JWT é incrementada.
- Os tokens emitidos com versões anteriores são rejeitados.
- O usuário recebe um aviso de alteração de senha.
- O segundo fator permanece ativo, caso tenha sido configurado.

O usuário deverá realizar uma nova autenticação utilizando sua nova senha.

## Diagrama do Fluxo de autenticação

```mermaid
flowchart TD
    A[Solicitar recuperação de senha] --> B[POST /auth/forgot-password]
    B --> C{Envio permitido?}
    C -->|Não| D[202 Accepted]
    C -->|Sim| E[Criar operação de recuperação]
    E --> F[Enviar código por e-mail]
    F --> D
    D --> G[Informar código e nova senha]
    G --> H[POST /auth/change-password]
    H --> I{Código e senha válidos?}
    I -->|Não| J[400 Bad Request]
    I -->|Sim| K[Atualizar hash da senha]
    K --> L[Reinicializar bloqueio e tentativas]
    L --> M[Incrementar versão JWT]
    M --> N[Concluir operação]
    N --> O[Enviar aviso de segurança]
    O --> P[204 No Content]
    P --> Q[Realizar novo login]
    Q --> R{TOTP ativo?}
    R -->|Sim| S[Confirmar segundo fator]
    R -->|Não| T[Emitir JWT de acesso]
    S --> T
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
