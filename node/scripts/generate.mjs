// Gera os tipos TypeScript a partir de ../openapi/openapi.json.
// Uso: `npm run generate` (escreve) ou `npm run generate:check` (só confere,
// falha se os arquivos commitados estiverem desatualizados).
import { readFileSync, writeFileSync, existsSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import openapiTS, { astToString } from 'openapi-typescript';

const specUrl = new URL('../../openapi/openapi.json', import.meta.url);
const outTypes = fileURLToPath(new URL('../src/generated/openapi.ts', import.meta.url));
const outAliases = fileURLToPath(new URL('../src/generated/schemas.ts', import.meta.url));

const header =
  '// Arquivo gerado por scripts/generate.mjs a partir de openapi/openapi.json.\n' +
  '// Não edite à mão: rode `npm run generate`.\n\n';

const ast = await openapiTS(specUrl, { alphabetize: false });
const types = header + '/* eslint-disable */\n' + astToString(ast);

const spec = JSON.parse(readFileSync(specUrl, 'utf8'));
const names = Object.keys(spec.components?.schemas ?? {});
const aliases =
  header +
  "import type { components } from './openapi.js';\n\n" +
  names
    .map((name) => {
      const description = spec.components.schemas[name].description;
      const doc = description ? `/** ${description.replace(/\*\//g, '*\\/')} */\n` : '';
      return `${doc}export type ${name} = components['schemas']['${name}'];\n`;
    })
    .join('\n');

const outputs = [
  [outTypes, types],
  [outAliases, aliases],
];

if (process.argv.includes('--check')) {
  const stale = outputs.filter(([file, content]) => !existsSync(file) || readFileSync(file, 'utf8') !== content);
  if (stale.length > 0) {
    console.error('Tipos desatualizados. Rode `npm run generate` e faça commit de:');
    for (const [file] of stale) console.error(`  - ${file}`);
    process.exit(1);
  }
  console.log('Tipos em dia com openapi/openapi.json.');
} else {
  for (const [file, content] of outputs) writeFileSync(file, content);
  console.log(`Tipos gerados: ${names.length} schemas.`);
}
