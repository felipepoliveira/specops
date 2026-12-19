#!/usr/bin/env python3
"""Mapeia os endpoints dos controllers de `api/` e os compara com o OpenAPI gerado em `openapi/dist/`.

Um endpoint é ELEGÍVEL para a documentação quando:
  1. o KDoc dele contém `Endpoint for specification #<RFID>`;
  2. o RFID é de uma ETF existente em docs/specs.md (ETS não conta);
  3. algum código em `core/` contém `Service for specification #<RFID>`.

Uso:
  openapi_endpoints.py list  [controller ...]   lista endpoints elegíveis e ignorados (com o motivo)
  openapi_endpoints.py check [controller ...]   valida openapi/dist/openapi.json (exige `npm run build` antes)

`controller` é o nome da classe, o nome do arquivo ou um caminho (arquivo ou diretório). Vazio = todos.
No `check` sem argumentos, controllers sem nenhuma operação documentada são apenas listados como pendentes.

Só biblioteca padrão. Código de saída: 0 = ok, 1 = divergências, 2 = erro de uso.
"""
import json
import re
import sys
from dataclasses import dataclass
from pathlib import Path

HTTP_METHODS = {"get", "post", "put", "patch", "delete"}
STRING = re.compile(r'"([^"]*)"')
CLASS = re.compile(r"^(?:\w+ )*class (\w+)", re.M)
CLASS_ROUTE = re.compile(r"@RequestMapping\(([^)]*)\)")
MAPPING = re.compile(r"@(Get|Post|Put|Patch|Delete)Mapping\b(?:\(([^)]*)\))?")
FUNCTION = re.compile(r"\bfun (\w+)")
# KDoc seguido apenas de annotations até o mapping
PRECEDING_KDOC = re.compile(r"/\*\*((?:(?!\*/).)*)\*/\s*(?:@\w+(?:\([^)]*\))?\s*)*\Z", re.S)
ENDPOINT_RFID = re.compile(r"Endpoint for specification #([0-9A-F]{8})")
SERVICE_RFID = re.compile(r"Service for specification #([0-9A-F]{8})")
SPEC_HEADING = re.compile(r"^### (ET[FS]) – .*?#([0-9A-F]{8})\s*$", re.M)


@dataclass
class Endpoint:
    file: Path
    line: int
    controller: str
    function: str
    method: str
    path: str
    rfid: str | None
    ignored_because: str | None

    def __str__(self):
        return f"{self.method.upper():6} {self.path}  ({self.controller}.{self.function})"


def fail(message: str):
    print(f"erro: {message}", file=sys.stderr)
    sys.exit(2)


def repo_root() -> Path:
    for parent in Path(__file__).resolve().parents:
        if (parent / "settings.gradle.kts").is_file():
            return parent
    fail("raiz do repositório (settings.gradle.kts) não encontrada")


def ignored_reason(rfid, specs, services):
    if rfid is None:
        return "KDoc sem 'Endpoint for specification #<RFID>'"
    if rfid not in specs:
        return f"#{rfid} não existe em docs/specs.md"
    if specs[rfid] != "ETF":
        return f"#{rfid} é uma {specs[rfid]}, não uma ETF"
    if rfid not in services:
        return f"#{rfid} não tem 'Service for specification' em core/"
    return None


def scan(root: Path) -> list[Endpoint]:
    specs = {rfid: kind for kind, rfid in SPEC_HEADING.findall((root / "docs/specs.md").read_text("utf-8"))}
    services = set()
    for source in (root / "core/src/main").rglob("*.kt"):
        services.update(SERVICE_RFID.findall(source.read_text("utf-8")))

    endpoints = []
    for source in sorted((root / "api/src/main").rglob("*.kt")):
        text = source.read_text("utf-8")
        if "@RestController\n" not in text:
            continue
        classes = list(CLASS.finditer(text))
        for mapping in MAPPING.finditer(text):
            line = text.count("\n", 0, mapping.start()) + 1
            owner = next((c for c in reversed(classes) if c.start() < mapping.start()), None)
            function = FUNCTION.search(text, mapping.end())
            if owner is None or function is None:
                fail(f"não foi possível interpretar o mapping em {source}:{line}")

            previous_end = max((c.end() for c in classes if c.start() < owner.start()), default=0)
            class_routes = CLASS_ROUTE.findall(text, previous_end, owner.start())
            base = (STRING.findall(class_routes[-1]) or [""])[0] if class_routes else ""

            kdoc = PRECEDING_KDOC.search(text[:mapping.start()])
            found = ENDPOINT_RFID.search(kdoc.group(1)) if kdoc else None
            rfid = found.group(1) if found else None

            for path in STRING.findall(mapping.group(2) or "") or [""]:
                endpoints.append(Endpoint(
                    source.relative_to(root), line, owner.group(1), function.group(1), mapping.group(1).lower(),
                    base + path, rfid, ignored_reason(rfid, specs, services),
                ))
    return endpoints


