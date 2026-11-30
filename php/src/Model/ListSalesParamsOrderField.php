<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `paths./v1/sale/list.get.parameters.orderField`.
 */
final class ListSalesParamsOrderField
{
    public const ID = 'id';
    public const DATEOFSALE = 'dateOfSale';
    public const DATEOFRECEIVABLES = 'dateOfReceivables';
    public const VALUELIQUID = 'valueLiquid';
    public const VALUEBRUTE = 'valueBrute';
    public const BRAND = 'brand';
    public const INSTALLMENT = 'installment';
    public const TYPEOFPAYMENT = 'typeOfPayment';
    public const TYPEOFSALE = 'typeOfSale';
    public const CARDNUMBER = 'cardNumber';
    public const CARDHOLDER = 'cardHolder';
    public const STATUS = 'status';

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
        return [self::ID, self::DATEOFSALE, self::DATEOFRECEIVABLES, self::VALUELIQUID, self::VALUEBRUTE, self::BRAND, self::INSTALLMENT, self::TYPEOFPAYMENT, self::TYPEOFSALE, self::CARDNUMBER, self::CARDHOLDER, self::STATUS];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
