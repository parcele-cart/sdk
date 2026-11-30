<?php

/*
 * Gera os modelos PHP (namespace ParceleCart\Sdk\Model) a partir de
 * openapi/openapi.json. Sem dependências: só PHP 7.4+ com ext-json.
 *
 * Uso (a partir de sdk/php):
 *   php scripts/generate-models.php           # (re)gera src/Model
 *   php scripts/generate-models.php --check   # só confere; sai com 1 se estiver desatualizado
 *
 * Os arquivos gerados ficam versionados em src/Model, para quem instala o SDK
 * não depender deste script.
 *
 * Regras de geração:
 * - Cada schema de objeto vira uma classe final com o MESMO nome do schema e
 *   propriedades públicas com o MESMO nome da API (`valueLiquid`, `fee_tr`).
 * - Toda propriedade é anulável (o PHP não tem "campo opcional"): na resposta,
 *   campo ausente vira null. Os obrigatórios do envio aparecem como
 *   "Obrigatório." no PHPDoc e na forma em array (`@phpstan-type <Nome>Array`).
 * - Tipos: string -> ?string; integer -> ?int; boolean -> ?bool;
 *   number -> int|float|null (só no PHPDoc: o PHP 7.4 não tem união nativa);
 *   lista -> ?array com `list<...>` no PHPDoc; objeto -> ?<Classe>.
 *   Datas e horas continuam texto, no formato da documentação.
 * - Objeto inline vira classe própria chamada <Pai><Propriedade>
 *   (CreditCardChargeRequest.payment -> CreditCardChargeRequestPayment).
 *   Item inline de lista usa o singular da propriedade (edges -> ...Edge;
 *   payments -> ...Payment) ou o sufixo Item quando a propriedade não termina
 *   em "s" (body -> ...BodyItem). Os mesmos nomes do SDK Java.
 * - Enum vira classe final de constantes de texto (`PaymentLinkStatus::PAGO`).
 *   A propriedade continua string: valor novo que a API passe a devolver chega
 *   como texto, sem erro. No PHPDoc o tipo é `<Enum>::*`, para o PHPStan
 *   recusar valores que não existem. Enum inline vira <Pai><Propriedade>.
 * - allOf é mesclado numa classe só (Order = OrderInput + id).
 * - type ["string","null"] (OpenAPI 3.1) vira ?string e o PHPDoc avisa que
 *   pode vir null.
 * - Schema de lista no topo (ReceivableMonthly) não vira objeto: o item vira
 *   <Schema>Item e a classe <Schema> só converte a lista
 *   (`ReceivableMonthly::fromArray()` devolve list<ReceivableMonthlyItem>).
 * - Parâmetros de consulta de cada operação viram <OperationId>Params
 *   (listPaymentLinks -> ListPaymentLinksParams).
 * - fromArray() ignora campos desconhecidos; toArray() omite os nulos.
 * - Classes com segredo, token ou dados de cartão ganham __debugInfo(), que
 *   esconde esses campos em var_dump() e print_r().
 */

declare(strict_types=1);

namespace ParceleCart\Sdk\Generator;

const HEADER = '// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.';
const NAMESPACE_MODEL = 'ParceleCart\\Sdk\\Model';
const DOC_WIDTH = 90;

/** Campos escondidos em var_dump()/print_r() (os mesmos do toString() do SDK Java). */
const REDACTED = [
    'AuthLoginRequest' => ['clientSecret'],
    'AuthLoginResponse' => ['token'],
    'RefreshTokenRequest' => ['token'],
    'RefreshTokenResponse' => ['newToken'],
    'CardInfo' => ['number', 'holderName', 'month', 'year', 'cvv'],
    'Customer' => ['document'],
];

final class GeneratorError extends \RuntimeException
{
}

/** Tipo de uma propriedade. */
final class TypeRef
{
    public const STRING = 'string';
    public const INT = 'int';
    public const NUMBER = 'number';
    public const BOOL = 'bool';
    public const ENUM = 'enum';
    public const OBJECT = 'object';
    public const LIST = 'list';

    public string $kind;
    public ?string $class;
    public ?TypeRef $item;
    public bool $nullable;

    public function __construct(string $kind, ?string $class = null, ?TypeRef $item = null, bool $nullable = false)
    {
        $this->kind = $kind;
        $this->class = $class;
        $this->item = $item;
        $this->nullable = $nullable;
    }

    public function className(): string
    {
        if ($this->class === null) {
            throw new GeneratorError("Tipo {$this->kind} sem classe.");
        }
        return $this->class;
    }

    public function itemType(): TypeRef
    {
        if ($this->item === null) {
            throw new GeneratorError('Lista sem tipo de item.');
        }
        return $this->item;
    }
}

final class PropDef
{
    public string $name;
    public TypeRef $type;
    public bool $required;
    public ?string $description;
    public ?string $default;

    public function __construct(string $name, TypeRef $type, bool $required, ?string $description, ?string $default)
    {
        $this->name = $name;
        $this->type = $type;
        $this->required = $required;
        $this->description = $description;
        $this->default = $default;
    }
}

