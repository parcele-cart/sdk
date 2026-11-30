<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResult()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultArray`). Origem: `components.schemas.BolepixResult`.
 *
 * @phpstan-import-type BolepixResultPaymentArray from BolepixResultPayment
 * @phpstan-import-type BolepixResultPaymentLinkArray from BolepixResultPaymentLink
 * @phpstan-type BolepixResultArray array{
 *     paymentLink?: BolepixResultPaymentLink|BolepixResultPaymentLinkArray|null,
 *     payment?: BolepixResultPayment|BolepixResultPaymentArray|null,
 *     status?: string|null,
 *     message?: string|null,
 *     errors?: list<string>|null
 * }
 */
final class BolepixResult implements ModelInterface
{
    public ?BolepixResultPaymentLink $paymentLink = null;

    public ?BolepixResultPayment $payment = null;

    public ?string $status = null;

    public ?string $message = null;

    /**
     * @var list<string>|null
     */
    public ?array $errors = null;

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
        $model->paymentLink = ModelData::object($data, 'paymentLink', BolepixResultPaymentLink::class);
        $model->payment = ModelData::object($data, 'payment', BolepixResultPayment::class);
        $model->status = ModelData::string($data, 'status');
        $model->message = ModelData::string($data, 'message');
        $model->errors = ModelData::stringList($data, 'errors');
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
            'paymentLink' => $this->paymentLink !== null ? $this->paymentLink->toArray() : null,
            'payment' => $this->payment !== null ? $this->payment->toArray() : null,
            'status' => $this->status,
            'message' => $this->message,
            'errors' => $this->errors,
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
