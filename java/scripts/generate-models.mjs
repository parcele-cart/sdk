#!/usr/bin/env node
// Gera os modelos Java (pacote br.com.parcelecart.sdk.model) a partir de
// openapi/openapi.json. Sem dependências: só Node 18+.
//
// Uso (a partir de sdk/java):
//   node scripts/generate-models.mjs           # (re)gera os arquivos
//   node scripts/generate-models.mjs --check   # só confere; sai com 1 se estiver desatualizado
//
// Os arquivos gerados ficam versionados em src/main/java/.../model, para o
// build Maven não depender do Node.
//
// Regras de geração:
// - Cada schema de objeto vira uma classe com o MESMO nome do schema e campos
//   com o MESMO nome da API (sem renomear). O mapeamento JSON é feito pelos
//   campos (@JsonProperty com o nome exato), então getters como getFee_tr() ou
//   getCREDIT_CARD() não interferem no JSON.
// - Objeto inline vira classe própria chamada <Pai><Propriedade>
//   (ex.: CreditCardChargeRequest.payment -> CreditCardChargeRequestPayment).
//   Item inline de lista usa o singular da propriedade
//   (edges -> ...Edge; payments -> ...Payment) ou o sufixo Item quando a
//   propriedade não termina em "s" (body -> ...BodyItem).
// - Schema de lista no topo (ReceivableMonthly) não vira classe: o item vira
//   <Schema>Item e quem usa o schema recebe List<<Schema>Item>.
// - Enum de componente vira enum Java de mesmo nome; enum inline vira enum
//   aninhado na classe dona (ex.: CreditCardChargeResult.Status). Todo enum tem
//   o valor UNKNOWN para textos que o SDK ainda não conhece e implementa ApiEnum
//   (o ObjectMapper do SDK usa a interface para recusar UNKNOWN numa requisição).
// - allOf com um único $ref vira herança (Order extends OrderInput).
// - type ["string","null"] vira String e o Javadoc avisa que pode vir null.
// - Campo boolean ou enum com "default" no contrato já começa com esse valor
//   (ex.: showPixOnPDF = true, paymentMethod = CREDIT_CARD). Default numérico
//   (ex.: installment = 18) NÃO é preenchido: só aparece no Javadoc.
// - integer -> Integer (Long quando format é int64); number -> BigDecimal;
//   boolean -> Boolean; string (qualquer formato, inclusive datas) -> String.

