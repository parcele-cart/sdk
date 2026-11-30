#!/usr/bin/env node
// Gera delphi/src/ParceleCart.Models.pas a partir de openapi/openapi.json.
// Sem dependências: só Node 18+.
//
// Uso (de qualquer pasta):
//   node delphi/scripts/generate-models.mjs           # (re)gera o arquivo
//   node delphi/scripts/generate-models.mjs --check   # só confere; sai com 1 se estiver desatualizado
//
// O arquivo gerado fica versionado, para quem compila em Delphi não precisar de Node.
//
// Regras de geração (Delphi 7 até 12, um só código):
// - Cada schema de objeto vira um RECORD SEM MÉTODOS chamado T<Schema>, com
//   campos com o MESMO nome da API. Exceção: palavra reservada do Delphi ganha
//   "_" no fim (type -> type_); o nome no JSON continua o da API.
// - Objeto inline vira record T<Pai><Propriedade>. Item inline de lista usa o
//   singular da propriedade (edges -> ...Edge) ou o sufixo Item quando a
//   propriedade não termina em "s" (body -> ...BodyItem).
// - Lista de records vira um tipo nomeado T<Item>Array = array of T<Item>.
//   Lista de textos vira TParceleCartStringArray. Schema de lista no topo
//   (ReceivableMonthly) vira T<Schema> = array of T<Schema>Item.
// - allOf é achatado (Order = campos de OrderInput + id).
// - Enum (de componente ou inline) vira constantes de texto <Enum>_<VALOR>.
//   O campo continua string: valor novo da API passa sem quebrar.
// - integer -> Integer (Int64 quando format é int64); number -> Currency;
//   boolean -> Boolean; string (qualquer formato, datas inclusive) -> string.
//   type ["string","null"] vira string (nulo fica vazio).
// - Número ou booleano OPCIONAL ganha uma flag HasXxx: Boolean. Obrigatório
//   (lista "required" do schema) não tem flag e sempre vai no JSON.
// - Na escrita: texto vazio, lista vazia, objeto sem campo preenchido e
//   HasXxx = False não vão no JSON.
// - Para cada record: NewXxx (registro zerado), XxxToJson e JsonToXxx.
// - Padrões da API ("default" no openapi.json), como no SDK C#: NewXxx
//   preenche só campos OBRIGATÓRIOS com padrão na própria propriedade, e só
//   booleano ou texto/enum (ex.: showPixOnPDF = True, paymentMethod =
//   CREDIT_CARD). Padrão numérico (installment = 18) nunca é aplicado.
//   Campo opcional com padrão não é preenchido: texto não tem flag HasXxx e
//   iria no JSON sem o usuário pedir; a API já aplica o padrão quando o campo
//   não vem. Record que contém outro record com padrão chama o NewXxx dele.
//   JsonToXxx (leitura) continua mostrando só o que veio na resposta.
//   Para cada lista: XxxArrayToJson e JsonToXxxArray.
// - Parâmetros de consulta de listPaymentLinks e listSales viram
//   TListPaymentLinksParams e TListSalesParams, com NewXxx e XxxToQuery.
// - O arquivo gerado é ASCII puro (o Delphi 7 não lê UTF-8): acentos das
//   descrições são removidos nos comentários e viram #nnn nos textos.
//
// Para trocar a biblioteca de JSON: mude ADAPTER (nomes das funções de
// ParceleCart.Json.pas que o código gerado chama).

import { readFileSync, writeFileSync, existsSync } from 'node:fs';
import { dirname, resolve, relative } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const SPEC_PATH = resolve(HERE, '../../openapi/openapi.json');
const OUT_PATH = resolve(HERE, '../src/ParceleCart.Models.pas');
const EOL = '\r\n';
const INDENT = '  ';

/** Funções do adaptador de JSON (ParceleCart.Json.pas) chamadas pelo código gerado. */
const ADAPTER = {
  units: ['ParceleCart.Text', 'ParceleCart.Json'],
  jsonType: 'TParceleCartJson',
  stringArrayType: 'TParceleCartStringArray',
  newObject: 'JsonNewObject',
  newArray: 'JsonNewArray',
  putString: 'JsonPutString',
  putStringArray: 'JsonPutStringArray',
  putValue: 'JsonPutValue',
  appendValue: 'JsonAppendValue',
  put: { integer: 'JsonPutInteger', int64: 'JsonPutInt64', currency: 'JsonPutCurrency', boolean: 'JsonPutBoolean' },
  isObject: 'JsonIsObject',
  member: 'JsonMember',
  getString: 'JsonGetString',
  getStringArray: 'JsonGetStringArray',
  get: { integer: 'JsonGetInteger', int64: 'JsonGetInt64', currency: 'JsonGetCurrency', boolean: 'JsonGetBoolean' },
  arrayCount: 'JsonArrayCount',
  arrayItem: 'JsonArrayItem',
  queryAdd: 'ParceleCartQueryAdd',
  intToText: 'ParceleCartIntToText',
};