final class ClassDef
{
    public string $name;
    public ?string $description;
    public string $source;
    /** @var list<PropDef> */
    public array $props = [];

    public function __construct(string $name, ?string $description, string $source)
    {
        $this->name = $name;
        $this->description = $description;
        $this->source = $source;
    }
}

final class EnumDef
{
    public string $name;
    public ?string $description;
    public string $source;
    /** @var list<string> */
    public array $values;

    /**
     * @param list<string> $values
     */
    public function __construct(string $name, ?string $description, string $source, array $values)
    {
        $this->name = $name;
        $this->description = $description;
        $this->source = $source;
        $this->values = $values;
    }
}

final class ListDef
{
    public string $name;
    public ?string $description;
    public string $source;
    public string $itemClass;

    public function __construct(string $name, ?string $description, string $source, string $itemClass)
    {
        $this->name = $name;
        $this->description = $description;
        $this->source = $source;
        $this->itemClass = $itemClass;
    }
}

// ---------------------------------------------------------------------------
// Leitura do contrato

/**
 * @param mixed $value
 * @return array<mixed>
 */
function map($value, string $context): array
{
    if (!is_array($value)) {
        throw new GeneratorError("Esperava um objeto em {$context}.");
    }
    return $value;
}

/**
 * @param array<mixed> $node
 */
function text(array $node, string $key): ?string
{
    $value = $node[$key] ?? null;
    return is_string($value) && trim($value) !== '' ? trim($value) : null;
}

function pascal(string $name): string
{
    return ucfirst($name);
}

function singular(string $name): string
{
    if (preg_match('/ies$/', $name) === 1) {
        return substr($name, 0, -3) . 'y';
    }
    if (preg_match('/[^s]s$/', $name) === 1) {
        return substr($name, 0, -1);
    }
    return $name . 'Item';
}

function identifier(string $name, string $context): string
{
    if (preg_match('/^[A-Za-z_][A-Za-z0-9_]*$/', $name) !== 1) {
        throw new GeneratorError("Nome que não é identificador PHP válido em {$context}: \"{$name}\". Ajuste o gerador.");
    }
    return $name;
}

function enumConstant(string $value): string
{
    $plain = strtr($value, [
        'á' => 'a', 'à' => 'a', 'â' => 'a', 'ã' => 'a', 'ä' => 'a',
        'é' => 'e', 'ê' => 'e', 'è' => 'e', 'ë' => 'e',
        'í' => 'i', 'ì' => 'i', 'î' => 'i', 'ï' => 'i',
        'ó' => 'o', 'ò' => 'o', 'ô' => 'o', 'õ' => 'o', 'ö' => 'o',
        'ú' => 'u', 'ù' => 'u', 'û' => 'u', 'ü' => 'u',
        'ç' => 'c', 'ñ' => 'n',
        'Á' => 'A', 'À' => 'A', 'Â' => 'A', 'Ã' => 'A', 'Ä' => 'A',
        'É' => 'E', 'Ê' => 'E', 'È' => 'E', 'Ë' => 'E',
        'Í' => 'I', 'Ì' => 'I', 'Î' => 'I', 'Ï' => 'I',
        'Ó' => 'O', 'Ò' => 'O', 'Ô' => 'O', 'Õ' => 'O', 'Ö' => 'O',
        'Ú' => 'U', 'Ù' => 'U', 'Û' => 'U', 'Ü' => 'U',
        'Ç' => 'C', 'Ñ' => 'N',
    ]);
    $plain = strtoupper($plain);
    $plain = trim((string) preg_replace('/[^A-Z0-9]+/', '_', $plain), '_');
    if ($plain === '') {
        throw new GeneratorError("Não foi possível criar um nome de constante para o valor \"{$value}\".");
    }
    return preg_match('/^[0-9]/', $plain) === 1 ? '_' . $plain : $plain;
}

/**
 * @param mixed $value
 */
function phpLiteral($value): string
{
    if (is_string($value)) {
        return "'" . strtr($value, ['\\' => '\\\\', "'" => "\\'"]) . "'";
    }
    throw new GeneratorError('Literal não suportado.');
}

/**
 * Valor padrão para o PHPDoc ("Padrão na API: `x`.").
 *
 * @param mixed $value
 */
function defaultText($value): string
{
    $json = json_encode($value, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE);
    if ($json === false) {
        throw new GeneratorError('Valor padrão que não vira JSON.');
    }
    return is_string($value) ? $value : $json;
}

// ---------------------------------------------------------------------------
// Modelo intermediário

final class Registry
{
    /** @var array<mixed> */
    private array $spec;
    /** @var array<mixed> */
    private array $schemas;
    /** @var array<string, ClassDef|EnumDef|ListDef> */
    public array $types = [];

    /**
     * @param array<mixed> $spec
     */
    public function __construct(array $spec)
    {
        $this->spec = $spec;
        $components = map($spec['components'] ?? null, 'components');
        $this->schemas = map($components['schemas'] ?? null, 'components.schemas');
    }

    public function build(): void
    {
        foreach (array_keys($this->schemas) as $name) {
            $this->defineSchema((string) $name);
        }
        $this->defineQueryParams();
    }

