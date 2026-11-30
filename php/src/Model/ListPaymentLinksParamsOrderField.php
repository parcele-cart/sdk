<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `paths./v1/payment-link/list.get.parameters.orderField`.
 */
final class ListPaymentLinksParamsOrderField
{
    public const ID = 'id';
    public const VALUELIQUID = 'valueLiquid';
    public const EXPIRATIONDATE = 'expirationDate';
    public const CREATEDAT = 'createdAt';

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
        return [self::ID, self::VALUELIQUID, self::EXPIRATIONDATE, self::CREATEDAT];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
