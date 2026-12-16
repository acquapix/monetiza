# Plano de correção — Monetiza

Checklist gerado a partir da revisão do sistema. Cada item foi pensado para ser corrigido e validado **um de cada vez**, na ordem abaixo (do mais crítico para o menos crítico).

Legenda: `[ ]` pendente · `[x]` concluído

---

## Fase 1 — Críticas (integridade financeira e segurança)

### 1.1 Transações nos fluxos financeiros
- [x] Adicionar `@Transactional` em `MovimentacaoService`/`ContaService`/controllers onde há mais de uma escrita (criar movimentação + atualizar saldo + criar tokens).
- [x] Garantir que `MovimentacaoController.post` e `PageController.cadastrarcoleta` executem tudo na mesma transação.
- [x] Garantir que `ContaService.depositar` salve saldo e tokens atomicamente.
- **Critério de aceite:** um `POST /api/movimentacao` que falhe (ex.: sem `tipoColeta`) **não** altera o saldo da conta.

### 1.2 Validação de valores e saldo
- [x] Trocar `double`/`Double` por `BigDecimal` em `Conta.saldo` e `Movimentacao.valor` (ou, no mínimo, validar e usar aritmética segura).
- [x] Rejeitar `valor <= 0` em depósito e saque (400).
- [x] Impedir saque maior que o saldo disponível (400/422), mantendo saldo nunca negativo.
- [x] Adicionar `spring-boot-starter-validation` e validações nos DTOs/models/controllers.
- **Critério de aceite:** não é possível criar conta com saldo negativo via movimentação, nem sacar mais do que existe, nem enviar valor zero/negativo.

### 1.3 Regra de tokens consistente
- [x] Definir a regra de negócio dos tokens: quando são gerados, quando são removidos/consumidos.
- [x] Fazer `sacar()` ajustar/remover tokens conforme a regra definida.
- [x] Impedir que `POST/PUT/PATCH /api/conta` alterem `saldo` diretamente (ou ajustar tokens de forma coerente).
- [x] Expor endpoint para consultar tokens da conta (`TokenController`/`TokenService`/`TokenRepository.findByConta...`).
- **Critério de aceite:** saldo e quantidade de tokens são sempre coerentes em depósito, saque, criação/edição de conta e exclusão de movimentação.

> Regra adotada: 1 token por cada R$ 5 inteiros de saldo (`floor(saldo / 5)`). Depósitos criam os tokens faltantes e saques removem os excedentes; criação de conta exige saldo inicial zero e edição de conta não pode alterar o saldo. A coerência na exclusão de movimentação será concluída no item 1.4.

### 1.4 Exclusões sem quebrar consistência
- [x] `DELETE /api/movimentacao/{id}`: estornar saldo (e tokens) ou bloquear exclusão de movimentações já contabilizadas.
- [x] `DELETE /api/conta/{id}`: retornar `409 Conflict` (ou bloquear) quando houver movimentações/clientes vinculados, em vez de 500.
- [x] Revisar `Cliente.conta` com `CascadeType.REMOVE` (evitar apagar conta com histórico financeiro).
- **Critério de aceite:** nenhuma exclusão deixa saldo/tokens/movimentações divergentes nem retorna 500 por FK.

### 1.5 Autenticação e autorização
- [x] Decidir o modelo de autenticação (ex.: Spring Security + JWT) ou remover a configuração prometida.
- [x] Implementar login real e proteger endpoints de escrita/exclusão.
- [x] Remover/implementar `api.security.token.secret`, que hoje é código morto.
- [x] Remover ou conectar o formulário de login estático ao fluxo real.
- **Critério de aceite:** endpoints sensíveis exigem autenticação; nenhuma configuração de segurança fica sem uso.

> Modelo adotado: e-mail/senha com hash BCrypt, JWT HS256 (segredo configurado em `api.security.token.secret`) para a API e sessão HTTP para o formulário web. Endpoints `/api/**` exigem `Authorization: Bearer <token>` ou sessão autenticada, exceto `/api/auth/register` e `/api/auth/login`. A API expõe `/api/auth/register` e `/api/auth/login`; o formulário de login envia `POST /login` e `/logout` encerra a sessão.

