# SpecOps — Documentação OpenAPI

Documentação da API RESTful do SpecOps escrita em [TypeSpec](https://typespec.io). A partir dos arquivos `.tsp` em
`src/`, o build gera:

| Arquivo | Conteúdo |
|---|---|
| `dist/openapi.yaml` | Especificação OpenAPI 3.1 em YAML |
| `dist/openapi.json` | A mesma especificação em JSON |
| `dist/index.html` | Página HTML estática da documentação (Redoc), pronta para abrir no navegador |

`dist/` é gerado pelo build e ignorado pelo git: nunca edite esses arquivos à mão.

Só são documentados os endpoints que implementam uma ETF de `docs/specs.md`. O RFID da ETF de cada operação fica na
extensão `x-specops-rfid`.

## Pré-requisitos

- **Node.js 22.13+ (LTS) ou 24+**, com o `npm` que acompanha a instalação. Confira com `node -v`.
  - O Node 23.x está fora da faixa suportada (`engines` do `package.json`). O build funciona nele, mas o
    `npm run format` quebra no Node 23.0 por um bug da dependência `glob`.
- Nenhuma instalação global é necessária: o compilador TypeSpec e o Redocly CLI são dependências locais do projeto.

## Gerar a documentação

Todos os comandos rodam dentro desta pasta (`openapi/`):

```bash
cd openapi
npm ci          # instala as dependências exatas do package-lock.json
npm run build   # compila o TypeSpec, valida o OpenAPI e gera o HTML
```

`npm ci` só precisa ser repetido quando `node_modules/` não existir ou quando o `package-lock.json` mudar.

Ao final, abra `dist/index.html` no navegador. Não é preciso servidor: o HTML é autocontido.

```bash
# Windows
start dist/index.html
# macOS
open dist/index.html
# Linux
xdg-open dist/index.html
```

### O que o `npm run build` faz

O build executa, em ordem, os scripts abaixo. Se qualquer etapa falhar, as seguintes não rodam.

| Script | Comando | O que faz |
|---|---|---|
| `clean` | `node -e "fs.rmSync('dist', …)"` | Apaga `dist/` para não sobrar artefato antigo |
| `build:spec` | `tsp compile src/main.tsp --warn-as-error` | Compila o TypeSpec e gera `openapi.yaml` e `openapi.json` (configurado em `tspconfig.yaml`). Avisos do compilador também falham o build |
| `lint` | `redocly lint dist/openapi.yaml` | Valida o OpenAPI gerado com as regras de `redocly.yaml` |
| `build:docs` | `redocly build-docs dist/openapi.yaml --output dist/index.html` | Gera a página HTML |

Cada script também pode ser rodado sozinho, por exemplo `npm run build:spec` ou `npm run lint` (este exige que
`build:spec` tenha rodado antes).

O build termina com sucesso quando aparecem as mensagens `Woohoo! Your API description is valid.` (lint) e
`bundled successfully in: dist/index.html` (HTML). O aviso em quadro amarelo sobre o Redoc 3 é informativo e pode ser
ignorado.

## Outros comandos

| Comando | Uso |
|---|---|
| `npm run watch` | Recompila o TypeSpec a cada alteração em `src/` (só gera `openapi.yaml`/`.json`; não roda lint nem HTML) |
| `npm run format` | Formata todos os arquivos `.tsp` com o formatador oficial do TypeSpec |
| `npm run clean` | Apaga `dist/` |

Para editar os `.tsp` com autocompletar e erros em tempo real, instale a extensão **TypeSpec** do seu editor (VS Code:
`typespec.typespec-vscode`; também há plugin para IDEs JetBrains).

## Conferir a documentação contra o código (opcional)

O script `openapi_endpoints.py` compara os endpoints dos controllers Kotlin de `api/` com o OpenAPI gerado. Precisa de
**Python 3.10+** (apenas biblioteca padrão) e roda na **raiz do repositório**, depois do `npm run build`:

```bash
cd ..
python .claude/skills/specops-update-openapi/scripts/openapi_endpoints.py list   [controller ...]
python .claude/skills/specops-update-openapi/scripts/openapi_endpoints.py check  [controller ...]
```

- `list`: mostra quais endpoints são elegíveis para documentação e por que os outros foram ignorados.
- `check`: valida rotas, métodos, RFIDs e `operationId` de `dist/openapi.json`. Não confere campos dos models nem
  respostas de erro.

`controller` pode ser o nome da classe, o nome do arquivo ou um caminho; sem argumentos, considera todos. Código de
saída: `0` = ok, `1` = divergências, `2` = erro de uso.

## Estrutura

```
openapi/
├── package.json        Dependências e scripts npm
├── tspconfig.yaml      Configuração do emissor OpenAPI 3.1 (saída em dist/)
├── redocly.yaml        Regras de lint do Redocly
└── src/
    ├── main.tsp        Serviço, servidor, autenticação padrão, tags e um import por feature
    ├── common/         Autenticação, erros, paginação e tipos compartilhados
    └── features/
        └── <feature>/  Um diretório por pacote de api/.../features/
            ├── main.tsp                 Imports da feature
            ├── models.tsp               DTOs, view models, enums e parâmetros
            └── <nome-do-controller>.tsp Uma interface por classe de controller
```

Ao criar uma feature nova, adicione o import dela em `src/main.tsp` (ordem alfabética) e, se usar uma tag nova, o
`@tagMetadata` correspondente. As convenções completas de nomes, tipos e erros estão em
`.claude/skills/specops-update-openapi/SKILL.md`.

## Problemas comuns

| Sintoma | Causa provável |
|---|---|
| `tsp: command not found` / `redocly: command not found` | Dependências não instaladas: rode `npm ci` |
| `npm warn EBADENGINE` | Versão do Node fora da faixa suportada: use Node 22 LTS ou 24+ |
| `build:spec` falha com um *warning* | `--warn-as-error` está ligado de propósito: corrija o aviso no `.tsp` |
| `lint` falha | O OpenAPI gerado viola uma regra de `redocly.yaml`: corrija o TypeSpec, não desligue a regra |
| `npm run format` quebra com erro do `glob` | Bug do Node 23.0: troque de versão do Node |
