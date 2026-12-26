# Arquitetura do Webapp

Aplicação web do SpecOps: React 19 + TypeScript + Vite, com componentes shadcn/ui (Base UI) e Tailwind CSS 4. Consome
a API REST do backend, que é um repositório irmão (`../backend`).

## Fontes de verdade externas (backend)

O webapp não define regras de negócio: ele espelha o backend. Em caso de conflito vale o backend.

| O quê | Onde | Uso |
|---|---|---|
| Contrato HTTP | `../backend/openapi/src/**/*.tsp` (fonte) e `../backend/openapi/dist/openapi.yaml` (gerado) | Rotas, DTOs, view models, códigos de erro |
| Especificações (ETF/ETS) | `../backend/docs/specs.md` | Regras de negócio, fluxos alternativos e mensagens. Arquivo grande: busque pelo RFID (`#XXXXXXXX`) |
| Regras não documentadas no OpenAPI | Código Kotlin em `../backend/core` e `../backend/api` | Ex.: regra de senha (`PasswordSafetyProvider.isSafe`), links dos e-mails (`*Mail.kt`) |

Cada operação do OpenAPI tem o RFID da ETF em `x-specops-rfid`. O código do webapp que implementa uma ETF cita o RFID
em comentário (ex.: `// ETF 6358B316 — Login ...`).

## Estrutura de diretórios

```
src/
├── App.tsx              Roteador principal: declara TODAS as rotas
├── main.tsx             Ponto de entrada: providers globais (TanStack Query, tema, toaster) e <App />
├── vite-env.d.ts        Tipagem das variáveis VITE_*
├── pages/               Uma pasta por rota, com page.tsx (e layout.tsx opcional)
├── components/          Componentes da aplicação
│   ├── app-layout.tsx   Moldura das telas logadas (cabeçalho, Sair) e PageHeader
│   ├── auth-layout.tsx  Moldura das telas públicas (login, cadastro, convite)
│   ├── data-table.tsx   Peças de listagem: busca, coluna ordenável, paginação, estados
│   ├── confirm-dialog.tsx  Confirmação de ação destrutiva
│   └── ui/              Componentes shadcn: gerados pelo CLI, não editar à mão sem motivo
├── hooks/
│   ├── use-<entidade>.ts   Estado do servidor por entidade (TanStack Query)
│   └── use-<nome>.ts       Demais hooks (useSession, useListParams, useDebouncedValue)
└── lib/
    ├── api/             Cliente da API (ver abaixo)
    ├── query-client.ts  QueryClient e suas opções padrão
    ├── form-errors.ts   Tradução de erros da API para formulários
    ├── format.ts        Formatação de datas (pt-BR)
    └── utils.ts         Utilitário cn() do shadcn
```

Nomes de arquivo em `kebab-case`. Use sempre o alias `@/` para importar de `src/`.

## Rotas e páginas

- **Todas as rotas são declaradas em `src/App.tsx`** (`<BrowserRouter>` + `<Routes>` do `react-router`). O `App` é o
  roteador principal; não há geração automática de rotas.
- A pasta da página espelha a rota, por organização: a rota `/<rota>` tem sua página em `src/pages/<rota>/page.tsx`.
  Parâmetros de rota viram pastas entre colchetes: `:organizationUuid` → `src/pages/organizations/[organizationUuid]/`.
  Subcomponentes usados só por uma página podem ficar no mesmo `page.tsx` ou na mesma pasta.
- Um `layout.tsx` na pasta da rota é a moldura das sub-rotas (renderiza `<Outlet />`) e entra no `App.tsx` como rota
  pai. Ex.: `organizations/[organizationUuid]/layout.tsx` mostra o nome da organização e as abas Membros / Convites.
- Páginas e layouts exportam o componente com `export default`.
- Rotas autenticadas ficam aninhadas na rota pai `<RequireAuth><AppLayout /></RequireAuth>` do `App.tsx`. O
  `RequireAuth` (`components/require-auth.tsx`) redireciona para `/login?redirect=<rota atual>`. Use `safeRedirect()` ao
  ler o parâmetro `redirect`, para aceitar só caminhos internos.
