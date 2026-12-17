# Monetiza

Sistema Spring Boot de gerenciamento de logística reversa de resíduos para cooperativas e beneficiadores de insumos de pós-uso. Inclui cadastro de clientes (PF/PJ), contas, movimentações financeiras, geração de tokens, **cadastro público de perfis (Destinador, Colaborador, Cooperado), agendamento de coletas, conversão de pontos em tokens (10 kg = 1 token) e resgate de benefícios**, e páginas web (Thymeleaf).

## Requisitos

- Java 21
- Maven (ou o Maven Wrapper incluído no repositório)

## Como executar

### Desenvolvimento (padrão)

```bash
./mvnw spring-boot:run        # Linux/macOS
mvnw.cmd spring-boot:run      # Windows
```

O perfil `dev` é o padrão (`spring.profiles.default: dev`) e usa H2 em memória. Não é necessário configurar banco nem variáveis de ambiente.

- Usuário admin criado automaticamente no perfil `dev`: e-mail `admin@admin.com`, senha `admin`, nome `Admin` (disponível no login web e em `POST /api/auth/login`).
- **Dados de desenvolvimento (dev profile): subtipos de resíduo padrão (Seco, Úmido, Eletrônico) e benefícios de exemplo são semeados automaticamente.**
- Aplicação: http://localhost:8080
- Console H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:test`, usuário `sa`, senha em branco)
- Swagger UI: http://localhost:8080/swagger-ui.html

### Produção

O perfil `prod` exige PostgreSQL e as variáveis de ambiente abaixo:

| Variável        | Obrigatória | Descrição                                            |
| --------------- | ----------- | ---------------------------------------------------- |
| `DB_URL`        | sim         | JDBC URL do PostgreSQL                               |
| `DB_USERNAME`   | sim         | Usuário do banco                                     |
| `DB_PASSWORD`   | sim         | Senha do banco                                       |
| `JWT_SECRET`    | sim         | Segredo HS256 (mínimo 32 bytes) para assinatura JWT  |
| `PORT`          | não         | Porta HTTP (padrão `8080`)                           |
| `SPRING_PROFILES_ACTIVE` | não | Defina como `prod` (o Dockerfile já define)         |

```bash
export DB_URL=jdbc:postgresql://localhost:5432/monetiza
export DB_USERNAME=monetiza
export DB_PASSWORD=segredo
export JWT_SECRET='um-segredo-forte-com-no-minimo-32-bytes'
./mvnw -Pprod spring-boot:run
```

Em produção o Hibernate usa `ddl-auto: validate` e o schema é aplicado por migrações Flyway (`src/main/resources/db/migration`).

### Docker

```bash
docker build -t monetiza .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host:5432/monetiza \
  -e DB_USERNAME=monetiza \
  -e DB_PASSWORD=segredo \
  -e JWT_SECRET='um-segredo-forte-com-no-minimo-32-bytes' \
  monetiza