import { readFileSync, writeFileSync, readdirSync, mkdirSync, unlinkSync, existsSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const SPEC_PATH = resolve(HERE, '../../openapi/openapi.json');
const OUT_DIR = resolve(HERE, '../src/main/java/br/com/parcelecart/sdk/model');
const PACKAGE = 'br.com.parcelecart.sdk.model';
const HEADER = '// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.';
const INDENT = '    ';

// Campos que nunca aparecem no toString() (segredos, token, dados de cartão e documento).
const REDACTED_IN_TO_STRING = {
  AuthLoginRequest: ['clientSecret'],
  AuthLoginResponse: ['token'],
  RefreshTokenRequest: ['token'],
  RefreshTokenResponse: ['newToken'],
  CardInfo: ['number', 'holderName', 'month', 'year', 'cvv'],
  Customer: ['document'],
};

const JAVA_KEYWORDS = new Set(
  ('abstract assert boolean break byte case catch char class const continue default do double else enum ' +
    'extends final finally float for goto if implements import instanceof int interface long native new ' +
    'package private protected public return short static strictfp super switch synchronized this throw ' +
    'throws transient try void volatile while true false null var record yield sealed permits')
    .split(' '),
);
const OBJECT_METHODS = new Set(['getClass', 'hashCode', 'equals', 'toString', 'notify', 'notifyAll', 'wait', 'clone', 'finalize']);

const spec = JSON.parse(readFileSync(SPEC_PATH, 'utf8'));
const schemas = spec.components?.schemas ?? {};

// ---------------------------------------------------------------------------
// Utilidades de texto

function pascal(name) {
  return name.charAt(0).toUpperCase() + name.slice(1);
}

function singular(name) {
  if (/ies$/.test(name)) return name.slice(0, -3) + 'y';
  if (/[^s]s$/.test(name)) return name.slice(0, -1);
  return name + 'Item';
}

function javaIdentifier(name) {
  if (!/^[A-Za-z_$][A-Za-z0-9_$]*$/.test(name)) {
    throw new Error(`Nome de campo que não é identificador Java válido: "${name}". Ajuste o gerador.`);
  }
  return JAVA_KEYWORDS.has(name) ? name + '_' : name;
}

function enumConstant(value) {
  const plain = String(value)
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .toUpperCase()
    .replace(/[^A-Z0-9]+/g, '_')
    .replace(/^_+|_+$/g, '');
  if (!plain) throw new Error(`Não foi possível criar um nome de constante para o valor "${value}".`);
  return /^[0-9]/.test(plain) ? '_' + plain : plain;
}

function escapeHtml(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/@/g, '&#64;')
    .replace(/\*\//g, '*&#47;');
}

function inlineMarkdown(text) {
  const withoutLinks = text.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '$1').replace(/\*\*([^*]+)\*\*/g, '$1');
  const parts = withoutLinks.split('`');
  if (parts.length % 2 === 0) return escapeHtml(withoutLinks).replace(/`/g, '&#96;');
  return parts
    .map((part, i) => {
      if (i % 2 === 0) return escapeHtml(part);
      if (/[{}@]/.test(part) || part.includes('*/')) return '<code>' + escapeHtml(part) + '</code>';
      return '{@code ' + part + '}';
    })
    .join('');
}

/** Converte a descrição (Markdown simples, pt-BR) em linhas de Javadoc. */
function docLines(text) {
  if (!text) return [];
  const paragraphs = String(text).trim().split(/\n\s*\n/);
  const lines = [];
  paragraphs.forEach((paragraph, i) => {
    if (i > 0) lines.push('', '<p>');
    for (const line of paragraph.split('\n')) lines.push(inlineMarkdown(line.trim()));
  });
  return lines;
}

function ensurePeriod(lines) {
  if (lines.length === 0) return lines;
  const copy = lines.slice();
  const last = copy[copy.length - 1];
  if (!/[.!?:]$/.test(last) && !/>$/.test(last)) copy[copy.length - 1] = last + '.';
  return copy;
}

function javadoc(indent, lines) {
  const out = [indent + '/**'];
  for (const line of lines) out.push(line === '' ? indent + ' *' : indent + ' * ' + line);
  out.push(indent + ' */');
  return out.join('\n');
}

// ---------------------------------------------------------------------------
// Modelo intermediário

/** @type {Map<string, any>} nome -> classe ou enum de topo */
const types = new Map();
/** Schemas de lista no topo: nome -> tipo Java da lista. */
const arrayAliases = new Map();

function registerType(name, def) {
  if (types.has(name)) throw new Error(`Nome de tipo duplicado: ${name}. Ajuste o gerador.`);
  if (name !== def.schemaName && schemas[name]) {
    throw new Error(`O nome gerado ${name} colide com um schema do contrato.`);
  }
  types.set(name, def);
}

function refName(ref) {
  const prefix = '#/components/schemas/';
  if (!ref.startsWith(prefix)) throw new Error(`$ref não suportado: ${ref}`);
  const name = ref.slice(prefix.length);
  if (!schemas[name]) throw new Error(`$ref aponta para schema inexistente: ${ref}`);
  return name;
}

function normalizeType(schema) {
  let type = schema.type;
  let nullable = schema.nullable === true;
  if (Array.isArray(type)) {
    nullable = nullable || type.includes('null');
    const rest = type.filter((t) => t !== 'null');
    if (rest.length !== 1) throw new Error(`Tipo com mais de uma opção não suportado: ${JSON.stringify(type)}`);
    type = rest[0];
  }
  if (!type && (schema.properties || schema.allOf)) type = 'object';
  return { type, nullable };
}

/**
 * Resolve o tipo Java de um schema de propriedade.
 * @param owner classe dona (para objetos e enums inline)
 * @param propName nome da propriedade (para nomear tipos inline)
 * @param inArray se o schema é item de lista
 */
function resolveType(schema, owner, propName, inArray = false) {
  if (schema.$ref) {
    const name = refName(schema.$ref);
    if (arrayAliases.has(name)) return arrayAliases.get(name);
    return { java: name, imports: [] };
  }
  const { type } = normalizeType(schema);
  if (schema.enum) {
    if (type !== 'string') throw new Error(`Enum de tipo ${type} não suportado (${owner.name}.${propName}).`);
    const nestedName = pascal(inArray ? singular(propName) : propName);
    if (owner.nestedEnums.some((e) => e.name === nestedName)) throw new Error(`Enum aninhado duplicado: ${owner.name}.${nestedName}`);
    if (nestedName === owner.name) throw new Error(`Enum aninhado com o mesmo nome da classe: ${nestedName}`);
    owner.nestedEnums.push(buildEnum(nestedName, schema, `${owner.name}.${propName}`));
    return { java: nestedName, imports: [] };
  }
  switch (type) {
    case 'string':
      return { java: 'String', imports: [] };
    case 'integer':
      return { java: schema.format === 'int64' ? 'Long' : 'Integer', imports: [] };
    case 'number':
      return { java: 'BigDecimal', imports: ['java.math.BigDecimal'] };
    case 'boolean':
      return { java: 'Boolean', imports: [] };
    case 'array': {
      if (!schema.items) throw new Error(`Lista sem items: ${owner.name}.${propName}`);
      const item = resolveType(schema.items, owner, propName, true);
      return { java: `List<${item.java}>`, imports: ['java.util.List', ...item.imports] };
    }
    case 'object': {
      if (!schema.properties && !schema.allOf) {
        return { java: 'Map<String, Object>', imports: ['java.util.Map'] };
      }
      const className = owner.name + pascal(inArray ? singular(propName) : propName);
      buildClass(className, schema, {
        schemaName: owner.schemaName,
        origin: `${owner.schemaName}${owner.path ? '.' + owner.path : ''}.${propName}${inArray ? '[]' : ''}`,
        path: `${owner.path ? owner.path + '.' : ''}${propName}${inArray ? '[]' : ''}`,
        parentName: owner.name,
        propName,
        inArray,
      });
      return { java: className, imports: [] };
    }
    default:
      throw new Error(`Tipo não suportado em ${owner.name}.${propName}: ${JSON.stringify(schema.type)}`);
  }
}

function buildEnum(name, schema, origin) {
  const values = schema.enum.map((value) => ({ value: String(value), constant: enumConstant(value) }));
  const seen = new Set();
  for (const v of values) {
    if (seen.has(v.constant)) throw new Error(`Constantes de enum repetidas em ${origin}: ${v.constant}`);
    if (v.constant === 'UNKNOWN') throw new Error(`O valor UNKNOWN é reservado pelo gerador (${origin}).`);
    seen.add(v.constant);
  }
  return { kind: 'enum', name, description: schema.description, defaultValue: schema.default, values, origin };
}

function buildClass(name, schema, info) {
  const def = {
    kind: 'class',
    name,
    schemaName: info.schemaName,
    origin: info.origin,
    path: info.path ?? '',
    parentName: info.parentName,
    propName: info.propName,
    inArray: info.inArray,
    description: schema.description,
    extendsName: null,
    properties: [],
    nestedEnums: [],
    imports: new Set(),
  };
  registerType(name, def);

  let propertySources = [{ properties: schema.properties ?? {}, required: schema.required ?? [] }];
  if (schema.allOf) {
    const refs = schema.allOf.filter((s) => s.$ref);
    const inline = schema.allOf.filter((s) => !s.$ref);
    propertySources = inline.map((s) => ({ properties: s.properties ?? {}, required: s.required ?? [] }));
    if (refs.length === 1 && !arrayAliases.has(refName(refs[0].$ref))) {
      def.extendsName = refName(refs[0].$ref);
    } else {
      for (const r of refs) {
        const target = schemas[refName(r.$ref)];
        propertySources.unshift({ properties: target.properties ?? {}, required: target.required ?? [] });
      }
    }
    if (schema.properties) propertySources.push({ properties: schema.properties, required: schema.required ?? [] });
  }

  for (const source of propertySources) {
    for (const [propName, propSchema] of Object.entries(source.properties)) {
      if (def.properties.some((p) => p.name === propName)) throw new Error(`Campo repetido em ${name}: ${propName}`);
      const resolved = resolveType(propSchema, def, propName);
      resolved.imports.forEach((i) => def.imports.add(i));
      const ident = javaIdentifier(propName);
      const getter = 'get' + pascal(ident);
      if (OBJECT_METHODS.has(getter) || OBJECT_METHODS.has(ident)) throw new Error(`Campo ${name}.${propName} colide com método de Object.`);
      const { nullable } = propSchema.$ref ? { nullable: false } : normalizeType(propSchema);
      def.properties.push({
        name: propName,
        ident,
        javaType: resolved.java,
        description: propSchema.description,
        required: source.required.includes(propName),
        nullable,
        defaultValue: propSchema.default,
        redacted: (REDACTED_IN_TO_STRING[name] ?? []).includes(propName),
      });
    }
  }
  return def;
}

// Primeiro os schemas de lista no topo, para que $ref a eles já resolva para List<...>.
for (const [name, schema] of Object.entries(schemas)) {
  const { type } = normalizeType(schema);
  if (type === 'array') {
    const items = schema.items;
    if (!items) throw new Error(`Schema de lista sem items: ${name}`);
    if (items.$ref) {
      arrayAliases.set(name, { java: `List<${refName(items.$ref)}>`, imports: ['java.util.List'] });
    } else {
      const itemName = name + 'Item';
      arrayAliases.set(name, { java: `List<${itemName}>`, imports: ['java.util.List'] });
    }
  }
}

for (const [name, schema] of Object.entries(schemas)) {
  const { type } = normalizeType(schema);
  if (schema.enum) {
    registerType(name, { ...buildEnum(name, schema, name), schemaName: name });
  } else if (type === 'array') {
    if (!schema.items.$ref) {
      const itemsSchema = { ...schema.items };
      const listDescription = schema.description ? ` ${schema.description}` : '';
      itemsSchema.description =
        (schema.items.description ? schema.items.description + '\n\n' : '') +
        `Item da lista \`${name}\`, que a API devolve como array no topo.${listDescription}`;
      buildClass(name + 'Item', itemsSchema, { schemaName: name, origin: `${name}[]`, path: '[]' });
    }
  } else if (type === 'object') {
    buildClass(name, schema, { schemaName: name, origin: name, path: '' });
  } else {
    throw new Error(`Schema de topo não suportado: ${name} (${JSON.stringify(schema.type)})`);
  }
}

