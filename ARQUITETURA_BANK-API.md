# Bank API — Arquitetura e Evolução

> Documento vivo. Registra o que o projeto quer ser, as decisões tomadas e o que já existe.
> Deve ser atualizado a cada etapa relevante.

---

## 1. Objetivo do projeto

O **Bank API** tem dois objetivos que andam juntos:

1. **Prática e reaprendizado de Java.** Codificar à mão, com frequência, para não perder a prática e
   relembrar a linguagem e o ecossistema: *records*, `Optional`, exceções, injeção de dependência, JPA,
   testes, Java moderno em geral.
2. **Construir a API de um banco.** O ponto de partida é o cadastro de clientes. A evolução natural é
   simular um banco de verdade: contas, saldo, depósitos, saques, transferências, extrato, com os
   problemas reais desse domínio (dinheiro, concorrência, idempotência, consistência e segurança).

O projeto é de estudo, mas deve ser construído como se fosse crescer: decisões de design explícitas,
camadas separadas, commits pequenos e rastreáveis. O que ainda não existe está registrado na seção 5.

### Como trabalhamos

- Sessões curtas de código (20 a 50 minutos), seguidas de revisão crítica.
- A revisão avalia orientação a objetos, SOLID, código limpo, arquitetura hexagonal, DDD e boas
  práticas de Java.
- Commits atômicos seguindo **Conventional Commits** (`feat`, `fix`, `refactor`, `test`, `chore`...).
- Neste momento o foco é **praticar Java e desenhar bem**. A cobertura exaustiva de testes fica
  para quando a aplicação estiver funcional.

---

## 2. Tecnologias, arquitetura e padrões

A lista abaixo mistura o que **já está em uso** e o que **pretendemos adotar**. A coluna *Status*
diz qual é qual. A ideia é ajustar e incrementar aos poucos.

### 2.1 Tecnologias

| Tecnologia | Uso | Status |
|---|---|---|
| Java 25 | Linguagem | Em uso |
| Spring Boot 4.2 | Framework (web, validação, JPA) | Em uso |
| Gradle (Kotlin DSL) | Build | Em uso |
| Spring Data JPA / Hibernate | Persistência | Em uso |
| Bean Validation | Validação de entrada na borda HTTP | Em uso |
| H2 (em memória) | Banco de desenvolvimento e testes | Em uso |
| PostgreSQL | Banco alvo (driver já presente) | Planejado |
| `spring-security-crypto` (BCrypt) | Hash de senha, atrás de uma porta | Em uso |
| JUnit 5, Mockito, MockMvc, `@DataJpaTest` | Testes | Em uso |
| Docker / Docker Compose | Subir PostgreSQL local e, depois, a aplicação | Planejado |
| Flyway | Migração de schema | Planejado |
| Testcontainers | Testes de persistência contra PostgreSQL real | Planejado |
| Spring Security (autenticação e autorização) | Proteger a API | Planejado |
| Actuator, logs estruturados | Observabilidade | Planejado |
| ArchUnit | Garantir a regra de dependência por teste | Planejado |
| CI (GitHub Actions) | Build e testes a cada push | Planejado |

### 2.2 Arquitetura: Hexagonal (Ports and Adapters) com Clean Architecture

Três camadas, e as dependências apontam **sempre para dentro**:

```
infrastructure  ──►  application  ──►  core
(adaptadores)        (casos de uso      (domínio)
                      e portas)
```

| Camada | Pacote | Responsabilidade | Pode conhecer |
|---|---|---|---|
| **core** | `core.domain`, `core.exception` | Entidades, value objects, regras e exceções de negócio. Sem framework. | Nada |
| **application** | `application.usecase`, `application.port.input`, `application.port.output` | Casos de uso e portas de entrada e saída. | `core` |
| **infrastructure** | `infrastructure.web`, `.persistence`, `.security`, `.config`, `.handler` | Controllers, JPA, BCrypt, configuração. Implementam as portas. | `application`, `core` |

Regras que seguimos:

- O domínio não importa Spring, JPA nem Jakarta.
- Casos de uso falam com o mundo exterior só por **portas** (interfaces). Quem as implementa é a
  infraestrutura.
- Nenhuma entidade de persistência (`ClientModel`) sai da camada de infraestrutura.
- O controller converte *request* em *command* e *domínio* em *response*.

### 2.3 Padrões e práticas

**Domínio (DDD)**
- *Value objects* como `record` com invariantes no construtor compacto (`Email`, `RawPassword`,
  `PasswordHash`).
- Método de fábrica no agregado (`Client.register`).
- Exceções de negócio no `core` (`EmailAlreadyRegisteredException`, `InvalidEmailException`,
  `InvalidPasswordException`).
- Dados sensíveis nunca aparecem em `toString`.

**API**
- REST: `201 Created` com `Location`, `400` para entrada inválida, `409` para conflito.
- DTOs de entrada e saída separados do domínio.
- Tratamento centralizado de erros em `@RestControllerAdvice`.

**Persistência**
- Porta de saída implementada por um adaptador que converte `Client` em `ClientModel` e de volta.
- Unicidade garantida pelo banco, com *constraint* nomeada (`uk_client_email`), e traduzida para
  exceção de domínio.

