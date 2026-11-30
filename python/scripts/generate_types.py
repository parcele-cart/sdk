#!/usr/bin/env python3
"""Gera ``src/parcelecart/types.py`` a partir de ``../openapi/openapi.json``.

Uso (de dentro de ``python/``)::

    python scripts/generate_types.py           # escreve o arquivo
    python scripts/generate_types.py --check   # só confere; falha se estiver desatualizado
    python scripts/generate_types.py --help    # ajuda; não escreve nada

Sem dependências: roda com a biblioteca padrão do Python 3.9 ou mais novo.

Como o contrato vira Python:

- ``type: object`` vira ``TypedDict``, com as chaves exatamente como na API
  (``valueLiquid``). A descrição do schema vira a docstring da classe e a de
  cada campo vira a docstring logo abaixo do campo (aparece no editor).
- Obrigatório x opcional sem ``typing_extensions``: os campos obrigatórios
  ficam numa base privada (``_NomeRequired``) e os opcionais na classe
  pública, declarada com ``total=False``.
- ``enum`` vira ``Literal[...]`` com nome: o do schema
  (``PaymentLinkStatus = Literal[...]``) ou, quando o enum está dentro de um
  campo, o nome do pai mais o do campo (``CreditCardChargeResultStatus``).
- ``type: [x, "null"]`` vira ``Optional[x]``.
- ``allOf`` vira herança entre ``TypedDict``.
- Objetos sem nome dentro de outros ganham o nome do pai mais o do campo
  (``BoletoPixRequest.payment`` → ``BoletoPixRequestPayment``); itens de lista
  ficam no singular (``edges`` → ``...Edge``) ou com ``Item`` no fim.
- Parâmetros de consulta de cada operação viram ``<OperationId>Params``
  (``ListPaymentLinksParams``); os opcionais aceitam ``None`` (fica fora da URL).
"""

import json
import keyword
import sys
import textwrap
from pathlib import Path
from typing import Any, Dict, List, Optional, Set, Tuple

ROOT = Path(__file__).resolve().parent.parent
SPEC_PATH = ROOT.parent / "openapi" / "openapi.json"
OUTPUT_PATH = ROOT / "src" / "parcelecart" / "types.py"

HEADER = '''\
# Arquivo gerado por scripts/generate_types.py a partir de openapi/openapi.json.
# Não edite à mão: rode `python scripts/generate_types.py`.
"""Tipos do que se envia e do que se recebe da API da ParceleCart.

Gerados a partir do contrato público (``openapi/openapi.json``). As chaves são
as mesmas da API (``valueLiquid``, ``expirationDate``...). Valores enviados em
centavos onde a documentação diz centavos; datas como texto ``AAAA-MM-DD``.

Respostas: campos que a documentação não garante aparecem como opcionais.
Use ``resposta.get("campo")`` ou confira com ``"campo" in resposta``.
"""
'''

PRIMITIVES = {"string": "str", "integer": "int", "number": "float", "boolean": "bool"}
SCHEMA_PREFIX = "#/components/schemas/"
PARAMETER_PREFIX = "#/components/parameters/"
MAX_LINE = 99


class Definition:
    """Uma definição de nível de módulo: apelido (enum, lista) ou TypedDict."""

    def __init__(self, name: str, code: str, deps: Set[str], public: bool = True) -> None:
        self.name = name
        self.code = code
        self.deps = deps
        self.public = public