for (const [schemaName, fields] of Object.entries(REDACTED_IN_TO_STRING)) {
  const def = types.get(schemaName);
  if (!def || def.kind !== 'class') throw new Error(`REDACTED_IN_TO_STRING cita schema inexistente: ${schemaName}`);
  for (const f of fields) {
    if (!def.properties.some((p) => p.name === f)) throw new Error(`REDACTED_IN_TO_STRING cita campo inexistente: ${schemaName}.${f}`);
  }
}

// ---------------------------------------------------------------------------
// Renderização

// "Valor líquido" -> "valor líquido", mas "URL pública" e "CPF ou CNPJ" ficam como estão.
function lowerFirst(text) {
  return /^[A-ZÀ-Ý][a-zà-ÿ]/.test(text) ? text.charAt(0).toLowerCase() + text.slice(1) : text;
}

function propertyNotes(p) {
  const notes = [];
  if (p.required) notes.push('Obrigatório na requisição.');
  if (p.nullable) notes.push('A API pode devolver {@code null} neste campo.');
  if (p.defaultValue !== undefined) {
    const value = typeof p.defaultValue === 'string' ? `"${p.defaultValue}"` : JSON.stringify(p.defaultValue);
    if (p.initializer) {
      notes.push(`Começa com <code>${escapeHtml(value)}</code>, o padrão da documentação.`);
    } else {
      notes.push(`Padrão da API quando omitido: <code>${escapeHtml(value)}</code> (o SDK não preenche este valor).`);
    }
  }
  return notes;
}