- Rotas públicas (login, cadastro) e de link de e-mail ficam fora do `AppLayout`. A `/organization-invite` trata sozinha
  os estados logado e não logado.
- `/` redireciona para `/organizations`.
- Endereços desconhecidos caem no `NotFound` (`<Route path="*">`).

### Rotas definidas pelo backend

Os e-mails do backend apontam para `{web-app-url}/<rota>`. Essas rotas **não podem ser renomeadas** no webapp sem
mudar o backend:

| Rota | Origem no backend | Status |
|---|---|---|
| `/create-account?token=` | `UserAccountMail.kt` (e-mail de confirmação, ETF F8358859) | Implementada |
| `/password-reset?token=` | `UserAccountMail.kt` (e-mail de troca de senha, ETF 0EA0C547) | Pendente |
| `/organization-invite?id=&token=` | `OrganizationMemberInviteMail.kt` (convite, ETF B8BA4312) | Implementada |

### Rotas atuais

| Rota | Página | ETFs |
|---|---|---|
| `/login` | `pages/login/page.tsx` | 6358B316 |
| `/create-account` | `pages/create-account/page.tsx` | F8358859, 0A59BC1A |
| `/organization-invite` | `pages/organization-invite/page.tsx` | B8BA4312 |
| `/` | redireciona para `/organizations` | |
| `/organizations` | `pages/organizations/page.tsx` | 6B76B398, 95634EE1 |
| `/organizations/:organizationUuid` | `layout.tsx`; redireciona para `members` | |
| `/organizations/:organizationUuid/members` | `.../members/page.tsx` | EAA7FDE0, F6AB3509 |
| `/organizations/:organizationUuid/member-invites` | `.../member-invites/page.tsx` | C1195FB5, C1AD27E6, 8290984E |
| `/organizations/:organizationUuid/member-invites/:inviteUuid` | `.../member-invites/[inviteUuid]/page.tsx` | C1195FB5, 8290984E |

### Lacunas conhecidas do backend

- Não há endpoint para buscar uma organização pelo uuid. O `layout.tsx` da organização usa `useCachedOrganization`
  (cache da listagem): acessando direto pela URL, mostra "Organização" sem nome nem dono.
- O membro não sabe qual linha da listagem é ele mesmo (o `uuid` do membro difere do `userId` da sessão), então a opção
  de remover aparece para todos; remover a si mesmo volta 403.
- O convidado não consegue ver os dados do convite (ver um convite exige ser dono ou gestor).

## Cliente da API (`src/lib/api/`)

| Arquivo | Responsabilidade |
|---|---|
| `types.ts` | DTOs, view models e enums espelhados do TypeSpec. Enums como objeto `as const` + tipo de mesmo nome |
| `errors.ts` | `ApiError` (status, `code` de `X-Error-Code`, `reason` de `X-Error-Reason`, `details` do 422) e `NetworkError` |
| `http.ts` | `request<T>()`: monta a URL, envia JSON, injeta `Authorization: Bearer` e renova a sessão |
| `token-storage.ts` | Sessão (tokens) no `localStorage`, `subscribeSession` e leitura do `exp` do JWT |
| `<recurso>.ts` | Um arquivo por entidade (feature do backend), reunindo todos os controllers dela: funções dos endpoints e esquemas zod |
| `index.ts` | Barrel: um namespace `<recurso>Api` por arquivo, esquemas, erros e tipos |

Recursos atuais:

| Arquivo | Namespace | Esquemas | Controllers do backend |
|---|---|---|---|
| `auth.ts` | `authApi` | `authSchemas` | `AuthController` |
| `user-accounts.ts` | `userAccountsApi` | `userAccountSchemas` | `UserAccountController` |
| `organizations.ts` | `organizationsApi` | `organizationSchemas` | `OrganizationController`, `MyOrganizationsController` |
| `organization-members.ts` | `organizationMembersApi` | `organizationMemberSchemas` | `OrganizationBasedMembersController`, `OrganizationMemberController` |
| `organization-member-invites.ts` | `organizationMemberInvitesApi` | `organizationMemberInviteSchemas` | `OrganizationBasedMemberInviteController`, `OrganizationMemberInviteController` |

### Arquivo de recurso

Cada `<recurso>.ts` contém:

