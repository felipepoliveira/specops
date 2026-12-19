---
name: specops-update-openapi
description: >
  Cria ou atualiza a documentação OpenAPI da API do SpecOps. Mapeia um ou mais controllers de api/ para o projeto
  TypeSpec em openapi/ e gera o build (openapi.yaml, openapi.json e HTML). Documenta apenas endpoints que implementam
  uma ETF. Use quando o usuário pedir para gerar, atualizar ou conferir a documentação da API, o OpenAPI/Swagger ou o
  TypeSpec, ou para documentar um controller ou endpoint.
argument-hint: "[controllers, arquivos ou diretórios — vazio = todos os controllers]"
---

# Atualização do OpenAPI a partir dos controllers

Escopo pedido pelo usuário: `$ARGUMENTS` (vazio = todos os controllers de `api/`).

O código Kotlin é a fonte de verdade do contrato. Esta skill **só altera `openapi/`**: nunca edite `api/`, `core/` ou
`docs/` para fazer a documentação fechar. Divergências vão para o relatório final.

## Regra de elegibilidade

Só documente endpoints que implementam uma ETF. O script aplica a regra; não decida por conta própria:

1. O KDoc do endpoint contém `Endpoint for specification #<RFID>`
2. O RFID é de uma **ETF** de `docs/specs.md` (ETS não conta)
3. Existe um `Service for specification #<RFID>` em `core/`

Endpoints ignorados não entram no TypeSpec, nem comentados. Se o usuário pedir um deles, explique o que falta em vez de
contornar a regra.

## Projeto `openapi/`

| Caminho | Conteúdo |
|---|---|
| `src/main.tsp` | Serviço, servidor, autenticação padrão, `@tagMetadata` e um import por feature |
| `src/common/` | `auth`, `errors`, `pagination` e tipos usados por mais de uma feature (`types`) |
| `src/features/<feature>/main.tsp` | Imports da feature |
| `src/features/<feature>/models.tsp` | DTOs, view models, enums e parâmetros da feature |
| `src/features/<feature>/<nome-do-controller>.tsp` | Uma `interface` por classe de controller |
| `dist/` | Build gerado (ignorado pelo git). Nunca edite à mão |

`<feature>` é o nome do pacote em `api/.../features/`. Use `src/features/organization/` como referência de estilo.

## Passos

### 1. Mapear

```bash
python .claude/skills/specops-update-openapi/scripts/openapi_endpoints.py list [controller ...]
```

### 2. Ler o contrato de cada endpoint elegível

- **Controller**: rota, parâmetros, corpo e tipo retornado. Parâmetros lidos de `HttpServletRequest` (paginação, filtros)
  não aparecem na assinatura: siga as funções auxiliares.
- **DTOs e view models**: campos, nulabilidade e annotations de `jakarta.validation`.
- **Service chamado**: o bloco `@throws BusinessRuleException` do KDoc define os erros.
- **`config/SecurityConfiguration.kt`**: define se a rota é pública.
- **ETF em `docs/specs.md`**: título para o `@summary`, Objetivo para a descrição.

### 3. Escrever o TypeSpec

Nomes:
- `interface` = nome da classe do controller e operação = nome da função. O `operationId` fica `Controller_funcao`, e o
  `check` depende disso.
- Models mantêm o nome do Kotlin. Tudo fica no namespace `SpecOps.Api`, então prefixe nomes repetidos entre features
  com a entidade (ex.: `OrderField` → `OrganizationOrderField`).
- Toda operação tem `@summary` e `@extension("x-specops-rfid", "<RFID>")`. Toda `interface` tem `@tag`, e cada tag nova
  ganha um `@tagMetadata` em `src/main.tsp`.

Tipos:

| Kotlin | TypeSpec |
|---|---|
| `UUID` | `uuid` (de `common/types.tsp`) |
| `Instant` | `utcDateTime` |
| `Int` / `Long` | `int32` / `int64` |
| `Set<T>` / `Collection<T>` | `T[]` |
| `T?` em DTO | `campo?: T \| null` |
| `T?` em view model | `campo: T \| null` (a chave sempre é serializada) |
| `@Email` | `@format("email")` |
| `@Size(min, max)` | `@minLength` / `@maxLength` |
| `@NotBlank` sem `@Size` | `@minLength(1)` |
| `@Pattern` | `@pattern` |
| Função que retorna `Unit` | `EmptyResponse` (HTTP 200 com corpo `{}`, não 204) |

Erros (use os models de `common/errors.tsp`):

| Origem | Model |
|---|---|
| Corpo, parâmetro de rota tipado ou `@RequestParam` obrigatório | `BadRequestError` |
| Rota autenticada, ou `INVALID_CREDENTIALS` | `UnauthorizedError` |
| `FORBIDDEN` e/ou `CONFLICT` (ambos são HTTP 403) | `ForbiddenError<"FORBIDDEN" \| "CONFLICT">`, só com os códigos possíveis |
| `NOT_FOUND` | `NotFoundError` |
| `DATA_VALIDATION_RULES` | `ValidationError` |
| Sempre | `InternalServerError` |

Se `config/ExceptionHandler.kt` mudar, atualize `common/errors.tsp` primeiro.

Autenticação: o padrão do serviço é exigir o token. Em rotas públicas use `@useAuth(NoAuth)`. `POST /api/auth/refresh` é
liberada no filtro, mas espera o *refresh token* em `Authorization: Bearer`: crie em `common/auth.tsp` um esquema
próprio (`model RefreshTokenAuth is BearerAuth;`) e use-o nela.

Textos em português. Documente o comportamento real quando ele não for óbvio (ex.: valores desconhecidos ignorados).

Ao atualizar um controller já mapeado, altere só o que mudou e **remova** operações que deixaram de existir ou de ser
elegíveis, junto com os models que ficaram sem uso.

### 4. Gerar e validar

```bash
cd openapi
npm ci          # só se node_modules/ não existir ou o package-lock.json tiver mudado
npm run build   # compila, roda o lint e gera o HTML em dist/
```

Depois, na raiz do repositório:

```bash
python .claude/skills/specops-update-openapi/scripts/openapi_endpoints.py check [controller ...]
```

Só termine com o build sem erros nem avisos de lint e o `check` sem divergências no escopo. O `check` valida rotas,
RFIDs e `operationId`, **não** campos e erros: releia cada model contra o Kotlin antes de concluir. Não desligue regras
do `redocly.yaml` para passar.

`npm run format` formata os `.tsp`, mas quebra no Node 23.0 (bug do `glob`). Use Node 22 LTS ou 24+.

### 5. Relatar

- Operações adicionadas, alteradas e removidas (método, rota, ETF)
- Endpoints ignorados e o motivo de cada um
- Divergências entre código e ETF, com `arquivo:linha`. Ofereça encaminhar ao `code-fixer`, seguindo o `AGENTS.md`
- Caminho do HTML gerado: `openapi/dist/index.html`
