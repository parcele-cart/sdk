<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PaymentLinkListNodePayment()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkListNodePaymentArray`). Origem: `components.schemas.PaymentLinkListNode.properties.payments.items`.
 *
 * @phpstan-type PaymentLinkListNodePaymentArray array{
 *     type?: string|null,
 *     status?: string|null,
 *     createdAt?: string|null
 * }
 */
final class PaymentLinkListNodePayment implements ModelInterface
{
    /**
     * `CARD` ou `PIX`.
     */
    public ?string $type = null;

    public ?string $status = null;

    public ?string $createdAt = null;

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
        $model->type = ModelData::string($data, 'type');
        $model->status = ModelData::string($data, 'status');
        $model->createdAt = ModelData::string($data, 'createdAt');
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
            'type' => $this->type,
            'status' => $this->status,
            'createdAt' => $this->createdAt,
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