```

## Perfis

| Perfil | Banco           | Schema                        | Flyway | H2 console |
| ------ | --------------- | ----------------------------- | ------ | ---------- |
| `dev`  | H2 em memória   | `create-drop`                 | off    | habilitado |
| `prod` | PostgreSQL      | `validate` + migrações Flyway | on     | desabilitado |

## Build e testes

```bash
./mvnw clean package     # compila e empacota (gera target/monetiza.jar)
./mvnw test              # executa os testes (115 testes)
```

Os testes cobrem as regras financeiras (depósito, saque, tokens, estorno), validação de CPF/CNPJ, os endpoints de movimentação, o tratamento padronizado de erros, o fluxo web de cadastro PF/PJ (autenticação, validação, duplicidade e preservação dos dados no formulário) e **o inicializador de dados de desenvolvimento (admin, subtipos, benefícios)**.

## Perfis de usuário (Scope PegLev)

| Perfil              | Descrição                          | Cadastro público | Área logada dedicada           |
| ------------------- | ---------------------------------- | ---------------- | ------------------------------ |
| `ADMIN`             | Administrador do sistema           | não              | `/principal` (acesso total)    |
| `DESTINADOR`        | Gera resíduos, agenda coletas      | `/cadastrodestinador` | `/agendamentocoleta`, `/pontuacao`, `/beneficios`, `/subtipos` |
| `COLABORADOR`       | Coleta resíduos na cooperativa     | `/cadastrocolaborador` | `/coletasdisponiveis`         |
| `COOPERADO`         | Representa a cooperativa           | `/cadastrocooperado`   | `/meuscolaboradores`          |

## Autenticação

- `POST /api/auth/register` — cria usuário (por enquanto o cadastro de usuário é feito apenas por requisição/API).
- `POST /api/auth/login` — retorna um JWT (`Bearer`).
- Endpoints `/api/**` exigem `Authorization: Bearer <token>` ou sessão autenticada, exceto os dois acima.
- O formulário web usa `POST /login` e `POST /logout` (sessão HTTP via cookie `JSESSIONID`).
- A página inicial `/` exibe o formulário de login **e links para os três cadastros públicos**. Após autenticar, o usuário é direcionado para `/principal`, que oferece navegação específica por perfil.
- As páginas protegidas exigem login web; sem sessão, o usuário é redirecionado para `/` com aviso.
- O token JWT gerado no Bruno/Postman autentica chamadas de API, mas não autentica os formulários no navegador — para usar as páginas web é necessário fazer login em `/`.
- Erros de validação, CPF/CNPJ inválido ou documento duplicado são exibidos na própria página do formulário com preservação dos valores digitados.

## Endpoints principais

| Recurso              | Endpoints                                                                 |
| -------------------- | ------------------------------------------------------------------------- |
| Autenticação         | `POST /api/auth/register`, `POST /api/auth/login`                          |
| Contas               | `GET/POST /api/conta`, `GET /api/conta/{id}`, `PUT/PATCH /api/conta`, `DELETE /api/conta/{id}`, `GET /api/conta/page` |
| Movimentações        | `GET/POST /api/movimentacao`, `GET /api/movimentacao/{id}`, `GET /api/movimentacao/conta/{id}`, `DELETE /api/movimentacao/{id}` |
| Pessoas físicas      | `GET/POST /api/pessoaFisica`, `GET /api/pessoaFisica/{id}`, `PUT/PATCH /api/pessoaFisica`, `DELETE /api/pessoaFisica/{id}` |
| Pessoas jurídicas    | `GET/POST /api/pessoaJuridica`, `GET /api/pessoaJuridica/{id}`, `PUT/PATCH /api/pessoaJuridica`, `DELETE /api/pessoaJuridica/{id}` |
| Tokens               | `GET /api/token`, `GET /api/token/{id}`, `GET /api/token/conta/{id}`      |

### Páginas Web (Thymeleaf) — Scope PegLev

| Rota                            | Perfil necessário   | Descrição                                                      |
| ------------------------------- | ------------------- | -------------------------------------------------------------- |
| `/`                             | público             | Login + links para cadastros públicos                          |
| `/cadastrodestinador`           | público             | Cadastro de Destinador (nome, e-mail, senha, CPF, endereço)    |
| `/cadastrocolaborador`          | público             | Cadastro de Colaborador (nome, e-mail, senha, CPF, cooperativa)|
| `/cadastrocooperado`            | público             | Cadastro de Cooperado/Cooperativa (nome, e-mail, senha, CNPJ, endereço) |
| `/principal`                    | autenticado         | Página inicial pós-login, com cards por perfil                 |
| `/perfil`                       | autenticado         | Dados do usuário logado                                        |
| `/agendamentocoleta`            | DESTINADOR          | Agendar nova coleta + listar agendamentos                      |
| `/pontuacao`                    | DESTINADOR          | Ver pontos/tokens, trocar pontos por tokens (10 kg = 1 token)  |
| `/beneficios`                   | DESTINADOR          | Listar benefícios ativos e resgatar com tokens                 |
| `/subtipos`                     | DESTINADOR          | Ver subtipos padrão + criar subtipos personalizados            |
| `/coletasdisponiveis`           | COLABORADOR         | Ver coletas pendentes da cooperativa e concluir com peso (kg)  |
| `/meuscolaboradores`            | COOPERADO           | Listar colaboradores da cooperativa                            |
| `/cadastroclientepf`            | autenticado         | Cadastro legado de Pessoa Física (PF)                          |
| `/cadastroclientepj`            | autenticado         | Cadastro legado de Pessoa Jurídica (PJ)                        |
| `/cadastrocolabora`             | ADMIN               | Cadastro legado de Cooperativa                                 |
| `/feed`, `/buscar`, `/cadastrarcoleta` | autenticado  | Páginas legadas                                                |

### Regras de negócio — Scope PegLev

- **Pontuação**: 1 kg coletado = 1 ponto (acumulado no destinador ao concluir a coleta).
- **Tokens**: 10 pontos = 1 token (conversão explícita via botão "Trocar Pontos por Tokens" em `/pontuacao`).
- **Benefícios**: Resgatados gastando tokens (ex.: descontos em lojas parceiras).
- **Subtipos**: Cada destinador vê os subtipos padrão do sistema + seus próprios subtipos personalizados por categoria (Seco, Úmido, Eletrônico).
- **Coleta**: O colaborador da cooperativa conclui a coleta informando o peso (kg); o sistema credita pontos ao destinador.
- **Tokens financeiros (existentes)**: A regra `R$ 5,00 = 1 token` em `ContaService` permanece inalterada; a nova regra `10 kg = 1 token` aplica-se apenas ao domínio de Destinador.

### Formato de erro

Todos os erros da API retornam JSON padronizado, sem stack trace:

```json
{
  "timestamp": "2026-12-16T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados de entrada inválidos",
  "path": "/api/movimentacao",
  "validationErrors": ["O tipo de coleta é obrigatório"]
}
```

Códigos usados: `400` (dados inválidos), `401` (não autenticado), `404` (não encontrado), `405` (método não permitido), `409` (conflito), `415` (mídia não suportada) e `500` (erro interno genérico).