#!/usr/bin/env python3
"""
Banco de alterações de especificação do SpecOps.

Registra cada alteração feita em docs/specs.md como uma tarefa para o analista de requisitos
replicar no documento-fonte (.docx). Usa apenas a biblioteca padrão do Python.

Banco:   docs/spec-changes/changes.json    (fonte de verdade, versionado no git)
Visão:   docs/spec-changes/PENDENTES.md    (checklist gerado para o analista; não editar à mão)

Comandos:
  add            Lê um objeto JSON (ou lista) do stdin ou de --file e registra as alterações
  list           Lista alterações (padrão: pendentes)
  show ID        Exibe uma alteração completa
  set-status     Altera o status de uma ou mais alterações (applied | discarded | pending)
  render         Regera o PENDENTES.md (executado automaticamente após add/set-status)
"""
from __future__ import annotations

import argparse
import json
import sys
from datetime import datetime
from pathlib import Path

SCHEMA_VERSION = 1
OPERATIONS = {"create", "update", "delete"}
TARGET_TYPES = {"ETF", "ETS", "ENTITY", "ENUM", "ACTORS", "OTHER"}
STATUSES = {"pending", "applied", "discarded"}
OPERATION_LABEL = {"create": "CRIAR", "update": "ALTERAR", "delete": "REMOVER"}

# E/S em UTF-8 mesmo no console do Windows (padrão seria cp1252)
for _stream in (sys.stdout, sys.stderr):
    if hasattr(_stream, "reconfigure"):
        _stream.reconfigure(encoding="utf-8")


def find_repo_root() -> Path:
    here = Path(__file__).resolve()
    for parent in here.parents:
        if (parent / "settings.gradle.kts").exists() or (parent / ".git").exists():
            return parent
    return Path.cwd()


def now() -> str:
    return datetime.now().astimezone().isoformat(timespec="seconds")


