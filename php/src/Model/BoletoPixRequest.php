<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BoletoPixRequest()` e preencha as propriedades, ou use a forma em array
 * (`BoletoPixRequestArray`). Origem: `components.schemas.BoletoPixRequest`.
 *
 * @phpstan-import-type BoletoPixRequestPaymentArray from BoletoPixRequestPayment
 * @phpstan-import-type CustomerArray from Customer
 * @phpstan-type BoletoPixRequestArray array{
 *     customer: Customer|CustomerArray,
 *     payment: BoletoPixRequestPayment|BoletoPixRequestPaymentArray
 * }
 */
final class BoletoPixRequest implements ModelInterface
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
    public ?BoletoPixRequestPayment $payment = null;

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
        $model->payment = ModelData::object($data, 'payment', BoletoPixRequestPayment::class);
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
