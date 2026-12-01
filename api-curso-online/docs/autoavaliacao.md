# Autoavaliação

Os 10 critérios avaliados na revisão do código, descritos em `Aula 10-11/AVALIACAO.md`, no repositório da disciplina. Para cada critério, apresenta-se a avaliação do grupo e as respectivas evidências na implementação.

- ✅ Atende
- ◐ Atende em parte
- ❌ Não atende

| Critério | Marca | Evidência |
|---|---|---|
| P1 A API sobe seguindo o README | ✅ | `README.md`, seção "Como executar", com instruções para Linux, macOS e Windows, configuração das variáveis de ambiente, Docker Compose, PostgreSQL e Maven Wrapper. |
| P2 Cada classe no pacote da sua camada | ✅ | `src/main/java/api/`, organizado nos pacotes `model`, `repository`, `dto`, `mapper`, `service`, `controller` e `security`, com separação entre os domínios acadêmico, identidade e acesso. |
| P3 Migrations e `@Entity` de todas as tabelas, e a API sobe | ✅ | `src/main/resources/db/migration/`, com 11 migrations (V001 a V011), e `api/model/`, contendo as entidades acadêmicas, de identidade e de segurança. A estrutura do banco é gerenciada pelo Flyway e validada pelo Hibernate. |
| P4 DTOs de entrada e de saída de todas as entidades | ✅ | `api/dto/`, contendo DTOs de cadastro, atualização, consulta, autenticação, recuperação de senha, segundo fator, paginação e operações acadêmicas. As entidades internas de segurança são manipuladas pelos serviços, sem exposição direta de seus dados sensíveis. |
| P5 Repository, Mapper, Service e Controller de todas, com o comentário no topo, e o mapa da estrutura | ✅ | Camadas organizadas em `api/repository`, `api/mapper`, `api/service` e `api/controller`, conforme as responsabilidades de cada recurso. O mapa completo da estrutura está documentado no `README.md`, na seção "Arquitetura". |
| P6 API simples: `POST`, `GET` e `GET /{id}`, com `400` e `404` | ✅ | `UsuarioController`, `CursoController`, `TurmaController`, `GradeCursoController`, `MatriculaController`, `EnturmacaoController` e `GradeHorarioTurmaController`. As validações utilizam `@Valid`, e as exceções são tratadas centralmente pelo `ApiExceptionHandler`, incluindo respostas `400 Bad Request` e `404 Not Found`. |
| P7 No mínimo 3 regras de negócio implementadas, com `400` quando violadas | ✅ | 12 regras de negócio acadêmicas (RN-01 a RN-12), implementadas principalmente em `CursoService`, `GradeCursoService`, `EnturmacaoService`, `PlanejamentoService` e `GradeHorarioTurmaService`. As violações são tratadas por `RegraDeNegocioException`, com retorno HTTP `400`. |
| P8 As regras atendem ao problema e ao tema | ✅ | `README.md`, seção "O problema". As regras garantem a integridade das grades curriculares, consistência das cargas horárias, controle de vagas, gestão das situações acadêmicas, planejamento das turmas e prevenção de conflitos de horários docentes. |
| P9 Código igual ao desenho | ✅ | `docs/modelo-de-dominio.md` e `docs/contrato-da-api.md`, contendo entidades, relacionamentos, diagramas ER, migrations, rotas, DTOs, enums, regras de negócio e códigos de resposta HTTP correspondentes à implementação. |
| P10 README completo e bem escrito | ✅ | `README.md`, contendo identificação dos integrantes, contextualização do problema, tecnologias, arquitetura, mapa da estrutura, entidades, diagrama ER, regras de negócio, migrations, rotas, instruções de execução e referências à documentação complementar. |

## Segurança — Carta C4: Guardião

Além dos critérios acadêmicos, o projeto incorpora os seguintes mecanismos de autenticação, autorização e proteção de acesso:

- ✅ Autenticação utilizando JWT Bearer com assinatura HS256.
- ✅ Armazenamento de senhas utilizando BCrypt.
- ✅ Política de segurança de senhas.
- ✅ Verificação de endereço de e-mail.
- ✅ Controle de tentativas de autenticação.
- ✅ Bloqueio temporário contra tentativas excessivas.
- ✅ Controle de frequência de envio de códigos.
- ✅ Respostas genéricas para reduzir a enumeração de contas.
- ✅ Avisos de segurança por e-mail.
- ✅ Recuperação e redefinição de senha.
- ✅ Invalidação de códigos de recuperação após utilização.
- ✅ Versionamento e revogação de tokens JWT após alteração de senha.
- ✅ Autenticação em dois fatores utilizando TOTP.
- ✅ Criptografia dos segredos TOTP utilizando AES-256-GCM.
- ✅ Geração local de QR Codes utilizando ZXing.
- ✅ Proteção contra reutilização de intervalos TOTP.
- ✅ Separação entre tokens de acesso e tokens de desafio.
- ✅ Controle de acesso baseado em papéis (RBAC).
- ✅ Controle de acesso baseado em relacionamentos (ReBAC).
- ✅ Controle de acesso baseado em atributos (ABAC).
- ✅ Delegação e revogação de permissões sobre cursos.
- ✅ Persistência segura da chave de assinatura JWT.

## Resultado da autoavaliação

| Classificação | Quantidade |
|---|---:|
| ✅ Atende | 10 |
| ◐ Atende em parte | 0 |
| ❌ Não atende | 0 |
| **Total** | **10** |

**Percentual de atendimento aos critérios: 100%.**

**Nota máxima total esperada: 10,0 pontos.**
