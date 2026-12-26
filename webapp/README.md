# SpecOps — Webapp

Aplicação web do SpecOps, em React 19 + TypeScript + Vite, com componentes [shadcn/ui](https://ui.shadcn.com)
(sobre Base UI) e Tailwind CSS 4. Consome a API REST do backend, que fica no repositório irmão `../backend`.

## Pré-requisitos

- **Node.js 20.19+ ou 22.12+** (exigência do Vite), com o `npm` que acompanha a instalação.
- Backend rodando em `http://localhost:8080` (ver o README do backend) para as telas que chamam a API.

## Rodar em desenvolvimento

```bash
npm ci          # instala as dependências exatas do package-lock.json
npm run dev     # sobe em http://localhost:3000
```

O dev server usa sempre a porta **3000**, que é o `web-app-url` do backend: os links dos e-mails (confirmação de
cadastro, troca de senha) apontam para ela. Se a porta estiver ocupada, o Vite falha em vez de trocar de porta.

Requisições para `/api` são encaminhadas pelo Vite ao backend, porque o backend não tem CORS.

### Variáveis de ambiente

Copie `.env.example` para `.env.local` (ignorado pelo git) se precisar mudar os padrões:

| Variável | Padrão | Uso |
|---|---|---|
| `VITE_API_PROXY_TARGET` | `http://localhost:8080` | Backend para onde o `npm run dev` encaminha `/api` |
| `VITE_API_BASE_URL` | vazio (mesma origem) | Origem da API no build. Se for outro domínio, o backend precisa de CORS |

## Scripts

| Comando | O que faz |
|---|---|
| `npm run dev` | Dev server com hot reload |
| `npm run build` | Typecheck (`tsc -b`) e build de produção em `dist/` |
| `npm run preview` | Serve o build de `dist/` localmente |
| `npm run typecheck` | Checagem de tipos |
| `npm run lint` | ESLint |
| `npm run format` | Prettier em todos os `.ts`/`.tsx` |

Ainda não há testes automatizados. Toda alteração deve passar em `typecheck`, `lint` e `build`.

## Estrutura

```
src/
├── App.tsx          Roteador principal: declara todas as rotas
├── main.tsx         Ponto de entrada e providers globais
├── pages/<rota>/    page.tsx de cada rota (ex.: /login → pages/login/page.tsx)
├── components/      Componentes da aplicação
│   └── ui/          Componentes shadcn
├── hooks/use-<entidade>.ts  Estado do servidor por entidade (TanStack Query)
└── lib/api/         Cliente da API: um arquivo por entidade, com funções e esquemas zod
```

Detalhes em [docs/architecture.md](docs/architecture.md).

### Rotas

| Rota | Tela |
|---|---|
| `/login` | Login com e-mail e senha |
| `/create-account` | Cadastro: envio do e-mail de confirmação e, com `?token=`, criação da conta |
| `/organization-invite` | Aceite de convite para organização (link do e-mail, `?id=&token=`) |
| `/` | Redireciona para `/organizations` |
| `/organizations` | Organizações do usuário (dono / membro) e criação de organização |
| `/organizations/:organizationUuid/members` | Membros da organização: listagem e remoção |
| `/organizations/:organizationUuid/member-invites` | Convites da organização: listagem, envio e exclusão |
| `/organizations/:organizationUuid/member-invites/:inviteUuid` | Detalhe de um convite |

As rotas autenticadas redirecionam para `/login` sem sessão.

### Adicionar componentes shadcn

```bash
npx shadcn@latest add <componente>
```

Os componentes vão para `src/components/ui/`. Use-os com `import { Button } from "@/components/ui/button"`.

## Agentes e skills (Claude Code)

O projeto tem uma estrutura de agentes para o [Claude Code](https://claude.com/claude-code), no mesmo formato do
backend:

| Arquivo | Conteúdo |
|---|---|
| [CLAUDE.md](CLAUDE.md) | Importa o `AGENTS.md` (`@AGENTS.md`) para o Claude Code carregá-lo automaticamente em toda sessão |
| [AGENTS.md](AGENTS.md) | Índice dos agentes e skills e o fluxo de orquestração entre eles (inclusive handoffs para o backend) |
| [docs/architecture.md](docs/architecture.md) | Arquitetura e padrões de código: a referência que os agentes seguem |
| [docs/agents.md](docs/agents.md) | Regras de comportamento dos agentes |
| `.claude/agents/` | Definição dos subagentes |
| `.claude/skills/` | Skills do projeto (nenhuma ainda) |

### Agentes

| Agente | Quando usar |
|---|---|
| `webapp-code-fixer` | Bug, erro de build/typecheck/lint, tela com comportamento errado ou integração com a API divergente do contrato. Diagnostica a causa raiz, corrige, valida e, se o problema for no backend, gera um prompt de handoff para os agentes do backend |

Os agentes do webapp têm o prefixo `webapp-` para não conflitar com os do backend quando os dois repositórios estão
abertos na mesma sessão. Nenhum agente do webapp edita o backend nem instala dependências sem autorização.

Ao mudar uma convenção do projeto, atualize `docs/architecture.md`: é de lá que os agentes leem as regras.