class Generator:
    def __init__(self, spec: Dict[str, Any]) -> None:
        self.spec = spec
        self.schemas: Dict[str, Any] = spec.get("components", {}).get("schemas", {})
        self.parameters: Dict[str, Any] = spec.get("components", {}).get("parameters", {})
        self.definitions: Dict[str, Definition] = {}
        self.order: List[str] = []
        self.typing_names: Set[str] = set()

    # ---------------------------------------------------------------- saída

    def add(self, definition: Definition) -> None:
        if definition.name in self.definitions:
            raise SystemExit(f"Nome repetido no gerador: {definition.name}")
        self.definitions[definition.name] = definition
        self.order.append(definition.name)

    def render(self) -> str:
        for name, schema in self.schemas.items():
            self.define_schema(name, schema)
        self.define_operation_params()

        emitted: List[str] = []
        seen: Set[str] = set()

        def visit(name: str, stack: Tuple[str, ...]) -> None:
            if name in seen:
                return
            if name in stack:
                raise SystemExit("Referência circular não suportada: " + " -> ".join(stack + (name,)))
            for dep in sorted(self.definitions[name].deps):
                if dep in self.definitions:
                    visit(dep, stack + (name,))
            seen.add(name)
            emitted.append(name)

        for name in self.order:
            visit(name, ())

        names = sorted(self.typing_names)
        parts = [HEADER, f"from typing import {', '.join(names)}\n\n"]
        parts.append("__all__ = [\n")
        for name in emitted:
            if self.definitions[name].public:
                parts.append(f'    "{name}",\n')
        parts.append("]\n")
        for name in emitted:
            parts.append("\n\n" + self.definitions[name].code)
        return "".join(parts)

    # ------------------------------------------------------------ schemas

    def define_schema(self, name: str, schema: Dict[str, Any]) -> None:
        description = schema.get("description")
        if "enum" in schema or schema.get("type") == "array":
            expr, deps = self.type_expr(schema, name, None)
            self.add(Definition(name, alias_code(name, expr, description), deps))
        elif is_object(schema):
            self.define_object(name, schema, description)
        else:
            expr, deps = self.type_expr(schema, name, None)
            self.add(Definition(name, alias_code(name, expr, description), deps))

    def define_object(self, name: str, schema: Dict[str, Any], description: Optional[str]) -> str:
        bases: List[str] = []
        properties: Dict[str, Any] = {}
        required: List[str] = []
        for part in schema.get("allOf", []):
            if "$ref" in part:
                bases.append(ref_name(part["$ref"], SCHEMA_PREFIX))
            elif is_object(part):
                properties.update(part.get("properties", {}))
                required.extend(part.get("required", []))
            else:
                raise SystemExit(f"allOf sem objeto em {name} não é suportado")
        properties.update(schema.get("properties", {}))
        required.extend(schema.get("required", []))

        fields: List[Tuple[str, str, Optional[str], bool]] = []
        deps: Set[str] = set(bases)
        for key, prop in properties.items():
            expr, prop_deps = self.type_expr(prop, name, key)
            deps |= prop_deps
            fields.append((key, expr, prop.get("description"), key in required))

        self.emit_typeddict(name, bases, fields, description, deps)
        return name

    def emit_typeddict(
        self,
        name: str,
        bases: List[str],
        fields: List[Tuple[str, str, Optional[str], bool]],
        description: Optional[str],
        deps: Set[str],
    ) -> None:
        self.typing_names.add("TypedDict")
        required = [field for field in fields if field[3]]
        optional = [field for field in fields if not field[3]]

        if not all(key.isidentifier() and not keyword.iskeyword(key) for key, _, _, _ in fields):
            if bases:
                raise SystemExit(f"{name}: chave que não é identificador Python junto com allOf não é suportado")
            self.emit_functional(name, fields, description, deps)
            return

        base_list = bases or ["TypedDict"]
        if required and optional:
            private = f"_{name}Required"
            body = class_body(None, required)
            self.add(Definition(private, f"class {private}({', '.join(base_list)}):\n{body}", set(deps), public=False))
            body = class_body(description, optional)
            self.add(Definition(name, f"class {name}({private}, total=False):\n{body}", {private}))
        elif required:
            body = class_body(description, required)
            self.add(Definition(name, f"class {name}({', '.join(base_list)}):\n{body}", deps))
        else:
            body = class_body(description, optional)
            self.add(Definition(name, f"class {name}({', '.join(base_list)}, total=False):\n{body}", deps))

    def emit_functional(
        self,
        name: str,
        fields: List[Tuple[str, str, Optional[str], bool]],
        description: Optional[str],
        deps: Set[str],
    ) -> None:
        def mapping(items: List[Tuple[str, str, Optional[str], bool]]) -> str:
            return "{" + ", ".join(f"{json.dumps(key)}: {expr}" for key, expr, _, _ in items) + "}"

        required = [field for field in fields if field[3]]
        optional = [field for field in fields if not field[3]]
        if required and optional:
            raise SystemExit(f"{name}: obrigatórios e opcionais com chave que não é identificador Python não é suportado")
        total = "" if required else ", total=False"
        code = f'{name} = TypedDict("{name}", {mapping(fields)}{total})\n'
        if description:
            code += docstring(description, "")
        self.add(Definition(name, code, deps))

    # ------------------------------------------------------------- tipos

    def type_expr(self, schema: Dict[str, Any], parent: str, key: Optional[str], item: bool = False) -> Tuple[str, Set[str]]:
        """Expressão de tipo de um schema; objetos sem nome viram TypedDict próprios."""
        if "$ref" in schema:
            name = ref_name(schema["$ref"], SCHEMA_PREFIX)
            return name, {name}

        nullable = False
        kind = schema.get("type")
        if isinstance(kind, list):
            kinds = [k for k in kind if k != "null"]
            nullable = len(kinds) != len(kind)
            if len(kinds) != 1:
                raise SystemExit(f"Tipo com mais de um valor não suportado em {parent}.{key}: {kind}")
            kind = kinds[0]

        deps: Set[str] = set()
        if "enum" in schema:
            self.typing_names.add("Literal")
            expr = literal(schema["enum"])
            if key is not None:
                # Enum dentro de um campo ganha nome próprio, para dar para anotar.
                name = parent + inline_suffix(key, item)
                self.add(Definition(name, alias_code(name, expr, schema.get("description")), set()))
                expr, deps = name, {name}
        elif kind == "array":
            self.typing_names.add("List")
            inner, deps = self.type_expr(schema.get("items", {}), parent, key, item=True)
            expr = f"List[{inner}]"
        elif kind == "object" or "properties" in schema or "allOf" in schema:
            if not schema.get("properties") and not schema.get("allOf"):
                self.typing_names.update(("Dict", "Any"))
                expr = "Dict[str, Any]"
            else:
                name = parent + inline_suffix(key, item)
                self.define_object(name, schema, schema.get("description"))
                expr, deps = name, {name}
        elif kind in PRIMITIVES:
            expr = PRIMITIVES[kind]
        else:
            self.typing_names.add("Any")
            expr = "Any"

        if nullable:
            self.typing_names.add("Optional")
            expr = f"Optional[{expr}]"
        return expr, deps

    # ------------------------------------------------- parâmetros de consulta

    def define_operation_params(self) -> None:
        for path, item in self.spec.get("paths", {}).items():
            for method, operation in item.items():
                if not isinstance(operation, dict) or "operationId" not in operation:
                    continue
                params = [self.resolve_parameter(p) for p in operation.get("parameters", [])]
                query = [p for p in params if p.get("in") == "query"]
                if not query:
                    continue
                op_id = operation["operationId"]
                name = op_id[0].upper() + op_id[1:] + "Params"
                fields: List[Tuple[str, str, Optional[str], bool]] = []
                deps: Set[str] = set()
                for param in query:
                    schema = dict(param.get("schema", {}))
                    if "$ref" not in schema and param.get("description"):
                        schema.setdefault("description", param["description"])
                    expr, param_deps = self.type_expr(schema, name, param["name"])
                    deps |= param_deps
                    is_required = bool(param.get("required"))
                    if not is_required:
                        # Opcional aceita None: o SDK deixa a chave fora da URL.
                        self.typing_names.add("Optional")
                        expr = f"Optional[{expr}]"
                    fields.append((param["name"], expr, param.get("description"), is_required))
                summary = operation.get("summary", "")
                description = f"Parâmetros de consulta de `{method.upper()} {path}` ({summary})."
                self.emit_typeddict(name, [], fields, description, deps)

    def resolve_parameter(self, param: Dict[str, Any]) -> Dict[str, Any]:
        if "$ref" in param:
            resolved: Dict[str, Any] = self.parameters[ref_name(param["$ref"], PARAMETER_PREFIX)]
            return resolved
        return param


