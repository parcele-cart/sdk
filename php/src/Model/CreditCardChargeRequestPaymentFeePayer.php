<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

/**
 * Opcional. Quem paga a taxa do cartão nesta cobrança: `CUSTOMER` (repassa: o cartão é
 * cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou
 * `ESTABLISHMENT` (absorve: o cartão é cobrado no valor do serviço e o estabelecimento
 * recebe descontada a taxa). Com o campo, `paymentLink.valueBrute` é o valor do serviço.
 * **Sem o campo**, vale o cálculo de sempre: `valueBrute` é o valor cobrado no cartão, a
 * cobrança nasce com `valueBrute` menos a taxa da parcela e o pagador paga a taxa.
 *
 * Valores conhecidos, como constantes de texto. A propriedade continua string: um valor novo
 * que a API passe a devolver chega como texto, sem erro. Origem:
 * `components.schemas.CreditCardChargeRequest.properties.payment.properties.feePayer`.
 */
final class CreditCardChargeRequestPaymentFeePayer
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