    /**
     * @param ClassDef|EnumDef|ListDef $def
     */
    private function register(string $name, $def, bool $isSchema): void
    {
        identifier($name, 'nome de tipo');
        if (isset($this->types[$name])) {
            throw new GeneratorError("Nome de tipo duplicado: {$name}. Ajuste o gerador.");
        }
        if (!$isSchema && isset($this->schemas[$name])) {
            throw new GeneratorError("O nome gerado {$name} colide com um schema do contrato.");
        }
        $this->types[$name] = $def;
    }

    /**
     * @return array<mixed>
     */
    private function schema(string $name): array
    {
        if (!isset($this->schemas[$name])) {
            throw new GeneratorError("Schema inexistente: {$name}");
        }
        return map($this->schemas[$name], "components.schemas.{$name}");
    }

    private function refName(string $ref): string
    {
        $prefix = '#/components/schemas/';
        if (strpos($ref, $prefix) !== 0) {
            throw new GeneratorError("\$ref não suportado: {$ref}");
        }
        $name = substr($ref, strlen($prefix));
        $this->schema($name);
        return $name;
    }

    /**
     * @param array<mixed> $schema
     * @return array{0: ?string, 1: bool}
     */
    private function normalizeType(array $schema, string $context): array
    {
        $type = $schema['type'] ?? null;
        $nullable = ($schema['nullable'] ?? false) === true;
        if (is_array($type)) {
            $rest = [];
            foreach ($type as $option) {
                if ($option === 'null') {
                    $nullable = true;
                } elseif (is_string($option)) {
                    $rest[] = $option;
                }
            }
            if (count($rest) !== 1) {
                throw new GeneratorError("Tipo com mais de uma opção não suportado em {$context}.");
            }
            $type = $rest[0];
        }
        if ($type === null && (isset($schema['properties']) || isset($schema['allOf']))) {
            $type = 'object';
        }
        if ($type !== null && !is_string($type)) {
            throw new GeneratorError("Tipo inválido em {$context}.");
        }
        return [$type, $nullable];
    }

    private function defineSchema(string $name): void
    {
        if (isset($this->types[$name])) {
            return;
        }
        $schema = $this->schema($name);
        $source = "components.schemas.{$name}";
        [$type] = $this->normalizeType($schema, $source);

        if (isset($schema['enum'])) {
            $this->defineEnum($name, $schema, $source, true);
            return;
        }
        if ($type === 'array') {
            $items = map($schema['items'] ?? null, "{$source}.items");
            $itemClass = $name . 'Item';
            $this->register($name, new ListDef($name, text($schema, 'description'), $source, $itemClass), true);
            if (isset($items['$ref']) || ($items['type'] ?? null) !== 'object') {
                throw new GeneratorError("Lista no topo só é suportada com item objeto inline ({$source}).");
            }
            $this->defineObject($itemClass, $items, "{$source}.items", null);
            return;
        }
        if ($type === 'object') {
            $this->defineObject($name, $schema, $source, null, true);
            return;
        }
        throw new GeneratorError("Schema de topo não suportado: {$source} ({$type}).");
    }

    /**
     * @param array<mixed> $schema
     */
    private function defineEnum(string $name, array $schema, string $source, bool $isSchema): void
    {
        [$type] = $this->normalizeType($schema, $source);
        if ($type !== 'string') {
            throw new GeneratorError("Enum que não é texto não é suportado ({$source}).");
        }
        $values = [];
        $constants = [];
        foreach (map($schema['enum'], "{$source}.enum") as $value) {
            if (!is_string($value)) {
                throw new GeneratorError("Valor de enum que não é texto em {$source}.");
            }
            $constant = enumConstant($value);
            if (isset($constants[$constant])) {
                throw new GeneratorError("Dois valores viram a mesma constante {$constant} em {$source}.");
            }
            $constants[$constant] = true;
            $values[] = $value;
        }
        $this->register($name, new EnumDef($name, text($schema, 'description'), $source, $values), $isSchema);
    }

    /**
     * @param array<mixed> $schema
     */
    private function defineObject(string $name, array $schema, string $source, ?string $fallbackDescription, bool $isSchema = false): void
    {
        $description = text($schema, 'description') ?? $fallbackDescription;
        $class = new ClassDef($name, $description, $source);
        $this->register($name, $class, $isSchema);

        [$properties, $required] = $this->collectProperties($schema, $source);
        if ($class->description === null && isset($schema['allOf'])) {
            foreach (map($schema['allOf'], "{$source}.allOf") as $part) {
                $part = map($part, "{$source}.allOf");
                if (isset($part['$ref']) && is_string($part['$ref'])) {
                    $class->description = text($this->schema($this->refName($part['$ref'])), 'description');
                    break;
                }
            }
        }

        foreach ($properties as $propName => $propSchema) {
            $context = "{$source}.properties.{$propName}";
            identifier($propName, $context);
            $type = $this->resolveType($propSchema, $name, $propName, false, $context);
            $description = text($propSchema, 'description');
            if ($description === null && isset($propSchema['$ref']) && is_string($propSchema['$ref'])) {
                $description = text($this->schema($this->refName($propSchema['$ref'])), 'description');
            }
            $default = array_key_exists('default', $propSchema) ? defaultText($propSchema['default']) : null;
            $class->props[] = new PropDef($propName, $type, isset($required[$propName]), $description, $default);
        }
    }

