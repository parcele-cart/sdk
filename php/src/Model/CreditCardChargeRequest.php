<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new CreditCardChargeRequest()` e preencha as propriedades, ou use a forma em array
 * (`CreditCardChargeRequestArray`). Origem: `components.schemas.CreditCardChargeRequest`.
 *
 * @phpstan-import-type CardInfoArray from CardInfo
 * @phpstan-import-type CreditCardChargeRequestPaymentArray from CreditCardChargeRequestPayment
 * @phpstan-import-type CreditCardChargeRequestPaymentLinkArray from CreditCardChargeRequestPaymentLink
 * @phpstan-import-type CustomerArray from Customer
 * @phpstan-type CreditCardChargeRequestArray array{
 *     customer: Customer|CustomerArray,
 *     payment: CreditCardChargeRequestPayment|CreditCardChargeRequestPaymentArray,
 *     cardInfo: CardInfo|CardInfoArray,
 *     paymentLink: CreditCardChargeRequestPaymentLink|CreditCardChargeRequestPaymentLinkArray
 * }
 */
final class CreditCardChargeRequest implements ModelInterface
{
    /**
     * Dados do pagador.
     *
     * Obrigatório.
     */
    public ?Customer $customer = null;

    /**
     * Obrigatório.
     */
    public ?CreditCardChargeRequestPayment $payment = null;

    /**
     * Dados do cartão de crédito.
     *
     * Obrigatório.
     */
    public ?CardInfo $cardInfo = null;

    /**
     * Obrigatório.
     */
    public ?CreditCardChargeRequestPaymentLink $paymentLink = null;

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
        $model->customer = ModelData::object($data, 'customer', Customer::class);
        $model->payment = ModelData::object($data, 'payment', CreditCardChargeRequestPayment::class);
        $model->cardInfo = ModelData::object($data, 'cardInfo', CardInfo::class);
        $model->paymentLink = ModelData::object($data, 'paymentLink', CreditCardChargeRequestPaymentLink::class);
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
            'customer' => $this->customer !== null ? $this->customer->toArray() : null,
            'payment' => $this->payment !== null ? $this->payment->toArray() : null,
            'cardInfo' => $this->cardInfo !== null ? $this->cardInfo->toArray() : null,
            'paymentLink' => $this->paymentLink !== null ? $this->paymentLink->toArray() : null,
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
