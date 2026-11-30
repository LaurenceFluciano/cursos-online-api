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
| `cargaHoraria` | `Integer` | `carga_horaria` | sim | Positiva no DTO |
| `dono` | `Usuario` | `dono_id` | sim | FK para usuario |
| `status` | `StatusCurso` | `status` | sim | Inicialmente EM_PLANEJAMENTO |

**RN-02:** a publicação exige que a soma das cargas horárias da grade seja igual à carga horária do curso. Divergências são permitidas durante o planejamento.

**RN-07 (pendente de confirmação da implementação):** a carga horária não pode exceder a duração convertida em horas. A entidade enviada ainda não possui a unidade de duração; portanto, ela não aparece como coluna existente.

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
    operacao_pendente {
        BIGINT id PK
        BIGINT usuario_id FK
        VARCHAR tipo_operacao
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
    usuario ||--o{ operacao_pendente : "usuario_id"
    usuario ||--o{ aviso_seguranca_envio : "usuario_id"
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

As migrations ficam em `src/main/resources/db/migration`. A tabela referenciada deve existir antes da que a referencia. A V001 foi disponibilizada anteriormente; as demais referências abaixo seguem o histórico de implementação e precisam ser conferidas com os arquivos SQL atuais.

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