/** Valor inicial do campo: só para boolean e enum com default no contrato. */
function initializerFor(def, p) {
  if (p.defaultValue === undefined || p.defaultValue === null) return null;
  if (p.javaType === 'Boolean') {
    if (typeof p.defaultValue !== 'boolean') throw new Error(`Default não booleano em ${def.name}.${p.name}`);
    return p.defaultValue ? 'Boolean.TRUE' : 'Boolean.FALSE';
  }
  const nested = def.nestedEnums.find((e) => e.name === p.javaType);
  const top = types.get(p.javaType);
  const enumDef = nested ?? (top && top.kind === 'enum' ? top : null);
  if (enumDef) {
    const match = enumDef.values.find((v) => v.value === String(p.defaultValue));
    if (!match) throw new Error(`Default "${p.defaultValue}" não existe no enum de ${def.name}.${p.name}`);
    return `${p.javaType}.${match.constant}`;
  }
  return null;
}

function propertyDocLines(p, verb) {
  const lines = [];
  const desc = ensurePeriod(docLines(p.description));
  if (desc.length > 0) {
    lines.push(`${verb} o campo {@code ${p.name}}: ${lowerFirst(desc[0])}`, ...desc.slice(1));
  } else {
    lines.push(`${verb} o campo {@code ${p.name}}.`);
  }
  const notes = propertyNotes(p);
  if (notes.length > 0) lines.push('', '<p>' + notes.join(' '));
  return lines;
}

