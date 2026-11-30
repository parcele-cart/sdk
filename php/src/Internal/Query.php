<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\ModelInterface;

/**
 * Parâmetros de consulta. Uso interno do SDK.
 *
 * @internal
 */
final class Query
{
    private function __construct()
    {
    }

    /**
     * Converte os parâmetros (modelo ou array) em texto. Vazios (null, '' e
     * lista vazia) ficam de fora, como manda o contrato.
     *
     * @param mixed $params
     * @param class-string<ModelInterface> $expected
     * @return array<string, string|list<string>>
     */
    public static function from($params, string $expected, string $method): array
    {
        if ($params instanceof ModelInterface && $params instanceof $expected) {
            $params = $params->toArray();
        } elseif (!is_array($params)) {
            $received = is_object($params) ? get_class($params) : gettype($params);
            $position = strrpos($expected, '\\');
            $short = $position === false ? $expected : substr($expected, $position + 1);
            throw new \InvalidArgumentException("{$method} espera {$short} ou array; recebeu {$received}.");
        }

        $query = [];
        foreach ($params as $key => $value) {
            $name = (string) $key;
            if (is_array($value)) {
                $items = [];
                foreach ($value as $item) {
                    $text = self::text($item, $name);
                    if ($text !== null) {
                        $items[] = $text;
                    }
                }
                if ($items !== []) {
                    $query[$name] = $items;
                }
                continue;
            }
            $text = self::text($value, $name);
            if ($text !== null) {
                $query[$name] = $text;
            }
        }
        return $query;
    }

    /**
     * Monta `a=1&b=2`, com codificação RFC 3986.
     *
     * @param array<string, string|list<string>> $query
     */
    public static function build(array $query): string
    {
        $pairs = [];
        foreach ($query as $name => $value) {
            foreach (is_array($value) ? $value : [$value] as $item) {
                $pairs[] = rawurlencode($name) . '=' . rawurlencode($item);
            }
        }
        return implode('&', $pairs);
    }

    /**
     * @param mixed $value
     */
    private static function text($value, string $name): ?string
    {
        if ($value === null || $value === '') {
            return null;
        }
        if (is_bool($value)) {
            return $value ? 'true' : 'false';
        }
        if (is_string($value) || is_int($value) || is_float($value)) {
            return (string) $value;
        }
        throw new \InvalidArgumentException("Parâmetro de consulta {$name} com valor não suportado.");
    }
}