# ---------------------------------------------------------------- utilidades


def is_object(schema: Dict[str, Any]) -> bool:
    return schema.get("type") == "object" or "properties" in schema or "allOf" in schema


def ref_name(ref: str, prefix: str) -> str:
    if not ref.startswith(prefix):
        raise SystemExit(f"$ref não suportado: {ref}")
    return ref[len(prefix) :]


def pascal(text: str) -> str:
    parts = [p for p in text.replace("-", "_").split("_") if p]
    return "".join(p[0].upper() + p[1:] for p in parts)


def inline_suffix(key: Optional[str], item: bool) -> str:
    """Nome do objeto sem nome: campo em PascalCase; item de lista no singular ou com ``Item``."""
    base = pascal(key) if key else ""
    if not item:
        return base
    if base.endswith("s") and not base.endswith("ss"):
        return base[:-1]
    return base + "Item"


def literal(values: List[Any]) -> str:
    return "Literal[" + ", ".join(json.dumps(v, ensure_ascii=False) for v in values) + "]"


def docstring(text: str, indent: str) -> str:
    text = text.replace("\\", "\\\\").replace('"""', '\\"\\"\\"').strip()
    if text.endswith('"'):
        text += " "
    if "\n" not in text and len(indent) + len(text) + 6 <= MAX_LINE:
        return f'{indent}"""{text}"""\n'
    lines: List[str] = []
    for paragraph in text.splitlines():
        wrapped = textwrap.wrap(
            paragraph, width=MAX_LINE - len(indent), break_long_words=False, break_on_hyphens=False
        )
        lines.extend(wrapped or [""])
    return f'{indent}"""\n' + "".join(f"{indent}{line}\n" if line else "\n" for line in lines) + f'{indent}"""\n'