### 1.6 PATCH parcial / sem destruir dados
- [x] Implementar atualização parcial real por campo (ou remover `PATCH` e deixar só `PUT`).
- [x] Validar campos obrigatórios antes de salvar no `update`.
- [x] Evitar que `PATCH /api/conta` com apenas `saldo` zere `agencia`/`numero`.
- **Critério de aceite:** PATCH com subconjunto de campos mantém os demais intactos e retorna 200; nunca retorna 500 por campo nulo causado pelo PATCH.

---

## Fase 2 — Altas (regras de negócio e contratos de API)

### 2.1 `tipoColeta` obrigatório e coerente
- [x] Definir se `tipoColeta` é obrigatório em `Movimentacao` (e para quais tipos de movimentação).
- [x] Garantir validação na API (400 se ausente/inválido) em vez de 500 do banco.
- [x] Corrigir `cadastrarcoleta.html` (remover `<option value="">` ou marcar `required`).
- [x] Atualizar `requests/bruno`, `requests/postman` e `response_*` para o contrato real (enum string, sem `descricao`/`contaId` inexistentes).
- **Critério de aceite:** requisição sem `tipoColeta` retorna 400 explicativo; todas as collections batem com o modelo atual.

> Regra adotada: `tipoColeta` (`SECO`, `UMIDO` ou `ELETROELETRONICO`) é obrigatório para qualquer movimentação (`ENTRADA` ou `SAIDA`), assim como `tipo`. Valores ausentes ou inválidos retornam `400 Bad Request`. No formulário web, o campo `tipoColeta` é obrigatório e sem opção vazia, e o `tipo` é enviado como `ENTRADA` via campo oculto.

### 2.2 Resposta correta no POST de movimentação
- [x] Retornar a movimentação persistida com a `conta` completa/atualizada (ou DTO de resposta definido).
- [x] Retornar `201 Created` com header `Location` (padronizar com Conta/PF/PJ).
- **Critério de aceite:** resposta do POST contém `conta.agencia`, `conta.numero` e `conta.saldo` coerentes com o banco.

### 2.3 Fluxo de cadastro PF x PJ consistente
- [x] Definir se todo cliente precisa de conta; se sim, criar conta padrão/obrigatória em ambos os fluxos.
- [x] Alinhar formulário PF com o de PJ (campos de conta) ou criar conta automaticamente.
- [x] Validar CPF/CNPJ (formato, tamanho, dígito) e unicidade no banco/serviço.
- **Critério de aceite:** PF e PJ cadastrados por qualquer via sempre têm conta válida e não é possível duplicar CPF/CNPJ.

> Regra adotada: todo cliente (PF ou PJ) tem exatamente uma conta, criada automaticamente com agência `0001`, número aleatório e saldo zero quando não informada; quando informada, `agencia`/`numero` precisam ser válidos e o saldo inicial deve ser zero. Formulários web de PF e PJ expõem os mesmos campos de conta. CPF/CNPJ são normalizados para 14/11 dígitos (aceitando ou não máscara), validados pelos dígitos verificadores (`400` se inválidos) e únicos (`409` se duplicados) em criação, atualização e PATCH.

### 2.4 Corrigir `PageController` e `/buscar`
- [x] Tratar `findById(...).get()` com `orElseThrow`/404 ou redirect com mensagem.
- [x] Validar existência de conta da cooperativa antes de renderizar `resultados.html` (evitar 500 em `${cooperativa.conta.saldo}`).
- [x] Validar `cooperativaId` e `tipoColeta` em `/cadastrarcoleta` (GET e POST).
- [x] Preencher `data` da movimentação em `/cadastrarcoleta`.
- [x] Corrigir `/cadastrocolabora` (template e model incompatíveis).
- **Critério de aceite:** buscar, abrir cadastro de coleta e cadastrar coleta com dados válidos/inválidos retornam respostas coerentes (200/400/404) e nunca 500 por `Optional.get()` ou `conta` nula.