    /**
     * Junta as propriedades do schema, mesclando allOf na ordem.
     *
     * @param array<mixed> $schema
     * @return array{0: array<string, array<mixed>>, 1: array<string, true>}
     */
    private function collectProperties(array $schema, string $source): array
    {
        $properties = [];
        $required = [];
        if (isset($schema['allOf'])) {
            foreach (map($schema['allOf'], "{$source}.allOf") as $index => $part) {
                $part = map($part, "{$source}.allOf.{$index}");
                if (isset($part['$ref']) && is_string($part['$ref'])) {
                    $refName = $this->refName($part['$ref']);
                    $part = $this->schema($refName);
                }
                [$partProps, $partRequired] = $this->collectProperties($part, "{$source}.allOf.{$index}");
                foreach ($partProps as $key => $value) {
                    if (isset($properties[$key])) {
                        throw new GeneratorError("Propriedade {$key} repetida no allOf de {$source}.");
                    }
                    $properties[$key] = $value;
                }
                $required += $partRequired;
            }
        }
        if (isset($schema['properties'])) {
            foreach (map($schema['properties'], "{$source}.properties") as $key => $value) {
                $properties[(string) $key] = map($value, "{$source}.properties.{$key}");
            }
        }
        if (isset($schema['required'])) {
            foreach (map($schema['required'], "{$source}.required") as $key) {
                if (is_string($key)) {
                    $required[$key] = true;
                }
            }
        }
        return [$properties, $required];
    }

    /**
     * @param array<mixed> $schema
     */
    private function resolveType(array $schema, string $owner, string $propName, bool $inArray, string $context): TypeRef
    {
        if (isset($schema['$ref'])) {
            if (!is_string($schema['$ref'])) {
                throw new GeneratorError("\$ref inválido em {$context}.");
            }
            $name = $this->refName($schema['$ref']);
            $this->defineSchema($name);
            $def = $this->types[$name];
            if ($def instanceof EnumDef) {
                return new TypeRef(TypeRef::ENUM, $name);
            }
            if ($def instanceof ListDef) {
                return new TypeRef(TypeRef::LIST, null, new TypeRef(TypeRef::OBJECT, $def->itemClass));
            }
            return new TypeRef(TypeRef::OBJECT, $name);
        }

        [$type, $nullable] = $this->normalizeType($schema, $context);
        $inlineName = $owner . pascal($inArray ? singular($propName) : $propName);

        if (isset($schema['enum'])) {
            $this->defineEnum($inlineName, $schema, $context, false);
            return new TypeRef(TypeRef::ENUM, $inlineName, null, $nullable);
        }
        switch ($type) {
            case 'object':
                $this->defineObject($inlineName, $schema, $context, null);
                return new TypeRef(TypeRef::OBJECT, $inlineName, null, $nullable);
            case 'array':
                $items = map($schema['items'] ?? null, "{$context}.items");
                $item = $this->resolveType($items, $owner, $propName, true, "{$context}.items");
                if ($item->kind === TypeRef::LIST) {
                    throw new GeneratorError("Lista de listas não suportada ({$context}).");
                }
                return new TypeRef(TypeRef::LIST, null, $item, $nullable);
            case 'string':
                return new TypeRef(TypeRef::STRING, null, null, $nullable);
            case 'integer':
                return new TypeRef(TypeRef::INT, null, null, $nullable);
            case 'number':
                return new TypeRef(TypeRef::NUMBER, null, null, $nullable);
            case 'boolean':
                return new TypeRef(TypeRef::BOOL, null, null, $nullable);
        }
        throw new GeneratorError("Tipo não suportado em {$context}: " . ($type ?? 'sem tipo'));
    }

