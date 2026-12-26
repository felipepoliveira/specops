# SpecOps — Webapp

Aplicação web em React 19 + TypeScript + Vite + shadcn/ui (Base UI). Consome a API do backend (`../backend`).

- Arquitetura e padrões de código: `docs/architecture.md`
- Regras dos agentes: `docs/agents.md`
- Contrato da API: `../backend/openapi/src` (TypeSpec). Especificações: `../backend/docs/specs.md` (busque pelo RFID)

## Agentes do projeto (`.claude/agents/`)

| Agente | Responsabilidade |
|---|---|
| `webapp-code-fixer` | Diagnosticar e corrigir problemas de código do webapp (telas, cliente da API, build) seguindo a arquitetura e o contrato do backend |

Os agentes do webapp têm o prefixo `webapp-` porque, numa sessão aberta com os dois repositórios, os agentes do
backend (`code-fixer`, `spec-writer`, `spec-auditor`) também ficam disponíveis.

## Skills do projeto (`.claude/skills/`)

Nenhuma ainda. Use o prefixo `webapp-` no nome.

## Fluxo de orquestração: webapp-code-fixer → backend

Subagentes não conversam com o usuário nem invocam outros subagentes. Quem coordena é a sessão principal:

1. Problemas de código do webapp (bugs, erros de build, tela divergente do contrato ou da ETF) são delegados ao
   `webapp-code-fixer`.
2. Se o relatório pedir a instalação de pacotes npm ou componentes shadcn em **Observações**, **pergunte ao usuário**
   antes de instalar. Nunca instale sem autorização.
3. Quando o relatório contiver a seção `## BACKEND HANDOFF`:
   - Mostre ao usuário o relatório, incluindo o **Resumo**, o **Impacto no webapp** e o prompt.
   - **Pergunte ao usuário** (com a ferramenta de perguntas, se disponível) se deseja encaminhar o prompt aos agentes
     do backend. Ofereça: encaminhar como está / ajustar o prompt antes / não encaminhar agora.
   - **Nunca** encaminhe sem uma confirmação explícita do usuário nesta conversa.
4. Se o usuário confirmar, siga o `AGENTS.md` do backend (`../backend/AGENTS.md`). Em geral, isso significa invocar o
   `code-fixer` do backend com o prompt do bloco de código, sem alterações (ou com os ajustes do usuário), e seguir os
   handoffs que ele gerar (`## OPENAPI HANDOFF`, `## SPEC-WRITER HANDOFF`).
5. Quando o backend concluir a mudança de contrato, delegue ao `webapp-code-fixer` a atualização do webapp (tipos,
   esquemas, funções do recurso e telas), citando os arquivos listados em "Arquivos do webapp que dependem disso".
6. Se o usuário recusar, registre na resposta que o webapp ficou com a limitação descrita em **Impacto no webapp** e
   mantenha o prompt visível para uso posterior.

Nenhum agente do webapp edita arquivos do backend, nem mesmo a sessão principal quando atua pelo webapp.