class Store:
    def __init__(self, directory: Path):
        self.dir = directory
        self.db_path = directory / "changes.json"
        self.view_path = directory / "PENDENTES.md"

    def load(self) -> dict:
        if not self.db_path.exists():
            return {"schemaVersion": SCHEMA_VERSION, "nextId": 1, "changes": []}
        return json.loads(self.db_path.read_text(encoding="utf-8"))

    def save(self, db: dict) -> None:
        self.dir.mkdir(parents=True, exist_ok=True)
        tmp = self.db_path.with_suffix(".json.tmp")
        tmp.write_text(json.dumps(db, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        tmp.replace(self.db_path)


# --------------------------------------------------------------------------- validação

def validate(entry: dict) -> list[str]:
    errors = []
    op = entry.get("operation")
    if op not in OPERATIONS:
        errors.append(f"operation deve ser um de {sorted(OPERATIONS)}")
    target = entry.get("target")
    if not isinstance(target, dict):
        errors.append("target é obrigatório (objeto)")
    else:
        if target.get("type") not in TARGET_TYPES:
            errors.append(f"target.type deve ser um de {sorted(TARGET_TYPES)}")
        if not target.get("title"):
            errors.append("target.title é obrigatório (título da seção no documento)")
        if target.get("type") in {"ETF", "ETS"} and not target.get("rfid"):
            errors.append("target.rfid é obrigatório para ETF/ETS")
    if not entry.get("summary"):
        errors.append("summary é obrigatório (frase curta do que muda)")
    if op in {"create", "update"} and not entry.get("after"):
        errors.append("after é obrigatório para create/update (texto final a inserir no documento)")
    if op in {"update", "delete"} and not entry.get("before"):
        errors.append("before é obrigatório para update/delete (texto atual a localizar no documento)")
    if not entry.get("reason"):
        errors.append("reason é obrigatório (por que a especificação mudou)")
    return errors


# --------------------------------------------------------------------------- comandos

def cmd_add(store: Store, args) -> int:
    raw = (Path(args.file).read_text(encoding="utf-8-sig") if args.file
           else sys.stdin.buffer.read().decode("utf-8-sig"))
    try:
        payload = json.loads(raw)
    except json.JSONDecodeError as e:
        print(f"ERRO: JSON inválido: {e}", file=sys.stderr)
        return 2
    entries = payload if isinstance(payload, list) else [payload]

    all_errors = []
    for i, entry in enumerate(entries):
        for err in validate(entry):
            all_errors.append(f"[item {i}] {err}")
    if all_errors:
        print("ERRO: nenhuma alteração foi registrada.\n" + "\n".join(all_errors), file=sys.stderr)
        return 2

    db = store.load()
    batch = args.batch or f"B-{datetime.now().strftime('%Y%m%d-%H%M%S')}"
    created = []
    for entry in entries:
        change_id = f"SC-{db['nextId']:04d}"
        db["nextId"] += 1
        record = {
            "id": change_id,
            "status": "pending",
            "createdAt": now(),
            "batch": batch,
            "operation": entry["operation"],
            "target": {
                "type": entry["target"]["type"],
                "rfid": (entry["target"].get("rfid") or "").lstrip("#").upper() or None,
                "title": entry["target"]["title"],
                "field": entry["target"].get("field"),
            },
            "summary": entry["summary"],
            "before": entry.get("before"),
            "after": entry.get("after"),
            "specVersion": entry.get("specVersion"),
            "reason": entry["reason"],
            "origin": entry.get("origin", {}),
            "resolvedAt": None,
            "note": None,
        }
        db["changes"].append(record)
        created.append(change_id)
    store.save(db)
    render(store, db)
    print(f"Registradas {len(created)} alteração(ões) no lote {batch}: {', '.join(created)}")
    return 0


def cmd_list(store: Store, args) -> int:
    db = store.load()
    rows = [c for c in db["changes"] if args.status == "all" or c["status"] == args.status]
    if args.rfid:
        rfid = args.rfid.lstrip("#").upper()
        rows = [c for c in rows if c["target"].get("rfid") == rfid]
    if not rows:
        print("Nenhuma alteração encontrada.")
        return 0
    for c in rows:
        t = c["target"]
        ref = f"#{t['rfid']}" if t.get("rfid") else t["type"]
        field = f" / {t['field']}" if t.get("field") else ""
        print(f"{c['id']}  [{c['status']}]  {OPERATION_LABEL[c['operation']]:<7} {ref}{field} — {c['summary']}")
    return 0


def cmd_show(store: Store, args) -> int:
    db = store.load()
    for c in db["changes"]:
        if c["id"] == args.id.upper():
            print(json.dumps(c, ensure_ascii=False, indent=2))
            return 0
    print(f"ERRO: {args.id} não encontrada", file=sys.stderr)
    return 1


def cmd_set_status(store: Store, args) -> int:
    db = store.load()
    ids = {i.upper() for i in args.ids}
    found = set()
    for c in db["changes"]:
        if c["id"] in ids:
            c["status"] = args.status
            c["resolvedAt"] = None if args.status == "pending" else now()
            if args.note:
                c["note"] = args.note
            found.add(c["id"])
    missing = ids - found
    if missing:
        print(f"ERRO: não encontradas: {', '.join(sorted(missing))}. Nada foi alterado.", file=sys.stderr)
        return 1
    store.save(db)
    render(store, db)
    print(f"{', '.join(sorted(found))} → {args.status}")
    return 0


def cmd_render(store: Store, _args) -> int:
    render(store, store.load())
    print(f"Gerado {store.view_path}")
    return 0


# --------------------------------------------------------------------------- visão Markdown

def quote(text: str) -> str:
    return "\n".join("> " + line if line else ">" for line in text.strip().splitlines())


def render(store: Store, db: dict) -> None:
    pending = [c for c in db["changes"] if c["status"] == "pending"]
    lines = [
        "# Alterações pendentes no Documento de Requisitos",
        "",
        "<!-- Arquivo GERADO por .claude/skills/specops-spec-change-log/scripts/spec_changes.py. Não edite à mão. -->",
        "",
        "O `docs/specs.md` já contém as alterações abaixo, mas o documento-fonte (.docx) ainda não.",
        "Aplique cada item no Word e depois marque-o como aplicado:",
        "",
        "```bash",
        "python .claude/skills/specops-spec-change-log/scripts/spec_changes.py set-status applied "
        + (" ".join(c["id"] for c in pending) or "SC-0001"),
        "```",
        "",
        f"**Pendentes:** {len(pending)}",
        "",
    ]
    if not pending:
        lines.append("Nenhuma alteração pendente. O documento-fonte está sincronizado com o `docs/specs.md`.")
    by_section: dict[str, list[dict]] = {}
    for c in pending:
        t = c["target"]
        key = f"{t['type']} – {t['title']}" + (f" #{t['rfid']}" if t.get("rfid") else "")
        by_section.setdefault(key, []).append(c)
    for section, changes in by_section.items():
        lines += [f"## {section}", ""]
        for c in changes:
            t = c["target"]
            field = f" › **{t['field']}**" if t.get("field") else ""
            lines.append(f"- [ ] **{c['id']}** · {OPERATION_LABEL[c['operation']]}{field} — {c['summary']}")
            lines.append("")
            if c.get("before"):
                lines += ["  Texto atual no documento:", "", "  " + quote(c["before"]).replace("\n", "\n  "), ""]
            if c.get("after"):
                lines += ["  Texto novo:", "", "  " + quote(c["after"]).replace("\n", "\n  "), ""]
            meta = [f"Motivo: {c['reason']}"]
            if c.get("specVersion"):
                meta.append(f"Versão da spec: {c['specVersion'].get('from')} → {c['specVersion'].get('to')}")
            meta.append(f"Lote: {c['batch']} · {c['createdAt'][:10]}")
            lines += ["  " + " · ".join(meta), ""]
    store.dir.mkdir(parents=True, exist_ok=True)
    store.view_path.write_text("\n".join(lines).rstrip() + "\n", encoding="utf-8")


# --------------------------------------------------------------------------- CLI

def main() -> int:
    parser = argparse.ArgumentParser(description="Banco de alterações de especificação do SpecOps")
    parser.add_argument("--dir", help="Diretório do banco (padrão: <repo>/docs/spec-changes)")
    sub = parser.add_subparsers(dest="command", required=True)

    p_add = sub.add_parser("add", help="Registrar alterações (JSON via stdin ou --file)")
    p_add.add_argument("--file")
    p_add.add_argument("--batch", help="Identificador do lote (padrão: gerado pela data/hora)")

    p_list = sub.add_parser("list", help="Listar alterações")
    p_list.add_argument("--status", default="pending", choices=sorted(STATUSES | {"all"}))
    p_list.add_argument("--rfid")

    p_show = sub.add_parser("show", help="Exibir uma alteração")
    p_show.add_argument("id")

    p_set = sub.add_parser("set-status", help="Alterar status")
    p_set.add_argument("status", choices=sorted(STATUSES))
    p_set.add_argument("ids", nargs="+")
    p_set.add_argument("--note")

    sub.add_parser("render", help="Regerar PENDENTES.md")

    args = parser.parse_args()
    store = Store(Path(args.dir) if args.dir else find_repo_root() / "docs" / "spec-changes")
    handlers = {"add": cmd_add, "list": cmd_list, "show": cmd_show, "set-status": cmd_set_status, "render": cmd_render}
    return handlers[args.command](store, args)


if __name__ == "__main__":
    sys.exit(main())