    /**
     * Parâmetros de consulta de cada operação viram <OperationId>Params.
     */
    private function defineQueryParams(): void
    {
        $components = map($this->spec['components'] ?? null, 'components');
        $parameters = map($components['parameters'] ?? [], 'components.parameters');
        $paths = map($this->spec['paths'] ?? null, 'paths');

        foreach ($paths as $path => $operations) {
            foreach (map($operations, "paths.{$path}") as $method => $operation) {
                if (!in_array($method, ['get', 'post', 'put', 'patch', 'delete'], true)) {
                    continue;
                }
                $operation = map($operation, "paths.{$path}.{$method}");
                $operationId = text($operation, 'operationId');
                $query = [];
                foreach (map($operation['parameters'] ?? [], "{$operationId}.parameters") as $parameter) {
                    $parameter = map($parameter, "{$operationId}.parameters");
                    if (isset($parameter['$ref']) && is_string($parameter['$ref'])) {
                        $prefix = '#/components/parameters/';
                        if (strpos($parameter['$ref'], $prefix) !== 0) {
                            throw new GeneratorError("\$ref de parâmetro não suportado: {$parameter['$ref']}");
                        }
                        $refName = substr($parameter['$ref'], strlen($prefix));
                        $parameter = map($parameters[$refName] ?? null, "components.parameters.{$refName}");
                    }
                    if (($parameter['in'] ?? null) === 'query') {
                        $query[] = $parameter;
                    }
                }
                if ($query === []) {
                    continue;
                }
                if ($operationId === null) {
                    throw new GeneratorError("Operação sem operationId: {$method} {$path}");
                }
                $name = pascal($operationId) . 'Params';
                $source = "paths.{$path}.{$method}.parameters";
                $class = new ClassDef(
                    $name,
                    'Parâmetros de consulta de `' . strtoupper((string) $method) . ' ' . $path . '`.',
                    $source
                );
                $this->register($name, $class, false);
                foreach ($query as $parameter) {
                    $paramName = text($parameter, 'name');
                    if ($paramName === null) {
                        throw new GeneratorError("Parâmetro sem nome em {$source}.");
                    }
                    identifier($paramName, "{$source}.{$paramName}");
                    $schema = map($parameter['schema'] ?? null, "{$source}.{$paramName}.schema");
                    $type = $this->resolveType($schema, $name, $paramName, false, "{$source}.{$paramName}");
                    $description = text($parameter, 'description') ?? text($schema, 'description');
                    if ($description === null && isset($schema['$ref']) && is_string($schema['$ref'])) {
                        $description = text($this->schema($this->refName($schema['$ref'])), 'description');
                    }
                    $default = array_key_exists('default', $schema) ? defaultText($schema['default']) : null;
                    $class->props[] = new PropDef(
                        $paramName,
                        $type,
                        ($parameter['required'] ?? false) === true,
                        $description,
                        $default
                    );
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Escrita do PHP

final class Emitter
{
    /** @var array<string, ClassDef|EnumDef|ListDef> */
    private array $types;

    /**
     * @param array<string, ClassDef|EnumDef|ListDef> $types
     */
    public function __construct(array $types)
    {
        $this->types = $types;
    }

    /**
     * @return array<string, string> nome do arquivo => conteúdo
     */
    public function files(): array
    {
        $files = [];
        foreach ($this->types as $name => $def) {
            if ($def instanceof EnumDef) {
                $files[$name . '.php'] = $this->enumFile($def);
            } elseif ($def instanceof ListDef) {
                $files[$name . '.php'] = $this->listFile($def);
            } else {
                $files[$name . '.php'] = $this->classFile($def);
            }
        }
        ksort($files, SORT_STRING);
        return $files;
    }

    // ----- texto

    /**
     * Quebra a descrição em linhas de PHPDoc.
     *
     * @return list<string>
     */
    private static function docText(?string $text): array
    {
        if ($text === null) {
            return [];
        }
        $safe = str_replace('*/', '*&#47;', $text);
        $lines = [];
        $paragraphs = preg_split('/\n\s*\n/', trim($safe)) ?: [];
        foreach ($paragraphs as $index => $paragraph) {
            if ($index > 0) {
                $lines[] = '';
            }
            $flat = trim((string) preg_replace('/\s+/', ' ', $paragraph));
            foreach (explode("\n", wordwrap($flat, DOC_WIDTH, "\n", false)) as $line) {
                $lines[] = preg_match('/^@/', $line) === 1 ? '\\' . $line : $line;
            }
        }
        return $lines;
    }

    private static function ensurePeriod(string $text): string
    {
        return preg_match('/[.!?:]$/', $text) === 1 ? $text : $text . '.';
    }

    /**
     * @param list<string> $lines
     */
    private static function docBlock(string $indent, array $lines): string
    {
        $out = [$indent . '/**'];
        foreach ($lines as $line) {
            $out[] = $line === '' ? $indent . ' *' : $indent . ' * ' . $line;
        }
        $out[] = $indent . ' */';
        return implode("\n", $out);
    }

    private static function fileHeader(): string
    {
        return "<?php\n\n" . HEADER . "\n\ndeclare(strict_types=1);\n\nnamespace " . NAMESPACE_MODEL . ";\n";
    }

    // ----- tipos

    /** Tipo PHPDoc da propriedade do objeto. */
    private static function objectType(TypeRef $type): string
    {
        switch ($type->kind) {
            case TypeRef::STRING:
                return 'string';
            case TypeRef::INT:
                return 'int';
            case TypeRef::NUMBER:
                return 'int|float';
            case TypeRef::BOOL:
                return 'bool';
            case TypeRef::ENUM:
                return $type->className() . '::*';
            case TypeRef::OBJECT:
                return $type->className();
            case TypeRef::LIST:
                return 'list<' . self::objectType($type->itemType()) . '>';
        }
        throw new GeneratorError("Tipo desconhecido: {$type->kind}");
    }

    /**
     * Tipo na forma em array (aceita objeto ou array nos aninhados).
     *
     * @param array<string, true> $imports
     */
    private static function arrayType(TypeRef $type, string $self, array &$imports): string
    {
        if ($type->kind === TypeRef::OBJECT) {
            $class = $type->className();
            if ($class !== $self) {
                $imports[$class] = true;
            }
            return $class . '|' . $class . 'Array';
        }
        if ($type->kind === TypeRef::LIST) {
            $item = self::arrayType($type->itemType(), $self, $imports);
            return 'list<' . $item . '>';
        }
        return self::objectType($type);
    }

    private static function nativeType(TypeRef $type): string
    {
        switch ($type->kind) {
            case TypeRef::STRING:
            case TypeRef::ENUM:
                return '?string';
            case TypeRef::INT:
                return '?int';
            case TypeRef::BOOL:
                return '?bool';
            case TypeRef::OBJECT:
                return '?' . $type->className();
            case TypeRef::LIST:
                return '?array';
        }
        return '';
    }

    private static function enumOf(TypeRef $type): ?string
    {
        if ($type->kind === TypeRef::ENUM) {
            return $type->className();
        }
        if ($type->kind === TypeRef::LIST && $type->itemType()->kind === TypeRef::ENUM) {
            return $type->itemType()->className();
        }
        return null;
    }

    // ----- arquivos

    private function classFile(ClassDef $class): string
    {
        $name = $class->name;
        $imports = [];
        $shape = [];
        foreach ($class->props as $prop) {
            $type = self::arrayType($prop->type, $name, $imports);
            $shape[] = $prop->required
                ? " *     {$prop->name}: {$type}"
                : " *     {$prop->name}?: {$type}|null";
        }
        ksort($imports, SORT_STRING);

        $doc = self::docText($class->description === null ? null : self::ensurePeriod($class->description));
        if ($doc !== []) {
            $doc[] = '';
        }
        $doc[] = 'Monte com `new ' . $name . '()` e preencha as propriedades, ou use a forma em array';
        $doc[] = '(`' . $name . 'Array`). Origem: `' . $class->source . '`.';
        $doc[] = '';
        foreach (array_keys($imports) as $import) {
            $doc[] = "@phpstan-import-type {$import}Array from {$import}";
        }
        $docBlock = self::docBlock('', $doc);
        // O array shape vai cru (já com " * ") para manter a indentação.
        $docBlock = substr($docBlock, 0, -4)
            . "\n * @phpstan-type {$name}Array array{\n"
            . implode(",\n", $shape) . "\n"
            . " * }\n */";

        $out = self::fileHeader();
        $out .= "\nuse ParceleCart\\Sdk\\Internal\\ModelData;\nuse ParceleCart\\Sdk\\ModelInterface;\n\n";
        $out .= $docBlock . "\n";
        $out .= "final class {$name} implements ModelInterface\n{\n";

        $members = [];
        foreach ($class->props as $prop) {
            $members[] = $this->propertyBlock($prop);
        }
        $members[] = $this->fromArrayMethod($class);
        $members[] = $this->toArrayMethod($class);
        $members[] = "    /**\n     * @return array<string, mixed>\n     */\n"
            . "    public function jsonSerialize(): array\n    {\n        return \$this->toArray();\n    }";
        if (array_key_exists($name, REDACTED)) {
            $members[] = $this->debugInfoMethod($class, REDACTED[$name]);
        }
        $out .= implode("\n\n", $members) . "\n}\n";
        return $out;
    }

    private function propertyBlock(PropDef $prop): string
    {
        $lines = self::docText($prop->description === null ? null : self::ensurePeriod($prop->description));
        $notes = [];
        if ($prop->required) {
            $notes[] = 'Obrigatório.';
        }
        if ($prop->type->nullable) {
            $notes[] = 'Pode vir `null`.';
        }
        if ($prop->default !== null) {
            $notes[] = 'Padrão na API: `' . $prop->default . '`.';
        }
        $enum = self::enumOf($prop->type);
        if ($enum !== null) {
            $notes[] = "Valores em {@see {$enum}}.";
        }
        if ($notes !== []) {
            if ($lines !== []) {
                $lines[] = '';
            }
            foreach (self::docText(implode(' ', $notes)) as $line) {
                $lines[] = $line;
            }
        }
        $native = self::nativeType($prop->type);
        $needsVar = in_array($prop->type->kind, [TypeRef::NUMBER, TypeRef::ENUM, TypeRef::LIST], true);
        if ($needsVar) {
            if ($lines !== []) {
                $lines[] = '';
            }
            $lines[] = '@var ' . self::objectType($prop->type) . '|null';
        }
        $declaration = $native === ''
            ? "    public \${$prop->name};"
            : "    public {$native} \${$prop->name} = null;";
        if ($lines === []) {
            return $declaration;
        }
        return self::docBlock('    ', $lines) . "\n" . $declaration;
    }

    private function fromArrayMethod(ClassDef $class): string
    {
        $body = ["        \$model = new self();"];
        foreach ($class->props as $prop) {
            $key = phpLiteral($prop->name);
            $target = "\$model->{$prop->name}";
            $type = $prop->type;
            switch ($type->kind) {
                case TypeRef::STRING:
                    $body[] = "        {$target} = ModelData::string(\$data, {$key});";
                    break;
                case TypeRef::INT:
                    $body[] = "        {$target} = ModelData::int(\$data, {$key});";
                    break;
                case TypeRef::NUMBER:
                    $body[] = "        {$target} = ModelData::number(\$data, {$key});";
                    break;
                case TypeRef::BOOL:
                    $body[] = "        {$target} = ModelData::bool(\$data, {$key});";
                    break;
                case TypeRef::ENUM:
                    $body[] = '        /** @var ' . self::objectType($type) . '|null $value */';
                    $body[] = "        \$value = ModelData::string(\$data, {$key});";
                    $body[] = "        {$target} = \$value;";
                    break;
                case TypeRef::OBJECT:
                    $body[] = "        {$target} = ModelData::object(\$data, {$key}, {$type->className()}::class);";
                    break;
                case TypeRef::LIST:
                    $item = $type->itemType();
                    switch ($item->kind) {
                        case TypeRef::STRING:
                            $body[] = "        {$target} = ModelData::stringList(\$data, {$key});";
                            break;
                        case TypeRef::INT:
                            $body[] = "        {$target} = ModelData::intList(\$data, {$key});";
                            break;
                        case TypeRef::NUMBER:
                            $body[] = "        {$target} = ModelData::numberList(\$data, {$key});";
                            break;
                        case TypeRef::BOOL:
                            $body[] = "        {$target} = ModelData::boolList(\$data, {$key});";
                            break;
                        case TypeRef::ENUM:
                            $body[] = '        /** @var ' . self::objectType($type) . '|null $values */';
                            $body[] = "        \$values = ModelData::stringList(\$data, {$key});";
                            $body[] = "        {$target} = \$values;";
                            break;
                        case TypeRef::OBJECT:
                            $body[] = "        {$target} = ModelData::objectList(\$data, {$key}, {$item->className()}::class);";
                            break;
                        default:
                            throw new GeneratorError("Lista não suportada em {$class->name}.{$prop->name}");
                    }
                    break;
                default:
                    throw new GeneratorError("Tipo não suportado em {$class->name}.{$prop->name}");
            }
        }
        $body[] = '        return $model;';

        return "    /**\n"
            . "     * Monta o objeto a partir de um array no formato da API (por exemplo, o JSON da\n"
            . "     * resposta já decodificado). Campos desconhecidos são ignorados.\n"
            . "     *\n"
            . "     * @param array<mixed> \$data\n"
            . "     * @return static\n"
            . "     */\n"
            . "    public static function fromArray(array \$data): self\n"
            . "    {\n"
            . implode("\n", $body) . "\n"
            . "    }";
    }

    private function toArrayMethod(ClassDef $class): string
    {
        $entries = [];
        foreach ($class->props as $prop) {
            $key = phpLiteral($prop->name);
            $value = "\$this->{$prop->name}";
            if ($prop->type->kind === TypeRef::OBJECT) {
                $value = "{$value} !== null ? {$value}->toArray() : null";
            } elseif ($prop->type->kind === TypeRef::LIST && $prop->type->itemType()->kind === TypeRef::OBJECT) {
                $value = "ModelData::listToArray({$value})";
            }
            $entries[] = "            {$key} => {$value},";
        }
        return "    /**\n"
            . "     * Converte para array no formato da API. Campos nulos ficam de fora.\n"
            . "     *\n"
            . "     * @return array<string, mixed>\n"
            . "     */\n"
            . "    public function toArray(): array\n"
            . "    {\n"
            . "        return ModelData::withoutNulls([\n"
            . implode("\n", $entries) . "\n"
            . "        ]);\n"
            . "    }";
    }

    /**
     * @param list<string> $redacted
     */
    private function debugInfoMethod(ClassDef $class, array $redacted): string
    {
        $entries = [];
        foreach ($class->props as $prop) {
            $key = phpLiteral($prop->name);
            $value = in_array($prop->name, $redacted, true)
                ? "\$this->{$prop->name} === null ? null : '***'"
                : "\$this->{$prop->name}";
            $entries[] = "            {$key} => {$value},";
        }
        foreach ($redacted as $field) {
            $found = false;
            foreach ($class->props as $prop) {
                $found = $found || $prop->name === $field;
            }
            if (!$found) {
                throw new GeneratorError("Campo {$field} para esconder não existe em {$class->name}.");
            }
        }
        return "    /**\n"
            . "     * Esconde " . implode(', ', array_map(static function (string $field): string {
                return '`' . $field . '`';
            }, $redacted)) . " em var_dump() e print_r().\n"
            . "     *\n"
            . "     * @return array<string, mixed>\n"
            . "     */\n"
            . "    public function __debugInfo(): array\n"
            . "    {\n"
            . "        return [\n"
            . implode("\n", $entries) . "\n"
            . "        ];\n"
            . "    }";
    }

    private function enumFile(EnumDef $enum): string
    {
        $doc = self::docText($enum->description === null ? null : self::ensurePeriod($enum->description));
        if ($doc !== []) {
            $doc[] = '';
        }
        foreach (self::docText(
            'Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo '
            . 'que a API passe a devolver chega como texto, sem erro. Origem: `' . $enum->source . '`.'
        ) as $line) {
            $doc[] = $line;
        }

        $constants = [];
        $names = [];
        foreach ($enum->values as $value) {
            $constant = enumConstant($value);
            $names[] = 'self::' . $constant;
            $constants[] = "    public const {$constant} = " . phpLiteral($value) . ';';
        }

        $out = self::fileHeader() . "\n";
        $out .= self::docBlock('', $doc) . "\n";
        $out .= "final class {$enum->name}\n{\n";
        $out .= implode("\n", $constants) . "\n\n";
        $out .= "    private function __construct()\n    {\n    }\n\n";
        $out .= "    /**\n     * Todos os valores conhecidos pelo SDK.\n     *\n     * @return list<self::*>\n     */\n";
        $out .= "    public static function values(): array\n    {\n        return [" . implode(', ', $names) . "];\n    }\n\n";
        $out .= "    /**\n     * Indica se o valor é um dos conhecidos pelo SDK.\n     */\n";
        $out .= "    public static function isKnown(?string \$value): bool\n    {\n";
        $out .= "        return in_array(\$value, self::values(), true);\n    }\n";
        $out .= "}\n";
        return $out;
    }

    private function listFile(ListDef $list): string
    {
        $item = $list->itemClass;
        $doc = self::docText($list->description === null ? null : self::ensurePeriod($list->description));
        if ($doc !== []) {
            $doc[] = '';
        }
        foreach (self::docText(
            'Lista no topo do contrato: não vira objeto. A consulta devolve `list<' . $item . '>`; '
            . 'esta classe só converte a lista. Origem: `' . $list->source . '`.'
        ) as $line) {
            $doc[] = $line;
        }
        $doc[] = '';
        $doc[] = "@phpstan-import-type {$item}Array from {$item}";
        $doc[] = "@phpstan-type {$list->name}Array list<{$item}|{$item}Array>";

        $out = self::fileHeader();
        $out .= "\nuse ParceleCart\\Sdk\\Internal\\ModelData;\n\n";
        $out .= self::docBlock('', $doc) . "\n";
        $out .= "final class {$list->name}\n{\n";
        $out .= "    private function __construct()\n    {\n    }\n\n";
        $out .= "    /**\n"
            . "     * Converte a lista da API (JSON decodificado) em objetos.\n"
            . "     *\n"
            . "     * @param array<mixed> \$data\n"
            . "     * @return list<{$item}>\n"
            . "     */\n"
            . "    public static function fromArray(array \$data): array\n"
            . "    {\n"
            . "        return ModelData::mapList(\$data, {$item}::class);\n"
            . "    }\n\n";
        $out .= "    /**\n"
            . "     * Converte a lista de objetos de volta para o formato da API.\n"
            . "     *\n"
            . "     * @param list<{$item}> \$items\n"
            . "     * @return list<array<string, mixed>>\n"
            . "     */\n"
            . "    public static function toArray(array \$items): array\n"
            . "    {\n"
            . "        return ModelData::listToArray(\$items) ?? [];\n"
            . "    }\n";
        $out .= "}\n";
        return $out;
    }
}

// ---------------------------------------------------------------------------
// Execução

/**
 * @param list<string> $argv
 */
function main(array $argv): int
{
    $root = dirname(__DIR__);
    $specPath = dirname($root) . '/openapi/openapi.json';
    $outDir = $root . '/src/Model';
    $check = in_array('--check', $argv, true);

    $json = file_get_contents($specPath);
    if ($json === false) {
        fwrite(STDERR, "Não consegui ler {$specPath}\n");
        return 1;
    }
    $spec = map(json_decode($json, true, 512, JSON_THROW_ON_ERROR), 'openapi.json');

    $registry = new Registry($spec);
    $registry->build();
    $files = (new Emitter($registry->types))->files();

    $existing = [];
    foreach (glob($outDir . '/*.php') ?: [] as $file) {
        $existing[basename($file)] = $file;
    }

    if ($check) {
        $problems = [];
        foreach ($files as $name => $content) {
            $path = $outDir . '/' . $name;
            if (!is_file($path)) {
                $problems[] = "faltando: src/Model/{$name}";
            } elseif (file_get_contents($path) !== $content) {
                $problems[] = "desatualizado: src/Model/{$name}";
            }
        }
        foreach (array_keys($existing) as $name) {
            if (!isset($files[$name])) {
                $problems[] = "sobrando: src/Model/{$name}";
            }
        }
        if ($problems !== []) {
            fwrite(STDERR, "Modelos desatualizados. Rode `php scripts/generate-models.php` e faça commit de:\n");
            foreach ($problems as $problem) {
                fwrite(STDERR, "  - {$problem}\n");
            }
            return 1;
        }
        echo 'Modelos em dia com openapi/openapi.json (' . count($files) . " arquivos).\n";
        return 0;
    }

    if (!is_dir($outDir) && !mkdir($outDir, 0777, true) && !is_dir($outDir)) {
        fwrite(STDERR, "Não consegui criar {$outDir}\n");
        return 1;
    }
    foreach ($existing as $name => $path) {
        if (!isset($files[$name])) {
            unlink($path);
        }
    }
    foreach ($files as $name => $content) {
        file_put_contents($outDir . '/' . $name, $content);
    }
    echo 'Modelos gerados: ' . count($files) . " arquivos em src/Model.\n";
    return 0;
}

/** @var list<string> $arguments */
$arguments = $_SERVER['argv'] ?? [];
exit(main($arguments));
