<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new CreditCardChargeResult()` e preencha as propriedades, ou use a forma em array
 * (`CreditCardChargeResultArray`). Origem: `components.schemas.CreditCardChargeResult`.
 *
 * @phpstan-type CreditCardChargeResultArray array{
 *     idPaymentLink?: string|null,
 *     status?: CreditCardChargeResultStatus::*|null,
 *     message?: string|null,
 *     feePayer?: CreditCardChargeResultFeePayer::*|null
 * }
 */
final class CreditCardChargeResult implements ModelInterface
{
    public ?string $idPaymentLink = null;

    /**
     * Status da cobrança.
     *
     * Valores em {@see CreditCardChargeResultStatus}.
     *
     * @var CreditCardChargeResultStatus::*|null
     */
    public ?string $status = null;

    /**
     * Mensagem amigável de status.
     */
    public ?string $message = null;

    /**
     * Só quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobrança.
     *
     * Valores em {@see CreditCardChargeResultFeePayer}.
     *
     * @var CreditCardChargeResultFeePayer::*|null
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
        $model->idPaymentLink = ModelData::string($data, 'idPaymentLink');
        /** @var CreditCardChargeResultStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->message = ModelData::string($data, 'message');
        /** @var CreditCardChargeResultFeePayer::*|null $value */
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
            'idPaymentLink' => $this->idPaymentLink,
            'status' => $this->status,
            'message' => $this->message,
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