def class_body(description: Optional[str], fields: List[Tuple[str, str, Optional[str], bool]]) -> str:
    out = ""
    if description:
        out += docstring(description, "    ")
    for key, expr, field_doc, _ in fields:
        out += f"    {key}: {expr}\n"
        if field_doc:
            out += docstring(field_doc, "    ")
    if not out:
        out = "    pass\n"
    return out


def alias_code(name: str, expr: str, description: Optional[str]) -> str:
    line = f"{name} = {expr}\n"
    if len(line) > MAX_LINE and expr.startswith("Literal["):
        values = expr[len("Literal[") : -1].split(", ")
        line = f"{name} = Literal[\n" + "".join(f"    {v},\n" for v in values) + "]\n"
    if description:
        line += docstring(description, "")
    return line


USAGE = """\
Uso: python scripts/generate_types.py [--check]

Gera src/parcelecart/types.py a partir de ../openapi/openapi.json.

  --check     só confere; sai com 1 se o arquivo estiver desatualizado (não escreve)
  -h, --help  mostra esta ajuda (não escreve)
"""


def main(argv: List[str]) -> int:
    if "-h" in argv or "--help" in argv:
        print(USAGE, end="")
        return 0
    unknown = [arg for arg in argv if arg != "--check"]
    if unknown:
        print(f"Opção desconhecida: {' '.join(unknown)}\n", file=sys.stderr)
        print(USAGE, end="", file=sys.stderr)
        return 2

    spec = json.loads(SPEC_PATH.read_text(encoding="utf-8"))
    content = Generator(spec).render()

    if "--check" in argv:
        current = OUTPUT_PATH.read_text(encoding="utf-8") if OUTPUT_PATH.exists() else None
        if current != content:
            print("Tipos desatualizados. Rode `python scripts/generate_types.py` e faça commit de:", file=sys.stderr)
            print(f"  - {OUTPUT_PATH.relative_to(ROOT)}", file=sys.stderr)
            return 1
        print("Tipos em dia com openapi/openapi.json.")
        return 0

    OUTPUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_PATH.write_text(content, encoding="utf-8")
    count = sum(1 for d in spec.get("components", {}).get("schemas", {}))
    print(f"Tipos gerados: {count} schemas -> {OUTPUT_PATH.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
