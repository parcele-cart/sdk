<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PaymentLinkListNode()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkListNodeArray`). Origem: `components.schemas.PaymentLinkListNode`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-import-type PaymentLinkListNodePaymentArray from PaymentLinkListNodePayment
 * @phpstan-type PaymentLinkListNodeArray array{
 *     id?: string|null,
 *     orders?: list<OrderInput|OrderInputArray>|null,
 *     valueLiquid?: int|float|null,
 *     expirationDate?: string|null,
 *     paymentDate?: string|null,
 *     paymentUrl?: string|null,
 *     availableLinkMethods?: string|null,
 *     status?: PaymentLinkStatus::*|null,
 *     pixRedirectUrl?: string|null,
 *     payments?: list<PaymentLinkListNodePayment|PaymentLinkListNodePaymentArray>|null,
 *     dateTimePtBr?: string|null,
 *     createdAt?: string|null,
 *     updatedAt?: string|null
 * }
 */
final class PaymentLinkListNode implements ModelInterface
{
    public ?string $id = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    /**
     * Valor líquido, em reais.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    public ?string $expirationDate = null;

    /**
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
     * @var list<PaymentLinkListNodePayment>|null
     */
    public ?array $payments = null;

    /**
     * Data e hora no fuso de São Paulo (`AAAA-MM-DD HH:mm:ss`).
     */
    public ?string $dateTimePtBr = null;

    public ?string $createdAt = null;

    public ?string $updatedAt = null;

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
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->paymentDate = ModelData::string($data, 'paymentDate');
        $model->paymentUrl = ModelData::string($data, 'paymentUrl');
        $model->availableLinkMethods = ModelData::string($data, 'availableLinkMethods');
        /** @var PaymentLinkStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->pixRedirectUrl = ModelData::string($data, 'pixRedirectUrl');
        $model->payments = ModelData::objectList($data, 'payments', PaymentLinkListNodePayment::class);
        $model->dateTimePtBr = ModelData::string($data, 'dateTimePtBr');
        $model->createdAt = ModelData::string($data, 'createdAt');
        $model->updatedAt = ModelData::string($data, 'updatedAt');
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
            'orders' => ModelData::listToArray($this->orders),
            'valueLiquid' => $this->valueLiquid,
            'expirationDate' => $this->expirationDate,
            'paymentDate' => $this->paymentDate,
            'paymentUrl' => $this->paymentUrl,
            'availableLinkMethods' => $this->availableLinkMethods,
            'status' => $this->status,
            'pixRedirectUrl' => $this->pixRedirectUrl,
            'payments' => ModelData::listToArray($this->payments),
            'dateTimePtBr' => $this->dateTimePtBr,
            'createdAt' => $this->createdAt,
            'updatedAt' => $this->updatedAt,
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