function renderEnum(def, indent, nested) {
  const i1 = indent + INDENT;
  const i2 = i1 + INDENT;
  const out = [];
  const lines = ensurePeriod(docLines(def.description));
  if (lines.length === 0) lines.push(nested ? `Valores aceitos em {@code ${def.origin}}.` : `Enum {@code ${def.name}} da API ParceleCart.`);
  if (def.defaultValue !== undefined) lines.push('', `<p>Padrão da API quando omitido: {@code ${def.defaultValue}}.`);
  lines.push('', '<p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.');
  out.push(javadoc(indent, lines));
  out.push(`${indent}public enum ${def.name} implements ApiEnum {`);
  for (const v of def.values) {
    out.push(javadoc(i1, [`Valor <code>${escapeHtml(JSON.stringify(v.value))}</code> na API.`]));
    out.push(`${i1}${v.constant}(${JSON.stringify(v.value)}),`);
    out.push('');
  }
  out.push(
    javadoc(i1, [
      'Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).',
      'Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.',
    ]),
  );
  out.push(`${i1}UNKNOWN(null);`);
  out.push('');
  out.push(`${i1}private final String value;`);
  out.push('');
  out.push(`${i1}${def.name}(String value) {`);
  out.push(`${i2}this.value = value;`);
  out.push(`${i1}}`);
  out.push('');
  out.push(
    javadoc(i1, [
      'Devolve o texto exato usado pela API.',
      '',
      '@return o valor na API, ou {@code null} para {@link #UNKNOWN}',
    ]),
  );
  out.push(`${i1}@Override`);
  out.push(`${i1}@JsonValue`);
  out.push(`${i1}public String getValue() {`);
  out.push(`${i2}return value;`);
  out.push(`${i1}}`);
  out.push('');
  out.push(
    javadoc(i1, [
      'Converte o texto da API no valor do enum. Texto desconhecido vira {@link #UNKNOWN}, para a',
      'resposta continuar legível quando a API ganhar valores novos.',
      '',
      '@param value texto recebido da API',
      '@return o valor correspondente, {@link #UNKNOWN} se o texto não for conhecido, ou {@code null} se',
      '    {@code value} for {@code null}',
    ]),
  );
  out.push(`${i1}@JsonCreator`);
  out.push(`${i1}public static ${def.name} fromValue(String value) {`);
  out.push(`${i2}if (value == null) {`);
  out.push(`${i2}${INDENT}return null;`);
  out.push(`${i2}}`);
  out.push(`${i2}for (${def.name} candidate : values()) {`);
  out.push(`${i2}${INDENT}if (value.equals(candidate.value)) {`);
  out.push(`${i2}${INDENT}${INDENT}return candidate;`);
  out.push(`${i2}${INDENT}}`);
  out.push(`${i2}}`);
  out.push(`${i2}return UNKNOWN;`);
  out.push(`${i1}}`);
  out.push('');
  out.push(
    javadoc(i1, [
      'Devolve o texto usado pela API (ou {@code UNKNOWN} para {@link #UNKNOWN}).',
      '',
      '@return o texto do valor',
    ]),
  );
  out.push(`${i1}@Override`);
  out.push(`${i1}public String toString() {`);
  out.push(`${i2}return value != null ? value : name();`);
  out.push(`${i1}}`);
  out.push(`${indent}}`);
  return out.join('\n');
}

