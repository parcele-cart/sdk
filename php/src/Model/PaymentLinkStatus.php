<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Status do link de pagamento.
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.PaymentLinkStatus`.
 */
final class PaymentLinkStatus
{
    public const PENDENTE = 'PENDENTE';
    public const PROCESSANDO = 'PROCESSANDO';
    public const PAGO = 'PAGO';
    public const EXPIRADO = 'EXPIRADO';
    public const CANCELADO = 'CANCELADO';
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
        return [self::PENDENTE, self::PROCESSANDO, self::PAGO, self::EXPIRADO, self::CANCELADO, self::ESTORNADA];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