def in_scope(endpoint: Endpoint, root: Path, scope: list[str]) -> bool:
    file = (root / endpoint.file).resolve()
    for item in scope:
        target = Path(item.lstrip("@")).resolve()
        if item in (endpoint.controller, endpoint.file.name, endpoint.file.stem):
            return True
        if target == file or target in file.parents:
            return True
    return False


def filter_scope(endpoints, root, scope):
    for item in scope:
        if not any(in_scope(e, root, [item]) for e in endpoints):
            fail(f"nenhum endpoint encontrado para '{item}'")
    return [e for e in endpoints if not scope or in_scope(e, root, scope)]


def command_list(endpoints):
    for title, group in (
        ("ELEGÍVEIS", [e for e in endpoints if not e.ignored_because]),
        ("IGNORADOS", [e for e in endpoints if e.ignored_because]),
    ):
        print(f"{title} ({len(group)})")
        for e in group:
            print(f"  {e}")
            print(f"         {e.file.as_posix()}:{e.line}  {e.ignored_because or 'ETF #' + e.rfid}")
    return 0


def command_check(root, all_endpoints, selected, explicit_scope):
    document = root / "openapi/dist/openapi.json"
    if not document.is_file():
        fail("openapi/dist/openapi.json não existe; rode `npm run build` em openapi/")
    operations = {
        (method, path): operation
        for path, item in json.loads(document.read_text("utf-8"))["paths"].items()
        for method, operation in item.items() if method in HTTP_METHODS
    }
    eligible = {(e.method, e.path): e for e in all_endpoints if not e.ignored_because}
    documented_controllers = {e.controller for key, e in eligible.items() if key in operations}

    problems, pending = [], set()
    for e in selected:
        if e.ignored_because or (e.method, e.path) in operations:
            continue
        if explicit_scope or e.controller in documented_controllers:
            problems.append(f"não documentado: {e}")
        else:
            pending.add(e.controller)

    for key, operation in operations.items():
        e = eligible.get(key)
        if e is None:
            problems.append(f"documentado, mas sem endpoint elegível no código: {key[0].upper()} {key[1]}")
            continue
        if operation.get("x-specops-rfid") != e.rfid:
            problems.append(f"x-specops-rfid {operation.get('x-specops-rfid')} deveria ser {e.rfid}: {e}")
        if operation.get("operationId") != f"{e.controller}_{e.function}":
            problems.append(f"operationId {operation.get('operationId')} deveria ser {e.controller}_{e.function}: {e}")

    for problem in problems:
        print(f"DIVERGÊNCIA  {problem}")
    if pending:
        print(f"Controllers ainda não mapeados: {', '.join(sorted(pending))}")
    print(f"{len(operations)} operações documentadas, {len(problems)} divergências")
    return 1 if problems else 0


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
        sys.stderr.reconfigure(encoding="utf-8")
    if len(sys.argv) < 2 or sys.argv[1] not in ("list", "check"):
        print(__doc__)
        return 2
    command, scope = sys.argv[1], sys.argv[2:]
    root = repo_root()
    endpoints = scan(root)
    selected = filter_scope(endpoints, root, scope)
    if command == "list":
        return command_list(selected)
    return command_check(root, endpoints, selected, bool(scope))


if __name__ == "__main__":
    sys.exit(main())
