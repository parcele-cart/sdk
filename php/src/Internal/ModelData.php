<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\ModelInterface;

/**
 * Conversões usadas pelos modelos gerados. Uso interno do SDK.
 *
 * Na leitura o SDK é tolerante: campo ausente, nulo ou com tipo inesperado
 * vira `null`, e campo desconhecido é ignorado. Número em texto (`"3"`) é
 * aceito onde a API documenta número.
 *
 * @internal
 */
final class ModelData
{
    private function __construct()
    {
    }

    /**
     * @param array<mixed> $data
     */
    public static function string(array $data, string $key): ?string
    {
        return self::toString($data[$key] ?? null);
    }

    /**
     * @param array<mixed> $data
     */
    public static function int(array $data, string $key): ?int
    {
        return self::toInt($data[$key] ?? null);
    }

    /**
     * @param array<mixed> $data
     * @return int|float|null
     */
    public static function number(array $data, string $key)
    {
        return self::toNumber($data[$key] ?? null);
    }

    /**
     * @param array<mixed> $data
     */
    public static function bool(array $data, string $key): ?bool
    {
        return self::toBool($data[$key] ?? null);
    }

    /**
     * @param array<mixed> $data
     * @return list<string>|null
     */
    public static function stringList(array $data, string $key): ?array
    {
        $items = self::listOf($data, $key);
        if ($items === null) {
            return null;
        }
        $result = [];
        foreach ($items as $item) {
            $value = self::toString($item);
            if ($value !== null) {
                $result[] = $value;
            }
        }
        return $result;
    }

    /**
     * @param array<mixed> $data
     * @return list<int>|null
     */
    public static function intList(array $data, string $key): ?array
    {
        $items = self::listOf($data, $key);
        if ($items === null) {
            return null;
        }
        $result = [];
        foreach ($items as $item) {
            $value = self::toInt($item);
            if ($value !== null) {
                $result[] = $value;
            }
        }
        return $result;
    }

    /**
     * @param array<mixed> $data
     * @return list<int|float>|null
     */
    public static function numberList(array $data, string $key): ?array
    {
        $items = self::listOf($data, $key);
        if ($items === null) {
            return null;
        }
        $result = [];
        foreach ($items as $item) {
            $value = self::toNumber($item);
            if ($value !== null) {
                $result[] = $value;
            }
        }
        return $result;
    }

    /**
     * @param array<mixed> $data
     * @return list<bool>|null
     */
    public static function boolList(array $data, string $key): ?array
    {
        $items = self::listOf($data, $key);
        if ($items === null) {
            return null;
        }
        $result = [];
        foreach ($items as $item) {
            $value = self::toBool($item);
            if ($value !== null) {
                $result[] = $value;
            }
        }
        return $result;
    }

    /**
     * @template T of ModelInterface
     * @param array<mixed> $data
     * @param class-string<T> $class
     * @return T|null
     */
    public static function object(array $data, string $key, string $class): ?ModelInterface
    {
        $value = $data[$key] ?? null;
        if (!is_array($value)) {
            return null;
        }
        return $class::fromArray($value);
    }

    /**
     * @template T of ModelInterface
     * @param array<mixed> $data
     * @param class-string<T> $class
     * @return list<T>|null
     */
    public static function objectList(array $data, string $key, string $class): ?array
    {
        $items = self::listOf($data, $key);
        if ($items === null) {
            return null;
        }
        return self::mapList($items, $class);
    }

    /**
     * Converte cada item (array) da lista no modelo; item que não é array é ignorado.
     *
     * @template T of ModelInterface
     * @param array<mixed> $items
     * @param class-string<T> $class
     * @return list<T>
     */
    public static function mapList(array $items, string $class): array
    {
        $result = [];
        foreach ($items as $item) {
            if (is_array($item)) {
                $result[] = $class::fromArray($item);
            }
        }
        return $result;
    }

    /**
     * @param list<ModelInterface>|null $items
     * @return list<array<string, mixed>>|null
     */
    public static function listToArray(?array $items): ?array
    {
        if ($items === null) {
            return null;
        }
        $result = [];
        foreach ($items as $item) {
            $result[] = $item->toArray();
        }
        return $result;
    }

    /**
     * @param array<string, mixed> $fields
     * @return array<string, mixed>
     */
    public static function withoutNulls(array $fields): array
    {
        $result = [];
        foreach ($fields as $key => $value) {
            if ($value !== null) {
                $result[$key] = $value;
            }
        }
        return $result;
    }

    /**
     * Devolve o valor se for array; senão, um array vazio.
     *
     * @param mixed $value
     * @return array<mixed>
     */
    public static function asArray($value): array
    {
        return is_array($value) ? $value : [];
    }

    /**
     * @param array<mixed> $data
     * @return array<mixed>|null
     */
    private static function listOf(array $data, string $key): ?array
    {
        $value = $data[$key] ?? null;
        return is_array($value) ? $value : null;
    }

    /**
     * @param mixed $value
     */
    private static function toString($value): ?string
    {
        if (is_string($value)) {
            return $value;
        }
        if (is_int($value) || is_float($value)) {
            return (string) $value;
        }
        if (is_bool($value)) {
            return $value ? 'true' : 'false';
        }
        return null;
    }

    /**
     * @param mixed $value
     */
    private static function toInt($value): ?int
    {
        if (is_int($value)) {
            return $value;
        }
        if (is_float($value) && is_finite($value) && floor($value) === $value && abs($value) < PHP_INT_MAX) {
            return (int) $value;
        }
        if (is_string($value) && preg_match('/^\s*-?\d+\s*$/', $value) === 1) {
            return (int) trim($value);
        }
        return null;
    }

    /**
     * @param mixed $value
     * @return int|float|null
     */
    private static function toNumber($value)
    {
        if (is_int($value) || is_float($value)) {
            return $value;
        }
        if (is_string($value) && is_numeric(trim($value))) {
            $text = trim($value);
            return preg_match('/^-?\d+$/', $text) === 1 ? (int) $text : (float) $text;
        }
        return null;
    }

    /**
     * @param mixed $value
     */
    private static function toBool($value): ?bool
    {
        if (is_bool($value)) {
            return $value;
        }
        if ($value === 1 || $value === '1' || $value === 'true') {
            return true;
        }
        if ($value === 0 || $value === '0' || $value === 'false') {
            return false;
        }
        return null;
    }
}
