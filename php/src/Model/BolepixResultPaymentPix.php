<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentPix()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentPixArray`). Origem: `components.schemas.BolepixResult.properties.payment.properties.pix`.
 *
 * @phpstan-type BolepixResultPaymentPixArray array{
 *     transactionId?: string|null,
 *     transactionIdentification?: string|null,
 *     status?: string|null,
 *     key?: string|null,
 *     emv?: string|null,
 *     amount?: int|float|null
 * }
 */
final class BolepixResultPaymentPix implements ModelInterface
{
    public ?string $transactionId = null;

    public ?string $transactionIdentification = null;

    public ?string $status = null;

    public ?string $key = null;

    /**
     * Código Pix copia e cola.
     */
    public ?string $emv = null;

    /**
     * @var int|float|null
     */
    public $amount;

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
        $model->transactionId = ModelData::string($data, 'transactionId');
        $model->transactionIdentification = ModelData::string($data, 'transactionIdentification');
        $model->status = ModelData::string($data, 'status');
        $model->key = ModelData::string($data, 'key');
        $model->emv = ModelData::string($data, 'emv');
        $model->amount = ModelData::number($data, 'amount');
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
            'transactionId' => $this->transactionId,
            'transactionIdentification' => $this->transactionIdentification,
            'status' => $this->status,
            'key' => $this->key,
            'emv' => $this->emv,
            'amount' => $this->amount,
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