function classDocLines(def) {
  const lines = [];
  const desc = ensurePeriod(docLines(def.description));
  if (def.parentName) {
    const where = def.inArray ? `Item da lista {@code ${def.propName}}` : `Objeto {@code ${def.propName}}`;
    lines.push(`${where} de {@link ${def.parentName}}.`);
    if (desc.length > 0) lines.push('', '<p>', ...desc);
  } else if (desc.length > 0) {
    lines.push(...desc);
  } else if (def.extendsName) {
    const own = def.properties.map((p) => `{@code ${p.name}}`).join(', ');
    lines.push(`Modelo {@code ${def.name}} da API ParceleCart: um {@link ${def.extendsName}} com ${own || 'os mesmos campos'}.`);
  } else {
    lines.push(`Modelo {@code ${def.name}} da API ParceleCart.`);
  }
  lines.push('', `<p>Gerado a partir de {@code ${def.origin}} em {@code openapi/openapi.json}.`);
  return lines;
}

function toStringExpr(p, access) {
  return p.redacted ? `(${access} == null ? "null" : "***")` : access;
}

function renderClass(def) {
  const i1 = INDENT;
  const i2 = INDENT + INDENT;
  const base = def.extendsName ? types.get(def.extendsName) : null;
  const imports = new Set(def.imports);
  imports.add('com.fasterxml.jackson.annotation.JsonAutoDetect');
  imports.add('com.fasterxml.jackson.annotation.JsonIgnoreProperties');
  imports.add('com.fasterxml.jackson.annotation.JsonInclude');
  if (def.properties.length > 0) imports.add('com.fasterxml.jackson.annotation.JsonProperty');
  imports.add('java.util.Objects');
  if (def.nestedEnums.length > 0) {
    imports.add('com.fasterxml.jackson.annotation.JsonCreator');
    imports.add('com.fasterxml.jackson.annotation.JsonValue');
  }
  if (base) base.imports.forEach((i) => imports.add(i));

  const out = [HEADER, `package ${PACKAGE};`, ''];
  const sorted = [...imports].sort((a, b) => {
    const ga = a.startsWith('java.') ? 1 : 0;
    const gb = b.startsWith('java.') ? 1 : 0;
    return ga - gb || a.localeCompare(b);
  });
  let lastGroup = null;
  for (const imp of sorted) {
    const group = imp.startsWith('java.') ? 'java' : 'other';
    if (lastGroup && group !== lastGroup) out.push('');
    out.push(`import ${imp};`);
    lastGroup = group;
  }
  out.push('');
  out.push(javadoc('', classDocLines(def)));
  out.push('@JsonInclude(JsonInclude.Include.NON_NULL)');
  out.push('@JsonIgnoreProperties(ignoreUnknown = true)');
  out.push('@JsonAutoDetect(');
  out.push(`${i2}fieldVisibility = JsonAutoDetect.Visibility.ANY,`);
  out.push(`${i2}getterVisibility = JsonAutoDetect.Visibility.NONE,`);
  out.push(`${i2}isGetterVisibility = JsonAutoDetect.Visibility.NONE,`);
  out.push(`${i2}setterVisibility = JsonAutoDetect.Visibility.NONE)`);
  out.push(`public class ${def.name}${base ? ' extends ' + base.name : ''} {`);

  for (const e of def.nestedEnums) {
    out.push('');
    out.push(renderEnum(e, i1, true));
  }

  for (const p of def.properties) {
    out.push('');
    out.push(`${i1}@JsonProperty("${p.name}")`);
    out.push(`${i1}private ${p.javaType} ${p.ident}${p.initializer ? ' = ' + p.initializer : ''};`);
  }

  out.push('');
  const preset = def.properties.filter((p) => p.initializer).map((p) => `{@code ${p.name}}`);
  out.push(
    javadoc(
      i1,
      preset.length > 0
        ? [
            `Cria um {@code ${def.name}} vazio; preencha com os setters.`,
            `Já começa com o padrão da documentação em ${preset.join(', ')}.`,
          ]
        : [`Cria um {@code ${def.name}} vazio; preencha com os setters.`],
    ),
  );
  out.push(`${i1}public ${def.name}() {`);
  out.push(`${i2}// Construtor vazio usado pelo Jackson e por quem monta a requisição.`);
  out.push(`${i1}}`);

  for (const p of def.properties) {
    const getter = 'get' + pascal(p.ident);
    const setter = 'set' + pascal(p.ident);
    out.push('');
    out.push(javadoc(i1, [...propertyDocLines(p, 'Devolve'), '', `@return o valor de {@code ${p.name}}, ou {@code null} se ausente`]));
    out.push(`${i1}public ${p.javaType} ${getter}() {`);
    out.push(`${i2}return ${p.ident};`);
    out.push(`${i1}}`);
    out.push('');
    out.push(javadoc(i1, [...propertyDocLines(p, 'Define'), '', `@param ${p.ident} o novo valor de {@code ${p.name}}`]));
    out.push(`${i1}public void ${setter}(${p.javaType} ${p.ident}) {`);
    out.push(`${i2}this.${p.ident} = ${p.ident};`);
    out.push(`${i1}}`);
    out.push('');
    out.push(
      javadoc(i1, [
        `Define o campo {@code ${p.name}} e devolve este objeto, para encadear chamadas.`,
        '',
        `@param ${p.ident} o novo valor de {@code ${p.name}}`,
        '@return este objeto',
      ]),
    );
    out.push(`${i1}public ${def.name} ${p.ident}(${p.javaType} ${p.ident}) {`);
    out.push(`${i2}this.${p.ident} = ${p.ident};`);
    out.push(`${i2}return this;`);
    out.push(`${i1}}`);
  }

  // Setters fluentes herdados devolvem o tipo da subclasse.
  if (base) {
    for (const p of base.properties) {
      out.push('');
      out.push(
        javadoc(i1, [
          `Define o campo {@code ${p.name}} (herdado de {@link ${base.name}}) e devolve este objeto.`,
          '',
          `@param ${p.ident} o novo valor de {@code ${p.name}}`,
          '@return este objeto',
        ]),
      );
      out.push(`${i1}@Override`);
      out.push(`${i1}public ${def.name} ${p.ident}(${p.javaType} ${p.ident}) {`);
      out.push(`${i2}super.${p.ident}(${p.ident});`);
      out.push(`${i2}return this;`);
      out.push(`${i1}}`);
    }
  }

  // equals
  out.push('');
  out.push(javadoc(i1, ['Compara campo a campo com outro objeto da mesma classe.', '', '@param o o outro objeto', '@return {@code true} se todos os campos forem iguais']));
  out.push(`${i1}@Override`);
  out.push(`${i1}public boolean equals(Object o) {`);
  out.push(`${i2}if (this == o) {`);
  out.push(`${i2}${INDENT}return true;`);
  out.push(`${i2}}`);
  if (base) {
    out.push(`${i2}if (!super.equals(o)) {`);
  } else {
    out.push(`${i2}if (o == null || getClass() != o.getClass()) {`);
  }
  out.push(`${i2}${INDENT}return false;`);
  out.push(`${i2}}`);
  if (def.properties.length === 0) {
    out.push(`${i2}return true;`);
  } else {
    out.push(`${i2}${def.name} other = (${def.name}) o;`);
    const comparisons = def.properties.map((p) => `Objects.equals(${p.ident}, other.${p.ident})`);
    out.push(`${i2}return ${comparisons.join(`\n${i2}${INDENT}${INDENT}&& `)};`);
  }
  out.push(`${i1}}`);

  // hashCode
  out.push('');
  out.push(javadoc(i1, ['Calcula o hash a partir de todos os campos.', '', '@return o hash deste objeto']));
  out.push(`${i1}@Override`);
  out.push(`${i1}public int hashCode() {`);
  const hashArgs = [...(base ? ['super.hashCode()'] : []), ...def.properties.map((p) => p.ident)];
  out.push(`${i2}return ${hashArgs.length > 0 ? `Objects.hash(${hashArgs.join(', ')})` : `${def.name}.class.hashCode()`};`);
  out.push(`${i1}}`);

  // toString
  out.push('');
  const hasRedacted = [...def.properties, ...(base ? base.properties : [])].some((p) => p.redacted);
  out.push(
    javadoc(i1, [
      'Representação em texto para depuração.' + (hasRedacted ? ' Dados sensíveis aparecem como {@code ***}.' : ''),
      '',
      '@return os campos deste objeto em texto',
    ]),
  );
  out.push(`${i1}@Override`);
  out.push(`${i1}public String toString() {`);
  const parts = [
    ...(base ? base.properties.map((p) => ({ p, access: 'get' + pascal(p.ident) + '()' })) : []),
    ...def.properties.map((p) => ({ p, access: p.ident })),
  ];
  if (parts.length === 0) {
    out.push(`${i2}return "${def.name}{}";`);
  } else {
    out.push(`${i2}return "${def.name}{"`);
    parts.forEach(({ p, access }, idx) => {
      const prefix = idx === 0 ? '' : ', ';
      out.push(`${i2}${INDENT}${INDENT}+ "${prefix}${p.name}=" + ${toStringExpr(p, access)}`);
    });
    out.push(`${i2}${INDENT}${INDENT}+ "}";`);
  }
  out.push(`${i1}}`);
  out.push('}');
  return out.join('\n') + '\n';
}

