# SpecOps

Projeto Kotlin (Spring + Hibernate + Kotest), módulos `core` e `api`.

- Especificações funcionais/técnicas: `docs/specs.md`
- Arquitetura e padrões de código: `docs/architecture.md`
- Regras dos agentes: `docs/agents.md`

## Agentes do projeto (`.claude/agents/`)

| Agente        | Responsabilidade                                                        |
|---------------|-------------------------------------------------------------------------|
| `code-fixer`  | Diagnosticar e corrigir problemas de código seguindo specs e arquitetura |
| `spec-writer` | Único agente que edita `docs/specs.md`                                  |
| `spec-auditor` | Audita uma seção de spec × código (só leitura); disparado pela skill `specops-spec-audit` |

## Skills do projeto (`.claude/skills/`)

| Skill | Uso |
|---|---|
| `specops-spec-change-log` | Banco de alterações do `specs.md` pendentes no documento-fonte (.docx) |
| `specops-spec-audit` | `/specops-spec-audit [escopo]`: auditoria geral spec ↔ código; relatórios em `docs/spec-audits/` |
| `specops-update-openapi` | `/specops-update-openapi [controllers]`: documenta em `openapi/` (TypeSpec) os endpoints que implementam uma ETF e gera o OpenAPI |

## Fluxo de orquestração: code-fixer → spec-writer

Subagentes não conversam com o usuário nem invocam outros subagentes. Quem coordena é a sessão principal:

1. Problemas de código (bugs, testes quebrando, divergência de spec) são delegados ao `code-fixer`.
2. Quando o relatório do `code-fixer` contiver a seção `## SPEC-WRITER HANDOFF`:
   - Mostre ao usuário o relatório do `code-fixer`, incluindo o **Resumo** e o prompt de atualização das specs.
   - **Pergunte ao usuário** (com a ferramenta de perguntas, se disponível) se deseja invocar o `spec-writer` com essas
     correções. Ofereça: aplicar como está / ajustar o prompt antes / não aplicar agora.
   - **Nunca** invoque o `spec-writer` sem uma confirmação explícita do usuário nesta conversa.
3. Se o usuário confirmar, invoque o `spec-writer` passando **o prompt do bloco de código do handoff, sem alterações**
   (ou com os ajustes pedidos pelo usuário).
4. Ao final, apresente o relatório do `spec-writer`, destacando as **Pendências** e os IDs `SC-xxxx` registrados
   para o documento-fonte.
5. Se o usuário recusar, registre na resposta que `docs/specs.md` ficou desatualizado em relação ao código e mantenha o
   prompt visível para uso posterior.

Ninguém além do `spec-writer` edita `docs/specs.md`, nem mesmo a sessão principal.

## Documento-fonte (.docx) e banco de alterações

`docs/specs.md` é gerado a partir de um `.docx` mantido pelo analista fora do repositório
(`pandoc <arquivo>.docx -t gfm -o docs/specs.md`). Nenhum agente edita o `.docx`.

Toda edição do `specs.md` é registrada pela skill `specops-spec-change-log` em `docs/spec-changes/changes.json`. O checklist
para o analista fica em `docs/spec-changes/PENDENTES.md`.

- Quando o usuário disser que aplicou alterações no Word, use a skill `specops-spec-change-log` para marcá-las como `applied`.
- **Antes de regerar o `specs.md` pelo pandoc**, verifique se há pendências (`list`). Se houver, avise que a conversão
  vai apagar essas alterações do `specs.md` até que sejam aplicadas no `.docx`.
