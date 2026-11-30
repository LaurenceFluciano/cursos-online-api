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



### RegistroPendente

Tabela: `registro_pendente`.

Solicitação de criação/ativação de conta, antes da confirmação do e-mail.

| Atributo | Tipo Java | Coluna | Obrigatório | Regra |
| --- | --- | --- | --- | --- |
| `id` | `Long` | `usuario_id` | sim | PK e FK para usuario, via @MapsId |
| `usuario` | `Usuario` | `usuario_id` | sim | Relacionamento 1:1 |
| `senhaHash` | `String` | `senha_hash` | sim | Hash da senha da solicitação |
| `codigoHash` | `String` | `codigo_hash` | sim | Hash do código de verificação |
| `expiraEm` | `Instant` | `expira_em` | sim | Expiração da solicitação |
| `tentativas` | `Integer` | `tentativas` | sim | Inicialmente 0 |

O enum `TipoOperacao` contém `CRIACAO_CONTA` e `RECUPERACAO_SENHA`, mas não está mapeado na entidade enviada. A generalização para operações pendentes não é representada como existente.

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

**RN-01:** uma disciplina não pode integrar mais de uma vez a grade do mesmo curso, independentemente da fase e da publicação. A entidade enviada não declara `@UniqueConstraint` para esse par; a existência da constraint SQL precisa ser conferida na migration correspondente.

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

Oferta de uma disciplina em um período letivo. O professor pode ser vinculado depois da criação.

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

A exclusão de turma é bloqueada se houver enturmações ou planejamento, evitando falha de chave estrangeira e perda de histórico.

| Tipo de período | Meses | Dias letivos mínimos no enum |
|---|---|---|
| BIMESTRE | 2 | 34 |
| TRIMESTRE | 3 | 50 |
| QUADRIMESTRE | 4 | 67 |
| SEMESTRE | 6 | 100 |
| ANUAL | 12 | 200 |

Esses valores estão definidos no enum; sua aplicação como validação não foi comprovada.

O status é calculado pela data atual (`LocalDate.now()`), na seguinte ordem:

