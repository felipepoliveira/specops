---
name: specops-spec-change-log
description: >
  Banco de alterações de especificação do SpecOps. Registra cada alteração feita em docs/specs.md como uma tarefa
  pendente para o analista de requisitos replicar no documento-fonte (.docx), e permite listar as pendências e
  marcá-las como aplicadas. Use SEMPRE após editar docs/specs.md, e quando o usuário perguntar o que falta aplicar no
  documento de requisitos ou disser que já aplicou alterações no Word.
---

# Banco de alterações de especificação

## Por que existe

O documento-fonte dos requisitos é um `.docx` mantido pelo analista de requisitos fora do repositório. O
`docs/specs.md` é gerado a partir dele com pandoc (`pandoc <arquivo>.docx -t gfm -o docs/specs.md`).

Quando um agente edita o `docs/specs.md` diretamente, o `.docx` fica desatualizado. Se ninguém replicar a mudança, a
próxima conversão pelo pandoc **apaga** a alteração. Este banco é a lista de tarefas que impede isso: toda edição no
`specs.md` vira um registro pendente até o analista aplicá-la no Word.

Os agentes **nunca** editam o `.docx`. Eles só registram o que precisa ser feito.

## Arquivos

| Arquivo | Papel |
|---|---|
| `docs/spec-changes/changes.json` | O banco (fonte de verdade, versionado no git). **Não edite à mão**: use o script |
| `docs/spec-changes/PENDENTES.md` | Checklist gerado para o analista, agrupado por especificação. Regerado a cada operação |
| `.claude/skills/specops-spec-change-log/scripts/spec_changes.py` | CLI do banco (Python 3, só biblioteca padrão) |

Todos os comandos abaixo rodam a partir da raiz do repositório:

```bash
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py <comando>
```

## Registrar alterações (`add`)

Execute **uma vez ao final de cada edição de `docs/specs.md`**, enviando todas as alterações daquela execução num
único lote (lista JSON) pelo stdin:

```bash
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py add <<'JSON'
[
  {
    "operation": "update",
    "target": {"type": "ETF", "rfid": "22254D5B", "title": "Alterar senha de usuário padrão", "field": "Regras de negócio"},
    "summary": "Adicionar RN05 exigindo que a nova senha seja diferente das 3 últimas",
    "before": "RN04: Deve definir os campos: ...",
    "after": "RN05: A Nova Senha não pode ser igual a nenhuma das 3 últimas senhas do usuário",
    "specVersion": {"from": 1, "to": 2},
    "reason": "Bug #123: senhas antigas eram aceitas; o code-fixer adicionou a validação no UserAccountService.updatePassword",
    "origin": {"agent": "spec-writer", "requestedBy": "code-fixer", "files": ["core/src/main/kotlin/.../UserAccountService.kt"]}
  }
]
JSON
```

### Campos de cada alteração

| Campo | Obrigatório | Conteúdo |
|---|---|---|
| `operation` | sim | `create` (seção/campo/item novo), `update` (texto alterado), `delete` (item removido) |
| `target.type` | sim | `ETF`, `ETS`, `ENTITY` (tabela de campos de `## F – <Entidade>`), `ENUM`, `ACTORS`, `OTHER` |
| `target.rfid` | ETF/ETS | RFID da especificação, sem `#` |
| `target.title` | sim | Título da seção como aparece no documento, **sem** o prefixo `ETF – `/`ETS – ` e sem o RFID (ex.: `Criar Usuário Padrão`) |
| `target.field` | recomendado | Linha da tabela alterada: `Regras de negócio`, `Fluxos Alternativos`, `Versão`, nome do campo da entidade… |
| `summary` | sim | Uma frase imperativa do que fazer ("Adicionar RN05…", "Remover o campo X…") |
| `before` | update/delete | Texto **atual** no documento, para o analista encontrar com Ctrl+F |
| `after` | create/update | Texto **final** exato a escrever no documento |
| `specVersion` | se mudou | `{"from": n, "to": n+1}` |
| `reason` | sim | Por que mudou: bug, decisão do usuário, lacuna encontrada pelo code-fixer |
| `origin` | recomendado | `agent`, `requestedBy`, `files` (arquivos de código relacionados) |

### Regras de registro

- **Uma alteração por item atômico** que o analista executa no Word: uma RN nova, um item de fluxo alterado, o
  incremento de versão. Não junte mudanças de seções diferentes no mesmo item.
- Escreva `before`/`after` em **texto puro**, como o analista lê no Word, sem as tags HTML do `specs.md`. Mantenha
  marcações de numeração e hierarquia em texto (ex.: `RN05:`, `a.`, `i.`) e indique o nível de lista no `summary`
  quando importar ("como subitem de 'Validação dos campos'").
- Para `create` de uma especificação inteira, use um único item com `target.field` vazio e o conteúdo completo,
  campo a campo, em `after`.
- Registre também o incremento de **Versão** de cada spec alterada (`target.field: "Versão"`).
- Se o `add` falhar na validação, **nada** é gravado: corrija o JSON e execute de novo.
- Antes de registrar, rode `list --rfid <RFID>`. Se já houver uma pendência para o mesmo trecho, a alteração nova
  substitui a anterior: marque a antiga como `discarded` com `--note "substituída por SC-xxxx"` logo depois do `add`.

## Consultar

```bash
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py list                  # pendentes
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py list --status all
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py list --rfid 22254D5B
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py show SC-0004
```

## Resolver pendências

Quando o usuário/analista disser que aplicou alterações no Word:

```bash
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py set-status applied SC-0001 SC-0002
python .claude/skills/specops-spec-change-log/scripts/spec_changes.py set-status discarded SC-0003 --note "decidido não aplicar"
```

Só marque como `applied` com confirmação explícita do usuário. Nunca apague registros: o histórico fica no banco.

## Ao terminar

Informe os IDs registrados (ex.: `SC-0004, SC-0005`) e lembre que o checklist está em `docs/spec-changes/PENDENTES.md`.
