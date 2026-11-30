<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Orientação da ordenação.
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.OrderOrientation`.
 */
final class OrderOrientation
{
    public const ASC = 'ASC';
    public const DESC = 'DESC';

    private function __construct()
    {
    }

    /**
     * Todos os valores conhecidos pelo SDK.
     *
     * @return list<self::*>
     */
    public static function values(): array
    {
        return [self::ASC, self::DESC];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