function renderTopEnum(def) {
  return [
    HEADER,
    `package ${PACKAGE};`,
    '',
    'import com.fasterxml.jackson.annotation.JsonCreator;',
    'import com.fasterxml.jackson.annotation.JsonValue;',
    '',
    renderEnum(def, '', false),
    '',
  ].join('\n');
}

function renderApiEnum() {
  return [
    HEADER,
    `package ${PACKAGE};`,
    '',
    '/**',
    ' * Implementada por todos os enums da API. Cada valor guarda o texto exato da API; o valor',
    ' * {@code UNKNOWN} representa um texto que esta versão do SDK ainda não conhece.',
    ' *',
    ' * <p>{@code UNKNOWN} só aparece em respostas. O SDK recusa enviá-lo numa requisição',
    ' * ({@link IllegalArgumentException} antes de chamar a API). Com um {@code ObjectMapper} próprio,',
    ' * ele é escrito como {@code null}, para que repassar uma resposta não quebre.',
    ' */',
    'public interface ApiEnum {',
    '',
    '    /**',
    '     * Devolve o texto exato usado pela API.',
    '     *',
    '     * @return o valor na API, ou {@code null} para {@code UNKNOWN}',
    '     */',
    '    String getValue();',
    '}',
    '',
  ].join('\n');
}

