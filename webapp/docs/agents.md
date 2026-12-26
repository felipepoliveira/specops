# Regras dos agentes do Webapp

## Fronteira com o backend

O backend (`../backend`) é outro repositório, com seus próprios agentes (`code-fixer`, `spec-writer`, `spec-auditor`)
e skills. Agentes do webapp:

- **Não editam nada em `../backend`**: nem código Kotlin, nem `openapi/`, nem `docs/specs.md`. Apenas leem.
- Quando o problema ou o pedido exigir mudança no backend (endpoint inexistente, contrato errado, falta de CORS, campo
  ausente num view model, rota de e-mail etc.), o agente faz no webapp apenas o que for possível sem o backend e
  finaliza a resposta com o bloco `## BACKEND HANDOFF` (formato no agente `webapp-code-fixer`).
- O handoff é um prompt autocontido para os agentes do backend, localizando cada ponto por RFID (`ETF #XXXXXXXX`),
  rota HTTP ou caminho de arquivo.

## Contrato da API

- O contrato vem do TypeSpec do backend. Se o código do backend divergir do OpenAPI, siga o **comportamento real do
  backend** no webapp e registre a divergência no handoff.
- Endpoints não documentados no OpenAPI podem ser usados, mas devem ser apontados no relatório (o backend documenta
  apenas endpoints que implementam uma ETF).

## Dependências

- Componentes shadcn novos e pacotes npm novos **só com autorização do usuário**. O agente lista o que precisa
  instalar e por quê, e para.