> Regra adotada: `PageController` não usa mais `Optional.get()`; cooperativa inexistente ou sem conta retorna `404`, parâmetros ausentes/inválidos retornam `400` e `/buscar` ignora resultados sem conta (além de usar navegação segura no template). `/cadastrarcoleta` aceita `tipoColeta` opcional no GET (padrão `SECO`), valida o formulário no POST, grava `data` com o instante do cadastro e redireciona `302` para `/feed`. `/cadastrocolabora` agora lista as cooperativas cadastradas usando o model `colaboradores`.

### 2.5 Alinhar `MovimentacaoController` com `IController`
- [x] Remover `put`/`patch` não mapeados ou implementá-los corretamente.
- [x] Padronizar status e headers HTTP com os demais controllers.
- [x] Trocar `Integer id` por `Long id` em `listarMovimentacaoDaConta` (controller, service e repository).
- [x] Adicionar anotações Swagger nos endpoints de movimentação.
- **Critério de aceite:** contrato do controller consistente com a interface e com os demais recursos.

> Regra adotada: `IController.put/patch` agora têm implementação padrão retornando `405 Method Not Allowed`, e `MovimentacaoController` não expõe mais métodos mortos de edição (movimentações são imutáveis; correção se dá por exclusão com estorno). O endpoint `/api/movimentacao/conta/{id}` usa `Long` em controller, service e repository.

### 2.6 Resolver modelagem duplicada/órfã
- [x] Decidir o destino de `PessoaColaboradora` (remover ou implementar repository/service/controller/uso).
- [x] Avaliar campos de `Movimentacao` (descrição, cliente/cooperativa) frente ao domínio real.
- [x] Atualizar DDL/entidades conforme decisão.
- **Critério de aceite:** nenhuma entidade duplicada/órfã e o modelo representa o domínio documentado.

> Decisão: `PessoaColaboradora` era duplicata órfã de `PessoaFisica` (mesmos campos `cpf`/`profissao`, sem repository/service/controller/uso) e foi removida; com isso a tabela `tb_pessoa_colaboradora` deixou de ser mapeada/gerada pelo Hibernate. `Movimentacao` não possui campos de descrição nem vínculo direto com cliente/cooperativa — o vínculo é feito por `conta`, que pertence ao `Cliente` (PF/PJ) — e ficou mantida com `valor`, `tipo`, `tipoColeta`, `conta` e `data`. Não há arquivos DDL versionados no repositório; o schema é gerado a partir das entidades JPA.

---

## Fase 3 — Médias (build, configuração, documentação e front-end)

### 3.1 Restaurar ou remover o Maven Wrapper
- [x] Gerar/versionar `.mvn/wrapper/maven-wrapper.properties` e o wrapper (ou remover `mvnw`/`mvnw.cmd`).
- [x] Ajustar `.gitignore` para não ignorar arquivos que precisam ser versionados.
- **Critério de aceite:** `./mvnw` funciona em ambiente limpo.

> Decisão: wrapper restaurado com `mvnw`/`mvnw.cmd` (modo executável em `mvnw`), `.mvn/wrapper/maven-wrapper.jar` (3.1.0) e `.mvn/wrapper/maven-wrapper.properties` apontando para Maven `3.9.9`. `.gitignore` mantém explícitas as exceções para versionar os arquivos do wrapper.

### 3.2 Perfis e configuração de ambiente
- [x] Remover `spring.profiles.active: dev` fixo de `application.yaml` (definir perfil via ambiente; padrão `dev` via `spring.profiles.default`).
- [x] Garantir que o `Dockerfile` suba com perfil `prod` (via `ENV SPRING_PROFILES_ACTIVE=prod`).
- [x] Remover H2 do artefato de produção; desabilitar console H2 / `web-allow-others` fora de dev.
- [x] Corrigir `generate-ddl: false` em dev (removido; usa `ddl-auto: create-drop`).
- [x] Padronizar `driver-class-name` em kebab-case.
- [x] Em produção: remover `ddl-auto: update` e adotar migrações (Flyway); remover default fraco de `JWT_SECRET` (obrigatório via env).
- [x] Remover dependência `mysql-connector-j` não usada; ajustar escopo de `devtools` (runtime, optional, perfil dev).
- [x] Adicionar Flyway + migração `V1__init.sql`; management mantido, actuator pode ser adicionado em 3.3.
- **Critério de aceite:** build de produção sobe sem H2, sem perfil dev implícito, sem segredo default e com configuração efetiva.