/** Operações cujos parâmetros de consulta viram um record de filtros. */
const QUERY_PARAMS = [
  { operationId: 'listPaymentLinks', name: 'ListPaymentLinksParams', description: 'Filtros de PaymentLinks.List (mesmos nomes da documentacao).' },
  { operationId: 'listSales', name: 'ListSalesParams', description: 'Filtros de Sales.List (mesmos nomes da documentacao).' },
];

const PASCAL_TYPES = { string: 'string', integer: 'Integer', int64: 'Int64', currency: 'Currency', boolean: 'Boolean' };

// Palavras reservadas e diretivas que não servem como nome de campo de record no Delphi 7+.
const RESERVED = new Set(
  ('and array as asm begin case class const constructor destructor dispinterface div do downto else end except ' +
    'exports file finalization finally for function goto if implementation in inherited initialization inline ' +
    'interface is label library mod nil not object of or out packed procedure program property raise record ' +
    'repeat resourcestring set shl shr string then threadvar to try type unit until uses var while with xor ' +
    'private protected public published automated strict operator at on absolute')
    .split(' '),
);

const spec = JSON.parse(readFileSync(SPEC_PATH, 'utf8'));
const schemas = spec.components?.schemas ?? {};
const componentParams = spec.components?.parameters ?? {};

// ---------------------------------------------------------------------------
// Texto

function upperFirst(name) {
  return name.charAt(0).toUpperCase() + name.slice(1);
}

function singular(name) {
  if (/ies$/.test(name)) return name.slice(0, -3) + 'y';
  if (/[^s]s$/.test(name)) return name.slice(0, -1);
  return name + 'Item';
}

function stripAccents(text) {
  return text.normalize('NFD').replace(/[̀-ͯ]/g, '');
}

/** Texto ASCII para comentário. */
function asciiComment(text) {
  const plain = stripAccents(String(text ?? ''))
    .replace(/[‘’]/g, "'")
    .replace(/[“”]/g, '"')
    .replace(/[–—]/g, '-')
    .replace(/\s+/g, ' ')
    .trim();
  if (/[^\x20-\x7e]/.test(plain)) throw new Error(`Descrição com caractere que não vira ASCII: ${JSON.stringify(text)}`);
  return plain;
}

function xmlEscape(text) {
  return text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function withPeriod(text) {
  if (!text) return text;
  return /[.!?:]$/.test(text) ? text : text + '.';
}

/** Comentário de documentação /// <summary> em uma linha. */
function summary(indent, text) {
  const body = withPeriod(asciiComment(text));
  return body ? `${indent}/// <summary>${xmlEscape(body)}</summary>` : null;
}

/** Literal de texto do Delphi: ASCII entre aspas, o resto como #nnn (Latin-1). */
function pasString(value) {
  let out = '';
  let open = false;
  for (const ch of String(value)) {
    const code = ch.codePointAt(0);
    if (code >= 0x20 && code <= 0x7e) {
      if (!open) {
        out += "'";
        open = true;
      }
      out += ch === "'" ? "''" : ch;
    } else {
      if (code > 0xff) throw new Error(`Caractere fora do Latin-1 em texto: ${JSON.stringify(value)}`);
      if (open) {
        out += "'";
        open = false;
      }
      out += '#' + code;
    }
  }
  if (open) out += "'";
  return out || "''";
}

function pasIdentifier(name, where) {
  if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(name)) {
    throw new Error(`Nome que não é identificador Delphi válido: "${name}" (${where}). Ajuste o gerador.`);
  }
  return RESERVED.has(name.toLowerCase()) ? name + '_' : name;
}

function enumConstantSuffix(value) {
  const plain = stripAccents(String(value)).replace(/[^A-Za-z0-9]+/g, '_').replace(/^_+|_+$/g, '');
  if (!plain) throw new Error(`Não foi possível criar um nome de constante para o valor "${value}".`);
  return plain;
}

// ---------------------------------------------------------------------------
// Modelo intermediário

/** @type {{name:string, description?:string, values:string[], source:string}[]} */
const enums = [];
const enumNames = new Set();
/** @type {Map<string, any>} nome (sem T) -> record */
const records = new Map();
/** nome do record do item -> nome do tipo lista (com T) */
const arrayTypes = new Map();
/** Schemas de lista no topo: nome do schema -> nome do record do item. */
const topArrays = new Map();
const allTypeNames = new Set();