**Segurança**
- Senha guardada apenas como hash BCrypt.
- Configuração sensível via variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASS`), sem segredos
  no repositório.

**Processo**
- Conventional Commits, commits atômicos, branches por tipo (`feature/`, `fix/`, `refactor/`...).
- TDD como referência de trabalho; testes por camada (unidade do domínio e do caso de uso,
  slice web, slice de persistência).

---

## 3. O que foi implementado (branch `refactor/client-review-round-1`)

### 3.1 Funcionalidade

**`POST /clients`**: cadastro de cliente.

| Campo | Regra de entrada (request) |
|---|---|
| `name` | obrigatório, 2 a 30 caracteres |
| `lastName` | obrigatório, 2 a 50 caracteres |
| `email` | obrigatório, formato de e-mail, 7 a 100 caracteres |
| `password` | obrigatório, 8 a 64 caracteres |

Respostas:

| Status | Quando |
|---|---|
| `201` | Cliente criado. Corpo com `id`, `name`, `lastName`, `email` (nunca a senha). Header `Location`. |
| `400` | Campos inválidos, e-mail fora do formato do domínio ou senha acima de 72 bytes (limite do BCrypt). |
| `409` | E-mail já cadastrado (comparação sem diferenciar maiúsculas de minúsculas). |

### 3.2 Estrutura de pacotes

```
com.bodegami.bank
├── core
│   ├── domain         Client, Email, PasswordHash, RawPassword
│   └── exception      EmailAlreadyRegisteredException, InvalidEmailException, InvalidPasswordException
├── application
│   ├── port.input     RegisterClientUseCasePort, RegisterClientCommand
│   ├── port.output    ClientRepositoryPort, PasswordHasherPort
│   └── usecase        RegisterClientUseCase
└── infrastructure
    ├── web.controller ClientController (+ dto: NewClientRequest, NewClientResponse)
    ├── handler        GlobalExceptionHandler (+ dto de erro)
    ├── persistence    ClientRepository, adapter.ClientRepositoryAdapter, dto.ClientModel
    ├── security       BCryptPasswordHasher
    └── config         SecurityConfig
```

### 3.3 Decisões de design já tomadas

- **`Email` valida e normaliza a si mesmo** (remove espaços, minúsculas, formato). Corrige o que não
  muda o significado e rejeita o que exigiria adivinhar.
- **`RawPassword` valida o limite de 72 bytes do BCrypt** (bytes UTF-8, não caracteres) antes de
  chegar ao hash. Sem isso, senhas longas com caracteres multibyte viravam erro 500.
- **O caso de uso recebe objetos já válidos.** O controller constrói `Email` e `RawPassword`, então o
  erro sai na borda e o caso de uso trabalha só com valores confiáveis.
- **A senha em texto nunca é persistida**: o caso de uso a entrega à porta `PasswordHasherPort` e
  guarda só o `PasswordHash`.
- **Só o erro de e-mail duplicado vira `409`.** O adaptador confere o nome da *constraint*
  (`uk_client_email`, sem diferenciar maiúsculas, porque o H2 devolve em maiúsculas). Qualquer outra
  violação de integridade é relançada com a causa original.

### 3.4 Testes (38 no total)

| Camada | Classe | O que cobre |
|---|---|---|
| Domínio | `EmailTest` | Normalização e rejeição de formatos inválidos |
| Domínio | `RawPasswordTest` | Limite de 72 bytes (limite exato e acima) e `null` |
| Aplicação | `RegisterClientUseCaseTest` | Persistência do hash e e-mail em minúsculas, com `ArgumentCaptor` |
| Persistência | `ClientRepositoryAdapterTest` | E-mail duplicado e violação que não é de e-mail (`@DataJpaTest`) |
| Web | `ClientControllerTest` | `201`, `400` (senha, e-mail, campos inválidos parametrizados) e `409` |
| Contexto | `BankApplicationTests` | A aplicação sobe |

---

## 4. Revisão crítica do estado atual

Resumo da avaliação feita ao final desta branch:

- **Desenho do código:** profissional. Camadas, domínio com invariantes e dependências corretas.
- **Prontidão para produção:** de projeto de estudo. Faltam migração de schema, autenticação,
  observabilidade, CI e testes contra o banco real.

---

## 5. Roadmap e pendências

Itens marcados em ordem aproximada de prioridade.

**Próximo passo imediato**
- [ ] `GET /clients/{id}`: porta de entrada, caso de uso, `Optional` no repositório, `ClientNotFoundException`
      e `404`. Avaliar identificador UUID em vez de `Long` sequencial.
- [ ] Definir onde vive o mapeamento `ClientModel` ↔ `Client` (método privado ou `ClientMapper`).

**Persistência e infraestrutura**
- [ ] PostgreSQL com Docker Compose e perfis (`dev`, `test`, `prod`).
- [ ] Flyway para o schema; remover a geração automática do Hibernate.
- [ ] Testcontainers nos testes de persistência.
- [ ] Desabilitar o console H2 fora de `dev`.
- [ ] Renomear `ClientModel` para `ClientEntity` e reorganizar o pacote.

**API**
- [ ] Respostas de erro com `ProblemDetail` (RFC 9457), handler genérico e tratamento de JSON malformado.
- [ ] Versionamento (`/v1`) e documentação OpenAPI.
- [ ] Paginação onde houver listagens.

**Segurança**
- [ ] Autenticação e autorização (Spring Security) antes de expor dados pessoais.
- [ ] Revisar o `409` de e-mail duplicado, que permite descobrir quais e-mails já são clientes.
- [ ] Limitação de taxa nas rotas públicas.

**Domínio**
- [ ] Invariantes no `Client` (nome e sobrenome).
- [ ] Mínimo de caracteres no `RawPassword`.
- [ ] Domínio de contas: `Account`, `Money` com `BigDecimal`, transações, concorrência e idempotência.

**Qualidade e operação**
- [ ] Pipeline de CI (build e testes).
- [ ] ArchUnit para proteger a regra de dependência.
- [ ] Actuator, logs estruturados e id de correlação.
- [ ] Análise estática e formatação automática.
- [ ] `README` do projeto e Dockerfile.
