<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Detalhes de um link de pagamento.
 *
 * Monte com `new PaymentLinkDetail()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkDetailArray`). Origem: `components.schemas.PaymentLinkDetail`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-import-type PaymentLinkPaymentAttemptArray from PaymentLinkPaymentAttempt
 * @phpstan-type PaymentLinkDetailArray array{
 *     id?: string|null,
 *     valueLiquid?: int|float|null,
 *     expirationDate?: string|null,
 *     paymentDate?: string|null,
 *     paymentUrl?: string|null,
 *     availableLinkMethods?: string|null,
 *     status?: PaymentLinkStatus::*|null,
 *     pixRedirectUrl?: string|null,
 *     orders?: list<OrderInput|OrderInputArray>|null,
 *     payments?: list<PaymentLinkPaymentAttempt|PaymentLinkPaymentAttemptArray>|null
 * }
 */
final class PaymentLinkDetail implements ModelInterface
{
    public ?string $id = null;

    /**
     * Valor líquido, em reais.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    public ?string $expirationDate = null;

    /**
     * Data do pagamento, quando pago.
     *
     * Pode vir `null`.
     */
    public ?string $paymentDate = null;

    public ?string $paymentUrl = null;

    public ?string $availableLinkMethods = null;

    /**
     * Status do link de pagamento.
     *
     * Valores em {@see PaymentLinkStatus}.
     *
     * @var PaymentLinkStatus::*|null
     */
    public ?string $status = null;

    /**
     * Pode vir `null`.
     */
    public ?string $pixRedirectUrl = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    /**
     * @var list<PaymentLinkPaymentAttempt>|null
     */
    public ?array $payments = null;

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
        $model->id = ModelData::string($data, 'id');
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->paymentDate = ModelData::string($data, 'paymentDate');
        $model->paymentUrl = ModelData::string($data, 'paymentUrl');
        $model->availableLinkMethods = ModelData::string($data, 'availableLinkMethods');
        /** @var PaymentLinkStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->pixRedirectUrl = ModelData::string($data, 'pixRedirectUrl');
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        $model->payments = ModelData::objectList($data, 'payments', PaymentLinkPaymentAttempt::class);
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
            'id' => $this->id,
            'valueLiquid' => $this->valueLiquid,
            'expirationDate' => $this->expirationDate,
            'paymentDate' => $this->paymentDate,
            'paymentUrl' => $this->paymentUrl,
            'availableLinkMethods' => $this->availableLinkMethods,
            'status' => $this->status,
            'pixRedirectUrl' => $this->pixRedirectUrl,
            'orders' => ModelData::listToArray($this->orders),
            'payments' => ModelData::listToArray($this->payments),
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