1. Uma função por endpoint, com JSDoc citando o RFID da ETF e os erros possíveis (status e código).
2. **Um objeto único com todos os esquemas zod da entidade**, chamado `<entidade>Schemas` (ex.: `userAccountSchemas`,
   `authSchemas`), com os campos reutilizáveis e um esquema por DTO de endpoint.
   - Esquemas de DTO usam `satisfies z.ZodType<XxxDTO>` para quebrar o typecheck se divergirem de `types.ts`.
   - Regras espelhadas do backend levam comentário apontando a origem (RFID ou classe Kotlin).
   - Constantes que a UI precisa para exibir regras (ex.: `PASSWORD_RULES`) ficam no mesmo arquivo.
3. Reexporte os esquemas em `index.ts` (`export { xxxSchemas } from "./xxx"`).

Convenções das funções:

- Nome descritivo com a entidade (`createOrganization`, `searchOrganizationMembers`), mesmo dentro do namespace.
- Parâmetros de rota vêm primeiro, com `encodeURIComponent`, seguidos do DTO ou dos filtros.
- Listagens: `search<Entidade>s(params)` devolve a página e `get<Entidade>sPagination(params)` devolve o
  `PaginationCount` (endpoint `/pagination`) com os mesmos filtros. Ambas aceitam `signal` para cancelar.
- Filtros de listagem são `type` (não `interface`), para caberem em `RequestOptions.query`.
- Datas chegam como string ISO 8601 em UTC (`UtcDateTime`, serializada de `Instant`). Converta com `new Date()` só na
  UI.

Formulários derivam dos esquemas de DTO com `.pick()`, `.omit()` e `.extend()` (ex.: campo `confirmPassword` só da UI),
nunca redefinindo regras.

### Autenticação e sessão

- O backend aceita o token no header `Authorization: Bearer` ou no cookie `specops_auth`, mas **não grava o cookie**.
  O webapp usa o header.
- Token de autenticação: 15 minutos. Refresh token: 7 dias, **rotativo**: reutilizar um refresh token já trocado
  **revoga a sessão**.
- Por isso a renovação (`refreshSession`) é única: uma promise compartilhada na aba e um Web Lock
  (`navigator.locks`) entre abas. Quem pega o lock confere se outra aba já renovou antes de chamar o backend. Não chame
  `POST /api/auth/refresh` por fora de `refreshSession`.
- `request()` renova antes da chamada se o token expira em menos de 30 s, e tenta de novo uma vez após um 401.
- Refresh recusado (401) apaga a sessão local; falha de rede mantém a sessão.
- `request()` só renova após um 401 **sem** `X-Error-Code` (o `HttpStatusEntryPoint` do Spring Security, token
  ausente ou expirado). Um 401 com código (ex.: `INVALID_CREDENTIALS` de um token de convite) é recusa de regra de
  negócio e é devolvido direto.
- Use `auth: false` em `request()` para endpoints públicos (`@useAuth(NoAuth)` no TypeSpec).
- O logout hoje é só local: `DELETE /api/auth/logout` existe no backend mas não está documentado no OpenAPI.

## Gestão de estado

- **Sessão**: `useSession()` (`hooks/use-session.ts`) com `useSyncExternalStore` sobre `token-storage`. Reage a login,
  logout, renovação e mudanças em outras abas. Não há Context para a sessão.
  - `getSession()` devolve o mesmo objeto enquanto o conteúdo não muda (exigência do `useSyncExternalStore`). Preserve
    esse cache se alterar o arquivo.
- **Formulários**: `react-hook-form` + `zod` (`@hookform/resolvers/zod`).
- **Estado do servidor**: TanStack Query (`@tanstack/react-query`), configurado em `lib/query-client.ts`:
  - `staleTime` de 30 s, sem refetch ao focar a janela e sem repetir erros 4xx.
  - Ao perder a sessão (logout ou refresh recusado), o cache inteiro é descartado.
  - Um arquivo `hooks/use-<entidade>.ts` por entidade, com:
    - `<entidade>Keys`: fábrica de chaves de cache (`all`, `lists(...)`, `list(..., params)`, `detail(uuid)`).
    - `use<Entidade>s(params)`: listagem paginada. Busca a página e o `/pagination` em paralelo e devolve
      `{ items, pagination }`, com `placeholderData: keepPreviousData` para não piscar ao trocar de página.
    - `use<Ação><Entidade>()`: mutations que invalidam as listagens afetadas no `onSuccess`.
  - Nas telas, chame mutations com `mutateAsync` dentro do `onSubmit` do formulário, para manter o padrão de erros
    abaixo.
  - Chamadas sem cache (login, cadastro, aceite de convite) usam as funções de `lib/api` direto.
