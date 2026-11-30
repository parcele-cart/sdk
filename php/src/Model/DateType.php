<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Data de referência do filtro: `DUE_DATE` (vencimento), `CREATION` (criação), `UPDATE`
 * (última atualização), `PAYMENT_DATE` (pagamento).
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.DateType`.
 */
final class DateType
{
    public const DUE_DATE = 'DUE_DATE';
    public const CREATION = 'CREATION';
    public const UPDATE = 'UPDATE';
    public const PAYMENT_DATE = 'PAYMENT_DATE';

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
        return [self::DUE_DATE, self::CREATION, self::UPDATE, self::PAYMENT_DATE];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
