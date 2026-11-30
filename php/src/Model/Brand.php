<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Bandeira do cartão.
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem: `components.schemas.Brand`.
 */
final class Brand
{
    public const VISA = 'VISA';
    public const MASTERCARD = 'MASTERCARD';
    public const MAESTRO = 'MAESTRO';
    public const ELO_CREDITO = 'ELO CREDITO';
    public const VISA_ELECTRON = 'VISA ELECTRON';
    public const ELO_DEBITO = 'ELO DÉBITO';
    public const AMEX = 'AMEX';
    public const HIPERCARD = 'HIPERCARD';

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
        return [self::VISA, self::MASTERCARD, self::MAESTRO, self::ELO_CREDITO, self::VISA_ELECTRON, self::ELO_DEBITO, self::AMEX, self::HIPERCARD];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