function renderPackageInfo() {
  return [
    HEADER,
    '',
    '/**',
    ' * Modelos da API ParceleCart, gerados a partir de {@code openapi/openapi.json}.',
    ' *',
    ' * <p>Os campos têm o mesmo nome e a mesma unidade da API (centavos onde a documentação diz',
    ' * centavos). Datas e horas são texto no formato da documentação. Campos desconhecidos nas',
    ' * respostas são ignorados, e valores de enum desconhecidos chegam como {@code UNKNOWN}.',
    ' */',
    `package ${PACKAGE};`,
    '',
  ].join('\n');
}

for (const def of types.values()) {
  if (def.kind !== 'class') continue;
  for (const p of def.properties) p.initializer = initializerFor(def, p);
}

const files = new Map();
files.set('package-info.java', renderPackageInfo());
if (types.has('ApiEnum')) throw new Error('O schema ApiEnum colide com a interface gerada.');
files.set('ApiEnum.java', renderApiEnum());
for (const def of types.values()) {
  files.set(`${def.name}.java`, def.kind === 'enum' ? renderTopEnum(def) : renderClass(def));
}

// ---------------------------------------------------------------------------
// Escrita ou conferência

const existing = existsSync(OUT_DIR) ? readdirSync(OUT_DIR).filter((f) => f.endsWith('.java')) : [];
const stale = existing.filter((f) => !files.has(f));

if (process.argv.includes('--check')) {
  const problems = [];
  for (const [file, content] of files) {
    const path = join(OUT_DIR, file);
    if (!existsSync(path)) problems.push(`faltando: ${file}`);
    else if (readFileSync(path, 'utf8') !== content) problems.push(`desatualizado: ${file}`);
  }
  for (const file of stale) problems.push(`sobrando: ${file}`);
  if (problems.length > 0) {
    console.error('Os modelos Java não batem com openapi/openapi.json:');
    for (const p of problems) console.error('  - ' + p);
    console.error('Rode: node java/scripts/generate-models.mjs');
    process.exit(1);
  }
  console.log(`Modelos Java em dia (${files.size} arquivos).`);
} else {
  mkdirSync(OUT_DIR, { recursive: true });
  for (const file of stale) unlinkSync(join(OUT_DIR, file));
  for (const [file, content] of files) writeFileSync(join(OUT_DIR, file), content);
  const classes = [...types.values()].filter((t) => t.kind === 'class').length;
  const enums = [...types.values()].filter((t) => t.kind === 'enum').length;
  console.log(`Gerados ${files.size} arquivos em ${OUT_DIR} (${classes} classes, ${enums} enums${stale.length ? `, ${stale.length} removidos` : ''}).`);
}
