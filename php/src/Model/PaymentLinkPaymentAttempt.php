<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PaymentLinkPaymentAttempt()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkPaymentAttemptArray`). Origem: `components.schemas.PaymentLinkPaymentAttempt`.
 *
 * @phpstan-type PaymentLinkPaymentAttemptArray array{
 *     id_sale?: string|null,
 *     type?: PaymentInstrument::*|null,
 *     status?: string|null,
 *     createdAt?: string|null
 * }
 */
final class PaymentLinkPaymentAttempt implements ModelInterface
{
    /**
     * Identificador da venda gerada, quando o status é `PAGO`.
     *
     * Pode vir `null`.
     */
    public ?string $id_sale = null;

    /**
     * Instrumento usado na tentativa de pagamento.
     *
     * Valores em {@see PaymentInstrument}.
     *
     * @var PaymentInstrument::*|null
     */
    public ?string $type = null;

    /**
     * Status da tentativa de pagamento.
     */
    public ?string $status = null;

    /**
     * Data e hora da tentativa.
     */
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
        $model->id_sale = ModelData::string($data, 'id_sale');
        /** @var PaymentInstrument::*|null $value */
        $value = ModelData::string($data, 'type');
        $model->type = $value;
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
            'id_sale' => $this->id_sale,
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