- **Estado da listagem na URL**: página, busca e ordenação ficam na query string via `useListParams` (sobrevivem a
  recarregar e voltar). Mudar busca ou ordenação volta à página 1. Defina os padrões (`LIST_DEFAULTS`) fora do
  componente. Se a página ficar vazia (ex.: removeu o último item), a tela volta para a última página válida.

## Formulários e erros

Padrão de uma tela com formulário:

- `<form noValidate onSubmit={form.handleSubmit(onSubmit)}>` com `FieldGroup` > `Field` > `FieldLabel` + `Input` +
  `FieldError`.
- Marque o campo inválido em dois lugares: `data-invalid` no `Field` e `aria-invalid` no controle.
- No `catch` do submit, nesta ordem:
  1. Erros com tratamento específico da tela (`isApiError(error, "CONFLICT")` etc.).
  2. `applyFieldErrors(error, form.setError, [campos])` para os erros por campo do 422.
  3. `form.setError("root", { message: getErrorMessage(error, overrides) })`, exibido num `<Alert variant="destructive">`
     no topo do formulário.
- Mensagens específicas por código vão em `overrides` de `getErrorMessage` (ex.: no login, `NOT_FOUND` vira
  "E-mail ou senha incorretos").
- Feedback após ação concluída: `toast` do `sonner`.
- Textos de interface em português do Brasil.

## Componentes shadcn

- Estilo `base-sera` (ver `components.json`): os componentes usam **Base UI**, não Radix.
  - Botão que renderiza um link: `<Button nativeButton={false} render={<Link to="..." />}>`.
  - `Select`: passe `items` (mapa valor → rótulo) para o `SelectValue` mostrar o rótulo.
- Instalados: alert, alert-dialog, badge, button, card, checkbox, dialog, dropdown-menu, field, input, label,
  pagination, select, separator, skeleton, sonner, table, tabs.
- Diálogos (`Dialog`, `AlertDialog`) são controlados (`open` / `onOpenChange`) e não fecham enquanto a ação está em
  andamento. Para excluir, use `ConfirmDialog` (`components/confirm-dialog.tsx`).
- Item de `DropdownMenu` que navega: `<DropdownMenuItem render={<Link to="..." />}>`.
- **Antes de instalar um componente novo, peça autorização ao usuário.** Instale com
  `npx shadcn@latest add <componente>`.
- Após instalar, confira dependências trazidas pelo CLI. O `sonner.tsx` foi ajustado para usar o `useTheme` de
  `components/theme-provider.tsx` em vez de `next-themes` (que não é usado no projeto); repita o ajuste se o componente
  for reinstalado.
- Prefira compor componentes shadcn a criar componentes visuais do zero. Layouts compartilhados ficam em
  `src/components` (ex.: `AuthLayout` para telas públicas).

## Ambiente de desenvolvimento

- Dev server fixo na porta **3000** (`strictPort`): é o `web-app-url` do backend, para os links dos e-mails funcionarem.
- O Vite faz proxy de `/api` para `VITE_API_PROXY_TARGET` (padrão `http://localhost:8080`), porque o backend não tem
  CORS. `VITE_API_BASE_URL` vazio = mesma origem.
- Em produção cross-origin, o backend precisará de CORS e de `Access-Control-Expose-Headers: X-Error-Code,
  X-Error-Reason`, senão o navegador esconde os códigos de erro.
- Variáveis locais vão em `.env.local` (ignorado pelo git). `.env.example` documenta as variáveis.

## Validação

Não há testes automatizados ainda. Toda alteração deve passar em:

```bash
npm run typecheck   # tsc
npm run lint        # eslint
npm run build       # tsc -b + vite build
```

Rode `npx prettier --write <arquivos>` nos arquivos alterados.