| Status | Condição |
|---|---|
| AGENDADA | Hoje anterior a `dataInicio` |
| PLANEJAMENTO | Hoje anterior a `dataInicioAulas`, após o início da turma |
| EM_ANDAMENTO | Até `dataFimAulas`, inclusive, após o início das aulas |
| FINALIZACAO | Depois de `dataFimAulas` e até `dataFim`, inclusive |
| ENCERRADA | Depois de `dataFim` |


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
    registro_pendente {
        BIGINT usuario_id PK, FK
        VARCHAR senha_hash
        VARCHAR codigo_hash
        TIMESTAMPTZ expira_em
        INTEGER tentativas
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
| V001 | `V001__identidade_acesso.sql` | usuario, usuario_papel, usuario_credencial, registro_pendente e administrador inicial |
| V002 | `V002__criar_dominio_academico.sql` | curso, disciplina, grade_curso, matricula, turma, enturmacao e planejamento |
| V003 | `V003__autorizacao_academica.sql` | status do curso, dono da disciplina e curso_permissao |
| V004 | `V004__tornar_professor_turma_opcional.sql` | torna professor_id opcional em turma |
| V005 | `V005__adicionar_status_enturmacao.sql` | adiciona o status da enturmação |
| V006 | `V006__adicionar_unidade_duracao_curso.sql` | adiciona `curso.unidade_duracao`; registros anteriores recebem `MES` |

A autorização de turma é contextual e usa os relacionamentos já existentes (`dono_id`, `professor_id`, `enturmacao` e `matricula`). Esta alteração não cria entidade nem tabela `TurmaPermissao`; a tabela `CursoPermissao` existente continua sendo exclusiva das permissões delegadas em cursos.

## Detalhamento das alterações de código

As linhas abaixo referem-se à versão deste código nesta alteração. Os caminhos começam na raiz do repositório.

### 1. Duração e carga horária do curso

| Arquivo e linhas | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/model/academico/EnumUnidadeDuracao.java:1-22` | Criado o enum `DIA`, `SEMANA`, `MES`, `ANO`, com conversão para horas. | Centraliza a convenção usada no cálculo: 24, 168, 720 e 8.760 horas por unidade. Mês e ano são aproximações fixas de 30 e 365 dias. |
| `api-curso-online/src/main/java/api/model/academico/Curso.java:24-28,47-60,87-88,117-118` | Adicionado `unidadeDuracao` ao model, ao construtor e aos acessores. | O valor passa a fazer parte do estado persistido do curso, junto com `duracao` e `cargaHoraria`. |
| `api-curso-online/src/main/java/api/dto/academico/curso/CursoRequest.java:19-21`; `CursoUpdateRequest.java:17-19`; `CursoResponse.java:11-13`; `CursoDetalheResponse.java:15-17` | Unidade obrigatória na criação, opcional no PATCH e presente nas duas respostas. | Mantém a unidade explícita no JSON de entrada e de saída; o PATCH aceita apenas os campos alterados. |
| `api-curso-online/src/main/java/api/mapper/academico/CursoMapper.java:8-27` | Mapeamento da unidade entre DTO, entidade e resposta. | Evita perder o campo na criação, atualização ou leitura do curso. |
| `api-curso-online/src/main/java/api/service/academico/CursoService.java:86-113,183-196` | RN-07 aplicada no POST e PATCH. No PATCH, o cálculo usa cada valor recebido ou o valor já salvo quando o campo não veio. | Impede que alterações parciais deixem carga horária incompatível. A violação lança `RegraDeNegocioException` e vira HTTP 400 pelo tratamento existente. |
| `api-curso-online/src/main/resources/db/migration/V006__adicionar_unidade_duracao_curso.sql:1-7` | Criada a coluna não nula `curso.unidade_duracao`. Registros existentes recebem `MES` durante a migration; depois o default é removido. | Dá um valor inicial aos cursos antigos sem tornar a unidade opcional para novos cadastros. |

### 2. Permissões de turma e consulta de colegas

| Arquivo e linhas | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/security/TurmaAuthorization.java:22-136` | Criadas as verificações contextuais de administrador, coordenador dono, professor responsável e aluno enturmado. | O professor só consulta a turma nos estados `PLANEJAMENTO` e `EM_ANDAMENTO`; o aluno só acessa turma em que tem enturmação não cancelada. Alterações ficam com administrador ou coordenador dono. |
| `api-curso-online/src/main/java/api/repository/academico/TurmaRepository.java:26-74` | Adicionadas consultas paginadas de turmas por matrícula de aluno e por professor/datas. | Filtra as listagens no banco e limita as turmas visíveis aos vínculos e períodos descritos acima. |
| `api-curso-online/src/main/java/api/service/academico/TurmaService.java:53-80,83-119,121-166` | Aplicadas as regras à listagem, consulta individual, criação, edição, remoção e vínculo de professor. A vinculação também exige que o usuário tenha o papel `PROFESSOR`. | O controller não é a única barreira: o service confere o usuário atual e a propriedade da turma. As consultas que falham usam a exceção de recurso não encontrado já tratada pela API. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java:52-99` | A listagem completa fica para gestor e professor autorizado; o aluno consulta a própria enturmação e uma lista separada de colegas. | A resposta de colegas contém apenas o nome dos demais alunos, sem expor número ou dados da matrícula. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java:102-138,141-158,201-310` | Protegidas a criação, as transições acadêmicas e a exclusão da enturmação com autorização contextual. | As operações que alteram registros exigem administrador ou coordenador dono; as regras de status e período continuam sendo verificadas antes de salvar. |
| `api-curso-online/src/main/java/api/dto/academico/enturmacao/TurmaColegaResponse.java:1-3` | Criado DTO de colega com somente o nome. | Mantém a resposta mínima para a permissão concedida ao aluno. |
| `api-curso-online/src/main/java/api/controller/academico/TurmaController.java:55-107,108-227`; `EnturmacaoController.java:59-118,208-228,230-421` | Revisadas as permissões das rotas de turma e enturmação e adicionada `GET /turmas/{idTurma}/alunos/colegas`. | As rotas de leitura aceitam os papéis previstos e o service verifica o vínculo concreto; rotas de alteração continuam restritas a gestores. |

### 3. Início individual, em lote ou de todos os alunos

| Arquivo e linhas | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/dto/academico/enturmacao/IniciarEnturmacoesRequest.java:1-10` | Criado o DTO com uma lista opcional de IDs positivos. | Uma lista com IDs seleciona alunos; lista vazia inicia todos os alunos ainda elegíveis. |
| `api-curso-online/src/main/java/api/repository/academico/EnturmacaoRepository.java:46-74` | Criadas consultas com bloqueio de escrita para selecionar os registros da turma. | O bloqueio evita que duas operações em lote alterem simultaneamente os mesmos registros. |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java:141-198` | Mantida a rota por aluno e adicionada a operação `iniciarEmLote`. | Confere a turma em andamento, a permissão do gestor, a existência de todos os IDs na mesma turma e o status `ENTURMADO` antes de alterar qualquer registro. A operação é transacional. |
| `api-curso-online/src/main/java/api/controller/academico/EnturmacaoController.java:150-205` | Mantida `POST /turmas/{idTurma}/alunos/{idEnturmacao}/iniciar` e adicionada `POST /turmas/{idTurma}/alunos/iniciar`. | A resposta devolve a lista de enturmações alteradas; seleção inválida falha sem iniciar parcialmente. |

Exemplos do corpo da rota em lote:

```json
{ "enturmacaoIds": [4, 5, 6] }
```

Para iniciar todos os que ainda estão `ENTURMADO`:

```json
{ "enturmacaoIds": [] }
```

### 4. Vínculos curriculares e regras de exclusão

| Arquivo e linhas | O que foi feito | Como e por quê |
| --- | --- | --- |
| `api-curso-online/src/main/java/api/service/academico/EnturmacaoService.java:102-138` | Na criação da enturmação, conferido se a disciplina da turma pertence à grade do curso da matrícula e se o aluno já está na turma. | Evita vínculos acadêmicos incompatíveis e devolve erro de regra antes da restrição de unicidade do banco. |
| `api-curso-online/src/main/java/api/service/academico/CursoService.java:115-137`; `TurmaRepository.java:76-84` | Exclusão do curso bloqueada se uma disciplina de sua grade estiver em turma, se ainda houver itens de grade ou se houver matrículas. | O vínculo entre curso e turma é indireto: `GradeCurso` e `Turma` apontam para a mesma `Disciplina`. A consulta detecta esse caso sem criar FK nova. |
| `api-curso-online/src/main/java/api/service/academico/GradeCursoService.java:62-71`; `GradeCursoController.java:68-87` | Adicionada a consulta de um item específico em `GET /cursos/{idCurso}/grades/{idGrade}`. | O service verifica a visibilidade do curso e busca o item limitado ao curso informado, evitando retornar um item de outra grade. |
| `api-curso-online/src/main/java/api/service/academico/GradeCursoService.java:104-158,192-200`; `TurmaRepository.java:76` | Exclusão da grade e troca da disciplina bloqueadas quando existe turma usando a disciplina. | A turma não referencia diretamente o item de grade; a checagem usa `disciplina_id`. |
| `api-curso-online/src/main/java/api/service/academico/TurmaService.java:102-118`; `EnturmacaoRepository.java:35`; `PlanejamentoRepository.java:14-18` | Exclusão da turma bloqueada quando há enturmações ou planejamento. | Retorna erro de domínio antes de a FK impedir a exclusão no banco. |
| `api-curso-online/src/main/java/api/service/academico/MatriculaService.java:109-126`; `EnturmacaoRepository.java:33` | Exclusão da matrícula bloqueada quando há qualquer enturmação, inclusive cancelada. | Preserva o histórico e evita violação da FK de `enturmacao`. |
| `api-curso-online/src/main/java/api/service/academico/MatriculaService.java:72-78,126-145` | Consultas de aluno, curso ou matrícula inexistente passaram a lançar `RecursoNaoEncontradoException`. | Mantém os erros 404 no tratamento centralizado da API em vez de lançar exceções HTTP diretamente do service. |
| `api-curso-online/src/main/java/api/controller/academico/CursoController.java:153-174`; `GradeCursoController.java:152-180`; `MatriculaController.java:164-186`; `TurmaController.java:163-183` | Documentadas as respostas HTTP 400 para exclusões bloqueadas. | As regras são erros de negócio tratados pelo `ApiExceptionHandler`, não falhas SQL expostas ao cliente. |

Não apaguei itens da grade automaticamente ao excluir o curso. A rota de curso exige que os itens sejam removidos separadamente; se algum estiver ligado a uma turma, a própria rota da grade também rejeita a exclusão. Isso evita apagar histórico acadêmico em cascata.
