<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Status da venda.
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.SaleStatus`.
 */
final class SaleStatus
{
    public const PENDENTE = 'PENDENTE';
    public const CONFIRMADA = 'CONFIRMADA';
    public const DESFEITA = 'DESFEITA';
    public const NEGADA = 'NEGADA';
    public const ESTORNADA = 'ESTORNADA';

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
        return [self::PENDENTE, self::CONFIRMADA, self::DESFEITA, self::NEGADA, self::ESTORNADA];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
