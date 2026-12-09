<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Opcional. Quem paga a taxa do cartão de crédito na simulação: `CUSTOMER` (repassa:
 * `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount`
 * igual ao valor). **Sem o campo**, a simulação repassa, como sempre (o mesmo que
 * `CUSTOMER`).
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.FeeSimulationRequest.properties.feePayer`.
 */
final class FeeSimulationRequestFeePayer
{
    public const CUSTOMER = 'CUSTOMER';
    public const ESTABLISHMENT = 'ESTABLISHMENT';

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
        return [self::CUSTOMER, self::ESTABLISHMENT];
    }

    /**
     * Indica se o valor é um dos conhecidos pelo SDK.
     */
    public static function isKnown(?string $value): bool
    {
        return in_array($value, self::values(), true);
    }
}