function claimTypeName(name, where) {
  const key = name.toLowerCase();
  if (allTypeNames.has(key)) throw new Error(`Nome de tipo duplicado: ${name} (${where}). Ajuste o gerador.`);
  allTypeNames.add(key);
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

function isEnumSchema(schema) {
  return Array.isArray(schema.enum);
}

function registerEnum(name, schema, source) {
  if (enumNames.has(name.toLowerCase())) throw new Error(`Enum duplicado: ${name}`);
  enumNames.add(name.toLowerCase());
  const { type } = normalizeType(schema);
  if (type !== 'string') throw new Error(`Enum de tipo ${type} não suportado (${source}).`);
  const seen = new Set();
  for (const value of schema.enum) {
    const key = enumConstantSuffix(value).toLowerCase();
    if (seen.has(key)) throw new Error(`Valores de enum que viram a mesma constante em ${name}: ${value}`);
    seen.add(key);
  }
  enums.push({ name, description: schema.description, values: schema.enum.map(String), source });
  return name;
}

function arrayTypeFor(itemRecord) {
  if (!arrayTypes.has(itemRecord)) {
    const name = `T${itemRecord}Array`;
    claimTypeName(name, `lista de ${itemRecord}`);
    arrayTypes.set(itemRecord, name);
  }
  return arrayTypes.get(itemRecord);
}

/** Achata allOf/propriedades: devolve { properties, required, description }. */
function flattenObject(schema, where) {
  if (schema.allOf) {
    const properties = {};
    const required = [];
    let description = schema.description;
    for (const part of schema.allOf) {
      const resolved = part.$ref ? schemas[refName(part.$ref)] : part;
      const flat = flattenObject(resolved, where);
      for (const [key, value] of Object.entries(flat.properties)) {
        if (properties[key]) throw new Error(`Propriedade repetida no allOf de ${where}: ${key}`);
        properties[key] = value;
      }
      required.push(...flat.required);
      description = description ?? flat.description;
    }
    return { properties, required, description };
  }
  return { properties: schema.properties ?? {}, required: schema.required ?? [], description: schema.description };
}

/** Registra um record a partir de um schema de objeto. */
function buildRecord(name, schema, source) {
  if (records.has(name)) return name;
  claimTypeName(`T${name}`, source);
  const flat = flattenObject(schema, name);
  const record = { name, description: flat.description, fields: [], source, deps: [] };
  records.set(name, record);
  const used = new Set();
  const take = (identifier, where) => {
    const key = identifier.toLowerCase();
    if (used.has(key)) throw new Error(`Campo repetido (o Delphi não diferencia maiúsculas) em ${name}: ${identifier} (${where})`);
    used.add(key);
  };
  for (const [prop, propSchema] of Object.entries(flat.properties)) {
    const pas = pasIdentifier(prop, `${name}.${prop}`);
    const required = flat.required.includes(prop);
    const field = resolveField(name, prop, propSchema);
    field.json = prop;
    field.pas = pas;
    field.required = required;
    field.hasFlag = ['integer', 'int64', 'currency', 'boolean'].includes(field.kind) && !required ? 'Has' + upperFirst(prop) : null;
    field.apiDefault = propSchema.default;
    field.initializer = defaultInitializer(field, required, propSchema, `${name}.${prop}`);
    if (field.hasFlag) take(field.hasFlag, `${name}.${prop}`);
    take(pas, `${name}.${prop}`);
    if (field.record) record.deps.push(field.record);
    record.fields.push(field);
  }
  if (record.fields.length === 0) throw new Error(`Objeto sem propriedades não suportado: ${name}`);
  return name;
}

/**
 * Resolve o tipo de uma propriedade.
 * kind: string | integer | int64 | currency | boolean | stringArray | record | recordArray
 */
function resolveField(owner, prop, schema) {
  const own = { description: schema.description };
  if (schema.$ref) {
    const name = refName(schema.$ref);
    const target = schemas[name];
    if (isEnumSchema(target)) {
      return { ...own, kind: 'string', enumName: name, description: own.description ?? target.description };
    }
    if (topArrays.has(name)) {
      const item = topArrays.get(name);
      return { ...own, kind: 'recordArray', record: item, arrayType: arrayTypes.get(item), description: own.description ?? target.description };
    }
    const { type } = normalizeType(target);
    if (type === 'object') {
      buildRecord(name, target, `#/components/schemas/${name}`);
      return { ...own, kind: 'record', record: name, description: own.description ?? target.description };
    }
    return { ...resolveField(owner, prop, target), description: own.description ?? target.description };
  }

  const { type, nullable } = normalizeType(schema);
  const base = { ...own, nullable };
  if (isEnumSchema(schema)) {
    const enumName = registerEnum(`${owner}${upperFirst(prop)}`, schema, `${owner}.${prop}`);
    return { ...base, kind: 'string', enumName };
  }
  switch (type) {
    case 'string':
      return { ...base, kind: 'string' };
    case 'integer':
      return { ...base, kind: schema.format === 'int64' ? 'int64' : 'integer' };
    case 'number':
      return { ...base, kind: 'currency' };
    case 'boolean':
      return { ...base, kind: 'boolean' };
    case 'object': {
      const name = buildRecord(`${owner}${upperFirst(prop)}`, schema, `${owner}.${prop}`);
      return { ...base, kind: 'record', record: name };
    }
    case 'array': {
      const items = schema.items ?? {};
      if (items.$ref) {
        const name = refName(items.$ref);
        const target = schemas[name];
        if (isEnumSchema(target)) return { ...base, kind: 'stringArray', enumName: name };
        const { type: itemType } = normalizeType(target);
        if (itemType === 'string') return { ...base, kind: 'stringArray' };
        if (itemType !== 'object') throw new Error(`Lista de ${itemType} não suportada (${owner}.${prop}).`);
        buildRecord(name, target, `#/components/schemas/${name}`);
        return { ...base, kind: 'recordArray', record: name, arrayType: arrayTypeFor(name) };
      }
      const { type: itemType } = normalizeType(items);
      if (itemType === 'string') {
        if (isEnumSchema(items)) {
          const enumName = registerEnum(`${owner}${upperFirst(singular(prop))}`, items, `${owner}.${prop}[]`);
          return { ...base, kind: 'stringArray', enumName };
        }
        return { ...base, kind: 'stringArray' };
      }
      if (itemType === 'object') {
        const name = buildRecord(`${owner}${upperFirst(singular(prop))}`, items, `${owner}.${prop}[]`);
        return { ...base, kind: 'recordArray', record: name, arrayType: arrayTypeFor(name) };
      }
      throw new Error(`Lista de ${itemType} não suportada (${owner}.${prop}).`);
    }
    default:
      throw new Error(`Tipo não suportado em ${owner}.${prop}: ${JSON.stringify(schema)}`);
  }
}

// 1) Listas no topo: o item vira record <Schema>Item e a lista se chama T<Schema>.
for (const [name, schema] of Object.entries(schemas)) {
  const { type } = normalizeType(schema);
  if (type !== 'array') continue;
  const items = schema.items ?? {};
  const itemName = items.$ref ? refName(items.$ref) : `${name}Item`;
  topArrays.set(name, itemName);
  if (arrayTypes.has(itemName)) throw new Error(`Lista de ${itemName} declarada duas vezes.`);
  claimTypeName(`T${name}`, `lista ${name}`);
  arrayTypes.set(itemName, `T${name}`);
}

// 2) Enums e records dos componentes, na ordem do contrato.
for (const [name, schema] of Object.entries(schemas)) {
  if (isEnumSchema(schema)) {
    registerEnum(name, schema, `#/components/schemas/${name}`);
    continue;
  }
  const { type } = normalizeType(schema);
  if (type === 'object') {
    buildRecord(name, schema, `#/components/schemas/${name}`);
  } else if (type === 'array') {
    const items = schema.items ?? {};
    if (items.$ref) {
      buildRecord(refName(items.$ref), schemas[refName(items.$ref)], `#/components/schemas/${refName(items.$ref)}`);
    } else {
      const itemSchema = { ...items, description: items.description ?? `Item de ${name}: ${schema.description ?? ''}`.trim() };
      buildRecord(topArrays.get(name), itemSchema, `#/components/schemas/${name}/items`);
    }
  } else {
    throw new Error(`Schema de topo não suportado: ${name} (${type})`);
  }
}

// 3) Records de parâmetros de consulta.
function findOperation(operationId) {
  for (const [path, item] of Object.entries(spec.paths ?? {})) {
    for (const [method, operation] of Object.entries(item)) {
      if (operation && operation.operationId === operationId) return { path, method, operation };
    }
  }
  throw new Error(`Operação não encontrada: ${operationId}`);
}

const paramRecords = [];
for (const def of QUERY_PARAMS) {
  const { operation } = findOperation(def.operationId);
  claimTypeName(`T${def.name}`, def.operationId);
  const fields = [];
  const used = new Set();
  for (const raw of operation.parameters ?? []) {
    let param = raw;
    if (raw.$ref) {
      const key = raw.$ref.replace('#/components/parameters/', '');
      param = componentParams[key];
      if (!param) throw new Error(`Parâmetro inexistente: ${raw.$ref}`);
    }
    if (param.in !== 'query') continue;
    const field = resolveField(def.name, param.name, param.schema ?? {});
    if (!['string', 'integer', 'int64'].includes(field.kind)) {
      throw new Error(`Parâmetro de consulta de tipo ${field.kind} não suportado: ${def.name}.${param.name}`);
    }
    field.json = param.name;
    field.pas = pasIdentifier(param.name, `${def.name}.${param.name}`);
    field.required = param.required === true;
    field.hasFlag = field.kind !== 'string' && !field.required ? 'Has' + upperFirst(param.name) : null;
    // Filtros: o padrão só vai para a documentação (nenhum é aplicado).
    field.apiDefault = (param.schema ?? {}).default;
    field.initializer = null;
    field.description = param.description ?? field.description;
    for (const id of [field.hasFlag, field.pas].filter(Boolean)) {
      if (used.has(id.toLowerCase())) throw new Error(`Campo repetido em ${def.name}: ${id}`);
      used.add(id.toLowerCase());
    }
    fields.push(field);
  }
  paramRecords.push({ name: def.name, description: def.description, fields });
}

// ---------------------------------------------------------------------------
// Ordem de declaração: dependências primeiro (o Delphi não aceita record
// declarado depois de quem o usa). Empate: ordem do contrato.

const ordered = [];
const state = new Map();
function visit(name, chain) {
  const s = state.get(name);
  if (s === 'done') return;
  if (s === 'visiting') throw new Error(`Ciclo entre records: ${[...chain, name].join(' -> ')}`);
  state.set(name, 'visiting');
  for (const dep of records.get(name).deps) visit(dep, [...chain, name]);
  state.set(name, 'done');
  ordered.push(name);
}
for (const name of records.keys()) visit(name, []);

/**
 * Valor inicial de NewXxx para um campo com "default" no contrato, ou null.
 * Só obrigatório, só padrão na própria propriedade (não herdado por $ref), só
 * booleano ou texto. Número nunca.
 */
function defaultInitializer(field, required, propSchema, where) {
  if (!required || propSchema.$ref || propSchema.default === undefined) return null;
  const value = propSchema.default;
  if (field.kind === 'boolean' && typeof value === 'boolean') return value ? 'True' : null;
  if (field.kind === 'string' && typeof value === 'string') {
    if (field.enumName) {
      const def = enums.find((e) => e.name === field.enumName);
      if (!def || !def.values.includes(value)) throw new Error(`Padrão "${value}" não está no enum ${field.enumName} (${where}).`);
      return `${field.enumName}_${enumConstantSuffix(value)}`;
    }
    return value === '' ? null : pasString(value);
  }
  return null;
}

/** Record (ou algum record dentro dele) tem campo com valor inicial? */
const defaultsCache = new Map();
function hasDefaults(name) {
  if (defaultsCache.has(name)) return defaultsCache.get(name);
  const result = records.get(name).fields.some((f) => f.initializer || (f.kind === 'record' && hasDefaults(f.record)));
  defaultsCache.set(name, result);
  return result;
}

/** Record tem campo gerenciado (string, lista)? Decide se NewXxx chama Finalize. */
const managedCache = new Map();
function isManaged(name) {
  if (managedCache.has(name)) return managedCache.get(name);
  const result = records.get(name).fields.some(
    (f) => f.kind === 'string' || f.kind === 'stringArray' || f.kind === 'recordArray' || (f.kind === 'record' && isManaged(f.record)),
  );
  managedCache.set(name, result);
  return result;
}

// ---------------------------------------------------------------------------
// Código Delphi

function fieldType(field) {
  switch (field.kind) {
    case 'stringArray':
      return ADAPTER.stringArrayType;
    case 'record':
      return `T${field.record}`;
    case 'recordArray':
      return field.arrayType;
    default:
      return PASCAL_TYPES[field.kind];
  }
}

function fieldDoc(field) {
  const parts = [];
  if (field.description) parts.push(withPeriod(asciiComment(field.description)));
  if (field.enumName) parts.push(`Valores em ${field.enumName}_*.`);
  if (field.nullable) parts.push('Pode vir nulo (fica vazio).');
  if (field.required) parts.push('Obrigatorio.');
  const value = field.apiDefault;
  if (value !== undefined && !(Array.isArray(value) && value.length === 0)) {
    const text = typeof value === 'string' ? value : JSON.stringify(value);
    parts.push(field.initializer ? `Padrao da API: ${text} (NewXxx ja preenche).` : `Padrao da API: ${text} (o SDK nao preenche).`);
  }
  return parts.join(' ');
}

/** Nome base das funções de lista: TOrderInputArray -> OrderInputArray; TReceivableMonthly -> ReceivableMonthly. */
function arrayBase(arrayType) {
  return arrayType.slice(1);
}

function renderEnums() {
  const lines = ['const'];
  for (const e of enums) {
    const doc = e.description ? ` ${withPeriod(asciiComment(e.description))}` : '';
    lines.push(`${INDENT}{ ${e.name}:${doc.replace(/[{}]/g, '')} }`);
    for (const value of e.values) {
      lines.push(`${INDENT}${e.name}_${enumConstantSuffix(value)} = ${pasString(value)};`);
    }
    lines.push('');
  }
  return lines;
}

function renderRecordType(record) {
  const lines = [];
  const doc = summary(INDENT, record.description ?? `Objeto ${record.name} da API`);
  if (doc) lines.push(doc);
  lines.push(`${INDENT}T${record.name} = record`);
  for (const field of record.fields) {
    if (field.hasFlag) {
      lines.push(summary(INDENT + INDENT, `True quando ${field.json} tem valor (veio na resposta ou deve ser enviado)`));
      lines.push(`${INDENT}${INDENT}${field.hasFlag}: Boolean;`);
    }
    const fdoc = fieldDoc(field);
    if (fdoc) lines.push(summary(INDENT + INDENT, fdoc));
    lines.push(`${INDENT}${INDENT}${field.pas}: ${fieldType(field)};`);
  }
  lines.push(`${INDENT}end;`);
  lines.push('');
  if (arrayTypes.has(record.name)) {
    const arrayType = arrayTypes.get(record.name);
    lines.push(summary(INDENT, `Lista de T${record.name}`));
    lines.push(`${INDENT}${arrayType} = array of T${record.name};`);
    lines.push('');
  }
  return lines;
}

function renderParamsType(record) {
  const lines = [];
  lines.push(summary(INDENT, record.description));
  lines.push(`${INDENT}T${record.name} = record`);
  for (const field of record.fields) {
    if (field.hasFlag) {
      lines.push(summary(INDENT + INDENT, `True quando ${field.json} deve ir na consulta`));
      lines.push(`${INDENT}${INDENT}${field.hasFlag}: Boolean;`);
    }
    const fdoc = fieldDoc(field);
    if (fdoc) lines.push(summary(INDENT + INDENT, fdoc));
    lines.push(`${INDENT}${INDENT}${field.pas}: ${fieldType(field)};`);
  }
  lines.push(`${INDENT}end;`);
  lines.push('');
  return lines;
}

function recordSignatures(record) {
  const n = record.name;
  return [
    `function New${n}: T${n};`,
    `function ${n}ToJson(const AValue: T${n}): ${ADAPTER.jsonType};`,
    `function JsonTo${n}(AJson: ${ADAPTER.jsonType}): T${n};`,
  ];
}

function arraySignatures(arrayType, itemRecord) {
  const base = arrayBase(arrayType);
  return [
    `function ${base}ToJson(const AValue: ${arrayType}): ${ADAPTER.jsonType};`,
    `function JsonTo${base}(AJson: ${ADAPTER.jsonType}): ${arrayType};`,
  ];
}

function paramsSignatures(record) {
  const n = record.name;
  return [`function New${n}: T${n};`, `function ${n}ToQuery(const AValue: T${n}): string;`];
}

function renderNew(name, managed, fields = []) {
  const lines = [`function New${name}: T${name};`, 'begin'];
  if (managed) lines.push(`${INDENT}Finalize(Result);`);
  lines.push(`${INDENT}FillChar(Result, SizeOf(Result), 0);`);
  const sets = [];
  for (const f of fields) {
    if (f.initializer) sets.push(`${INDENT}Result.${f.pas} := ${f.initializer};`);
    else if (f.kind === 'record' && hasDefaults(f.record)) sets.push(`${INDENT}Result.${f.pas} := New${f.record};`);
  }
  if (sets.length) lines.push(`${INDENT}{ Padroes da API (openapi.json). }`, ...sets);
  lines.push('end;', '');
  return lines;
}

function renderToJson(record) {
  const n = record.name;
  const lines = [`function ${n}ToJson(const AValue: T${n}): ${ADAPTER.jsonType};`, 'begin', `${INDENT}Result := ${ADAPTER.newObject};`, `${INDENT}try`];
  const I2 = INDENT + INDENT;
  for (const f of record.fields) {
    const name = pasString(f.json);
    const value = `AValue.${f.pas}`;
    switch (f.kind) {
      case 'string':
        lines.push(`${I2}${ADAPTER.putString}(Result, ${name}, ${value});`);
        break;
      case 'stringArray':
        lines.push(`${I2}${ADAPTER.putStringArray}(Result, ${name}, ${value});`);
        break;
      case 'record':
        lines.push(`${I2}${ADAPTER.putValue}(Result, ${name}, ${f.record}ToJson(${value}));`);
        break;
      case 'recordArray':
        lines.push(`${I2}${ADAPTER.putValue}(Result, ${name}, ${arrayBase(f.arrayType)}ToJson(${value}));`);
        break;
      default: {
        const has = f.hasFlag ? `AValue.${f.hasFlag}` : 'True';
        lines.push(`${I2}${ADAPTER.put[f.kind]}(Result, ${name}, ${has}, ${value});`);
      }
    }
  }
  lines.push(`${INDENT}except`, `${I2}Result.Free;`, `${I2}raise;`, `${INDENT}end;`, 'end;', '');
  return lines;
}

function renderFromJson(record) {
  const n = record.name;
  // Leitura começa de um registro zerado, SEM os padrões do NewXxx: o que não
  // veio na resposta fica vazio/False, mesmo em objeto aninhado que não veio.
  const lines = [`function JsonTo${n}(AJson: ${ADAPTER.jsonType}): T${n};`, 'begin'];
  if (isManaged(n)) lines.push(`${INDENT}Finalize(Result);`);
  lines.push(
    `${INDENT}FillChar(Result, SizeOf(Result), 0);`,
    `${INDENT}if not ${ADAPTER.isObject}(AJson) then`,
    `${INDENT}${INDENT}Exit;`,
  );
  for (const f of record.fields) {
    const name = pasString(f.json);
    const target = `Result.${f.pas}`;
    switch (f.kind) {
      case 'string':
        lines.push(`${INDENT}${target} := ${ADAPTER.getString}(AJson, ${name});`);
        break;
      case 'stringArray':
        lines.push(`${INDENT}${target} := ${ADAPTER.getStringArray}(AJson, ${name});`);
        break;
      case 'record':
        lines.push(`${INDENT}${target} := JsonTo${f.record}(${ADAPTER.member}(AJson, ${name}));`);
        break;
      case 'recordArray':
        lines.push(`${INDENT}${target} := JsonTo${arrayBase(f.arrayType)}(${ADAPTER.member}(AJson, ${name}));`);
        break;
      default:
        if (f.hasFlag) lines.push(`${INDENT}Result.${f.hasFlag} := ${ADAPTER.get[f.kind]}(AJson, ${name}, ${target});`);
        else lines.push(`${INDENT}${ADAPTER.get[f.kind]}(AJson, ${name}, ${target});`);
    }
  }
  lines.push('end;', '');
  return lines;
}

function renderArrayFns(arrayType, itemRecord) {
  const base = arrayBase(arrayType);
  return [
    `function ${base}ToJson(const AValue: ${arrayType}): ${ADAPTER.jsonType};`,
    'var',
    `${INDENT}I: Integer;`,
    'begin',
    `${INDENT}Result := ${ADAPTER.newArray};`,
    `${INDENT}try`,
    `${INDENT}${INDENT}for I := 0 to High(AValue) do`,
    `${INDENT}${INDENT}${INDENT}${ADAPTER.appendValue}(Result, ${itemRecord}ToJson(AValue[I]));`,
    `${INDENT}except`,
    `${INDENT}${INDENT}Result.Free;`,
    `${INDENT}${INDENT}raise;`,
    `${INDENT}end;`,
    'end;',
    '',
    `function JsonTo${base}(AJson: ${ADAPTER.jsonType}): ${arrayType};`,
    'var',
    `${INDENT}I: Integer;`,
    'begin',
    `${INDENT}Result := nil;`,
    `${INDENT}SetLength(Result, ${ADAPTER.arrayCount}(AJson));`,
    `${INDENT}for I := 0 to High(Result) do`,
    `${INDENT}${INDENT}Result[I] := JsonTo${itemRecord}(${ADAPTER.arrayItem}(AJson, I));`,
    'end;',
    '',
  ];
}

function renderToQuery(record) {
  const n = record.name;
  const lines = [`function ${n}ToQuery(const AValue: T${n}): string;`, 'begin', `${INDENT}Result := '';`];
  for (const f of record.fields) {
    const name = pasString(f.json);
    if (f.kind === 'string') {
      lines.push(`${INDENT}${ADAPTER.queryAdd}(Result, ${name}, AValue.${f.pas});`);
    } else if (f.hasFlag) {
      lines.push(`${INDENT}if AValue.${f.hasFlag} then`);
      lines.push(`${INDENT}${INDENT}${ADAPTER.queryAdd}(Result, ${name}, ${ADAPTER.intToText}(AValue.${f.pas}));`);
    } else {
      lines.push(`${INDENT}${ADAPTER.queryAdd}(Result, ${name}, ${ADAPTER.intToText}(AValue.${f.pas}));`);
    }
  }
  lines.push('end;', '');
  return lines;
}

/**
 * Confere nomes globais repetidos (o Delphi não diferencia maiúsculas): tipos,
 * constantes, funções e os nomes já usados pelas units do adaptador.
 */
function checkGlobalNames() {
  const taken = new Map();
  const claim = (name, where) => {
    const key = name.toLowerCase();
    if (taken.has(key)) throw new Error(`Nome global repetido: ${name} (${where}) e ${taken.get(key)}. Ajuste o gerador.`);
    taken.set(key, where);
  };
  const adapterNames = [
    'TParceleCartJson', 'TParceleCartJsonKind', 'EParceleCartJson', 'TParceleCartStringArray', 'TParceleCartBytes',
    'JsonParse', 'JsonToText', 'JsonToTextAndFree', 'JsonQuote', 'JsonValueToString', 'JsonNewString',
    'JsonNewNumberText', 'JsonNewBoolean', 'JsonNewNull', ADAPTER.newObject, ADAPTER.newArray, ADAPTER.putString,
    ADAPTER.putStringArray, ADAPTER.putValue, ADAPTER.appendValue, ADAPTER.isObject, ADAPTER.member,
    ADAPTER.getString, ADAPTER.getStringArray, ADAPTER.arrayCount, ADAPTER.arrayItem, ADAPTER.queryAdd,
    ADAPTER.intToText, ...Object.values(ADAPTER.put), ...Object.values(ADAPTER.get),
  ];
  for (const name of adapterNames) claim(name, 'adaptador');
  for (const e of enums) for (const value of e.values) claim(`${e.name}_${enumConstantSuffix(value)}`, `enum ${e.name}`);
  for (const name of ordered) {
    claim(`T${name}`, `record ${name}`);
    for (const signature of recordSignatures(records.get(name))) claim(signature.match(/^function (\w+)/)[1], `record ${name}`);
    if (arrayTypes.has(name)) {
      claim(arrayTypes.get(name), `lista de ${name}`);
      for (const signature of arraySignatures(arrayTypes.get(name), name)) claim(signature.match(/^function (\w+)/)[1], `lista de ${name}`);
    }
  }
  for (const record of paramRecords) {
    claim(`T${record.name}`, `filtros ${record.name}`);
    for (const signature of paramsSignatures(record)) claim(signature.match(/^function (\w+)/)[1], `filtros ${record.name}`);
  }
}

function render() {
  checkGlobalNames();
  const out = [];
  const specFile = relative(resolve(HERE, '../..'), SPEC_PATH).replace(/\\/g, '/');
  out.push(
    'unit ParceleCart.Models;',
    '',
    `{ GERADO por delphi/scripts/generate-models.mjs a partir de ${specFile}`,
    `  (${asciiComment(spec.info?.title ?? 'API')} ${spec.info?.version ?? ''}). NAO EDITE A MAO:`,
    '  rode "node delphi/scripts/generate-models.mjs" depois de mudar o contrato.',
    '',
    '  Records sem metodos (compila do Delphi 7 ao 12). Campos com o mesmo nome',
    '  da API; palavra reservada do Delphi ganha "_" no fim (type -> type_).',
    '  Numero ou booleano opcional tem a flag HasXxx. Na escrita, texto vazio,',
    '  lista vazia, objeto sem campo preenchido e HasXxx = False nao vao no JSON.',
    '',
    '  Sempre comece um registro com NewXxx (ex.: Req := NewPaymentLinkRequest):',
    '  variavel local de record nao e zerada pelo Delphi. NewXxx tambem preenche',
    '  os padroes da API de campos obrigatorios booleanos e de texto (nunca',
    '  numeros). JsonToXxx (leitura) mostra so o que veio na resposta. }',
    '',
    '{$H+}',
    '{$X+}',
    '{$B-}',
    '',
    'interface',
    '',
    'uses',
    `${INDENT}${ADAPTER.units.join(', ')};`,
    '',
  );
  out.push(...renderEnums());
  out.push('type');
  for (const name of ordered) out.push(...renderRecordType(records.get(name)));
  for (const record of paramRecords) out.push(...renderParamsType(record));

  for (const name of ordered) {
    out.push(`{ T${name} }`, '');
    out.push(...recordSignatures(records.get(name)), '');
  }
  out.push('{ Listas }', '');
  for (const name of ordered) {
    if (arrayTypes.has(name)) out.push(...arraySignatures(arrayTypes.get(name), name));
  }
  out.push('');
  out.push('{ Filtros de consulta }', '');
  for (const record of paramRecords) out.push(...paramsSignatures(record), '');

  out.push('implementation', '');
  for (const name of ordered) {
    const record = records.get(name);
    out.push(`{ T${name} }`, '');
    out.push(...renderNew(name, isManaged(name), record.fields));
    out.push(...renderToJson(record));
    out.push(...renderFromJson(record));
  }
  out.push('{ Listas }', '');
  for (const name of ordered) {
    if (arrayTypes.has(name)) out.push(...renderArrayFns(arrayTypes.get(name), name));
  }
  out.push('{ Filtros de consulta }', '');
  for (const record of paramRecords) {
    const managed = record.fields.some((f) => f.kind === 'string');
    out.push(...renderNew(record.name, managed));
    out.push(...renderToQuery(record));
  }
  out.push('end.', '');

  const text = out
    .filter((line) => line !== null)
    .map((line) => line.replace(/\s+$/, ''))
    .join(EOL);
  if (/[^\x09\x0a\x0d\x20-\x7e]/.test(text)) throw new Error('O arquivo gerado tem caractere fora do ASCII.');
  return text;
}

// ---------------------------------------------------------------------------

const generated = render();
const check = process.argv.includes('--check');
const relOut = relative(process.cwd(), OUT_PATH) || OUT_PATH;

if (check) {
  const current = existsSync(OUT_PATH) ? readFileSync(OUT_PATH, 'utf8') : '';
  // Compara sem olhar o fim de linha (o Git pode trocar CRLF por LF no checkout).
  const normalize = (s) => s.replace(/\r\n/g, '\n');
  if (normalize(current) !== normalize(generated)) {
    console.error(`${relOut} está desatualizado. Rode: node delphi/scripts/generate-models.mjs`);
    process.exit(1);
  }
  console.log(`${relOut} está em dia com openapi/openapi.json.`);
} else {
  writeFileSync(OUT_PATH, generated, 'utf8');
  console.log(`Gerado ${relOut} (${records.size} records, ${enums.length} enums, ${paramRecords.length} filtros).`);
}
