<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new CreditCardChargeRequestPayment()` e preencha as propriedades, ou use a forma em array
 * (`CreditCardChargeRequestPaymentArray`). Origem: `components.schemas.CreditCardChargeRequest.properties.payment`.
 *
 * @phpstan-type CreditCardChargeRequestPaymentArray array{
 *     paymentMethod: CreditCardChargeRequestPaymentPaymentMethod::*,
 *     installment: int,
 *     feePayer?: CreditCardChargeRequestPaymentFeePayer::*|null
 * }
 */
final class CreditCardChargeRequestPayment implements ModelInterface
{
    /**
     * Obrigatório. Padrão na API: `CREDIT_CARD`. Valores em {@see
     * CreditCardChargeRequestPaymentPaymentMethod}.
     *
     * @var CreditCardChargeRequestPaymentPaymentMethod::*|null
     */
    public ?string $paymentMethod = null;

    /**
     * Número de parcelas.
     *
     * Obrigatório. Padrão na API: `18`.
     */
    public ?int $installment = null;

    /**
     * Opcional. Quem paga a taxa do cartão nesta cobrança: `CUSTOMER` (repassa: o cartão é
     * cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou
     * `ESTABLISHMENT` (absorve: o cartão é cobrado no valor do serviço e o estabelecimento
     * recebe descontada a taxa). Com o campo, `paymentLink.valueBrute` é o valor do serviço.
     * **Sem o campo**, vale o cálculo de sempre: `valueBrute` é o valor cobrado no cartão, a
     * cobrança nasce com `valueBrute` menos a taxa da parcela e o pagador paga a taxa.
     *
     * Valores em {@see CreditCardChargeRequestPaymentFeePayer}.
     *
     * @var CreditCardChargeRequestPaymentFeePayer::*|null
     */
    public ?string $feePayer = null;

    /**
     * Monta o objeto a partir de um array no formato da API (por exemplo, o JSON da
     * resposta já decodificado). Campos desconhecidos são ignorados.
     *
     * @param array<mixed> $data
     * @return static
     */
    public static function fromArray(array $data): self
    {
        $model = new self();
        /** @var CreditCardChargeRequestPaymentPaymentMethod::*|null $value */
        $value = ModelData::string($data, 'paymentMethod');
        $model->paymentMethod = $value;
        $model->installment = ModelData::int($data, 'installment');
        /** @var CreditCardChargeRequestPaymentFeePayer::*|null $value */
        $value = ModelData::string($data, 'feePayer');
        $model->feePayer = $value;
        return $model;
    }

    /**
     * Converte para array no formato da API. Campos nulos ficam de fora.
     *
     * @return array<string, mixed>
     */
    public function toArray(): array
    {
        return ModelData::withoutNulls([
            'paymentMethod' => $this->paymentMethod,
            'installment' => $this->installment,
            'feePayer' => $this->feePayer,
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    public function jsonSerialize(): array
    {
        return $this->toArray();
    }
}
