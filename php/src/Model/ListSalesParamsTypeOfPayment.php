<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `paths./v1/sale/list.get.parameters.typeOfPayment`.
 */
final class ListSalesParamsTypeOfPayment
{
    public const CREDITO_A_VISTA = 'Crédito à Vista';
    public const DEBITO = 'Débito';
    public const CREDITO_PARCELADO = 'Crédito Parcelado';
    public const CANCELAMENTO = 'Cancelamento';
    public const PIX = 'PIX';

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
        return [self::CREDITO_A_VISTA, self::DEBITO, self::CREDITO_PARCELADO, self::CANCELAMENTO, self::PIX];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
