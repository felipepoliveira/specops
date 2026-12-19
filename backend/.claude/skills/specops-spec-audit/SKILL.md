---
name: specops-spec-audit
description: >
  Auditoria geral de conformidade entre docs/specs.md e o código do SpecOps, nos dois sentidos (spec → código e
  código → spec). Dispara um subagente spec-auditor por seção de especificação, em paralelo, consolida os achados num
  relatório em docs/spec-audits/ e oferece encaminhá-los ao code-fixer ou ao spec-writer. Aceita como argumento um
  escopo opcional (título de seção "F – ..." ou RFIDs).
argument-hint: "[seção ou RFIDs — vazio = auditoria completa]"
disable-model-invocation: true
---

# Auditoria de conformidade spec ↔ código

Escopo pedido pelo usuário: `$ARGUMENTS` (vazio = todas as seções).

Você (sessão principal) é o **orquestrador**. Você não audita código: quem audita é o subagente `spec-auditor`. Seu
trabalho é dividir o escopo, disparar os auditores, consolidar e encaminhar. **Nenhum arquivo de código ou de spec é
alterado durante a auditoria**; o único arquivo criado é o relatório.

## 1. Mapear o escopo

1. Liste as seções de especificação e seus RFIDs:
   `Grep "^## F – |^### ET[FS] – " docs/specs.md` (ignore a seção "Templates").
2. Para cada RFID, localize onde ele aparece no código:
   `Grep "<RFID>" core/src api/src` (saída com arquivos). Isso vira a **pista de código** de cada seção.
3. Faça a varredura de órfãos, que nenhum auditor de seção cobre sozinho:
   - RFIDs citados no código (`Grep "specification #[0-9A-F]{8}" core/src api/src`) que não existem em `docs/specs.md`
   - Pacotes em `core/src/main/kotlin/io/felipepoliveira/specops/features/` que não aparecem em nenhuma pista de código
4. Se `$ARGUMENTS` não estiver vazio, filtre para as seções ou RFIDs pedidos.

Mostre ao usuário, em uma tabela curta, as seções que serão auditadas (seção, nº de specs, nº de specs com RFID
encontrado no código) e siga em frente, sem pedir confirmação.

## 2. Disparar os auditores em paralelo

Dispare **um `spec-auditor` por seção, todos na mesma mensagem** (assim rodam em paralelo). O prompt de cada um:

```
Seção: F – <Entidade>
RFIDs da seção: <lista "RFID – título">
Pistas de código (RFIDs encontrados): <arquivo → RFIDs>, ou "nenhum RFID desta seção aparece no código"
Pacotes possivelmente relacionados: <ex.: features/useraccount, features/auth, components>
Audite somente esta seção, seguindo o seu procedimento e o formato de resposta.
```

Se houver pacotes órfãos (passo 1.3), dispare também um auditor com `Seção: código sem especificação` e a lista
desses pacotes, pedindo para classificar cada método público de Service.

## 3. Consolidar

Quando todos terminarem, monte o relatório consolidado:

1. **Resumo executivo**: total de specs, % implementadas, % com teste, achados por severidade e categoria.
2. **Matriz de cobertura**: junte as tabelas "Cobertura" de todos os auditores.
3. **Achados**: renumere globalmente (`F-01`, `F-02`…), ordenados por severidade, mantendo seção, categoria, RFID,
   evidência (`arquivo:linha`) e destino sugerido.
4. **Remova duplicatas** (o mesmo problema visto por dois auditores) e marque achados que se contradizem como
   `decisão do usuário`.
5. **Fora do escopo**: junte as observações dos auditores.

Salve em `docs/spec-audits/<AAAA-MM-DD>.md` (se já existir, use o sufixo `-2`, `-3`…). Se houver um relatório anterior
na pasta, acrescente uma seção **Evolução** comparando os totais com o último.

## 4. Apresentar e encaminhar

Mostre ao usuário o resumo executivo, os achados de severidade ALTA e o caminho do relatório. Depois **pergunte**
(com a ferramenta de perguntas) o que fazer, agrupando por destino:

- **code-fixer**: quais achados enviar. Agrupe numa única tarefa por entidade/Service, citando os IDs `F-xx` e a
  evidência de cada um. Siga o fluxo do `../../../AGENTS.md`: se o `code-fixer` devolver um `SPEC-WRITER HANDOFF`, pergunte de
  novo antes de chamar o `spec-writer`.
- **spec-writer**: quais achados enviar. Monte o prompt no mesmo formato do handoff do `code-fixer` (alterações
  localizadas por `ETF/ETS #RFID`, texto exato). O `spec-writer` registra tudo no `specops-spec-change-log`.
- **decisão do usuário**: apresente as opções de cada achado e espere a resposta antes de encaminhar.

Nunca dispare `code-fixer` ou `spec-writer` sem a confirmação explícita do usuário. Se o usuário não quiser
encaminhar agora, o relatório salvo serve de backlog.