> Decisão: `spring.profiles.default: dev` em `application.yaml` garante fallback. Dev usa H2 (memória), `ddl-auto: create-drop`, Flyway desligado, H2 console habilitado (sem `web-allow-others`). Prod exige `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` via env; usa PostgreSQL driver, `ddl-auto: validate`, Flyway habilitado, sem H2. Maven profiles: `dev` (default) inclui H2; `prod` exclui H2. Dockerfile compila com `-Pprod` e define `SPRING_PROFILES_ACTIVE=prod`. Smoke test dev: API funcional (register, PF, PJ, movimentação, busca, H2 console).

### 3.3 Testes e tratamento de erros
- [ ] Criar `src/test` com testes de service/controller para regras financeiras (depósito, saque, tokens, transações).
- [ ] Adicionar `@RestControllerAdvice` com respostas padronizadas e sem stack trace.
- [ ] Documentar no README como executar, perfis e variáveis de ambiente.
- **Critério de aceite:** `mvn test` executa testes; erros retornam JSON limpo (400/404/409/422/500) sem trace.

### 3.4 Limpar templates, links e assets
- [ ] Remover templates órfãos ou conectá-los a endpoints.
- [ ] Corrigir rotas inexistentes (`/cadastro`, `/cadastrocliente`, `/bonificar`, `/registrodaColeta`, `/movimentacao`).
- [ ] Corrigir HTML inválido (`feed.html`, `perfil.html`, `index.html`, `principal.html`, `perfilpf.html`, `resultados.html`).
- [ ] Remover blocos copiados em `cadastrarcoleta.html`/`cadastrocolabora.html` que usam `${entrada}`, `${coleta}`, `${cliente}`.
- [ ] Adicionar assets faltantes (`favicon.png`, `styles.css`, `/images/perfil.jpg`, `/images/profile.jpg`) ou corrigir referências.
- [ ] Tornar `perfilusuario.html` dinâmico ou removê-lo.
- **Critério de aceite:** todas as páginas acessíveis renderizam sem erro, sem links/recursos 404 e com HTML válido.

### 3.5 Remover resíduos de React Native do classpath
- [ ] Remover `src/main/resources/{meuperfil,classecoleta,cadastrauser,cadastrapf,cadastracnpj}`.
- **Critério de aceite:** nenhum projeto React Native no JAR/recursos do backend.

### 3.6 Atualizar collections, Swagger e documentos
- [ ] Corrigir nomes/URLs em `requests/bruno` (`criar pessoaFisica.bru`, `listar pessoas fisicas.bru`, `token.bru`).
- [ ] Atualizar Postman e remover/mover `response_*` desatualizados.
- [ ] Ajustar `SwaggerConfig` (nome Monetiza, descrições corretas, tags sem erro).
- [ ] Revisar anotações `@ApiResponse` (ex.: DELETE retorna 204, não 200).
- **Critério de aceite:** coleções executam sem 404/400 inesperado e Swagger reflete a API real.

---

## Fase 4 — Baixas / code smells

### 4.1 `AbstractEntity` e generics
- [ ] Corrigir `equals`/`hashCode` (ex.: `instanceof`, usar `Objects.hash(id)`).
- [ ] Ajustar assinaturas de `IController<T>` para evitar `ResponseEntity<?>` genérico demais.
- [ ] Remover imports/casts/comentários mortos (`MovimentacaoService`, controllers).
- **Critério de aceite:** código compila sem warnings relevantes e sem código morto identificado na revisão.
