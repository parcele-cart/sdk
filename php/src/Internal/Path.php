<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

/**
 * Parâmetros de caminho. Uso interno do SDK.
 *
 * @internal
 */
final class Path
{
    private function __construct()
    {
    }

    /**
     * Codifica um parâmetro de caminho e recusa valor vazio, `.` e `..`
     * (que mudariam a rota: `/v1/sale/..` vira `/v1/`).
     *
     * @param mixed $value
     * @param string $name Como o parâmetro aparece na mensagem ("o id da venda").
     */
    public static function segment($value, string $name): string
    {
        if (is_int($value)) {
            $value = (string) $value;
        }
        if (!is_string($value) || trim($value) === '') {
            throw new \InvalidArgumentException("Informe {$name}.");
        }
        $text = trim($value);
        if ($text === '.' || $text === '..') {
            throw new \InvalidArgumentException("Informe {$name}: '.' e '..' não são aceitos.");
        }
        return rawurlencode($text);
    }

    /**
     * Número vira texto com dois dígitos (9 vira "09"); texto passa como veio.
     *
     * @param mixed $value
     */
    public static function twoDigits($value, string $name): string
    {
        if (is_int($value)) {
            if ($value < 0) {
                throw new \InvalidArgumentException("Informe {$name} (número positivo).");
            }
            return sprintf('%02d', $value);
        }
        return self::segment($value, $name);
    }
}
