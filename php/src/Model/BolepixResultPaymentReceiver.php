<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentReceiver()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentReceiverArray`). Origem: `components.schemas.BolepixResult.properties.payment.properties.receiver`.
 *
 * @phpstan-type BolepixResultPaymentReceiverArray array{
 *     account?: string|null,
 *     document?: string|null,
 *     name?: string|null,
 *     postalCode?: string|null,
 *     publicArea?: string|null,
 *     city?: string|null,
 *     state?: string|null
 * }
 */
final class BolepixResultPaymentReceiver implements ModelInterface
{
    public ?string $account = null;

    public ?string $document = null;

    public ?string $name = null;

    public ?string $postalCode = null;

    public ?string $publicArea = null;

    public ?string $city = null;

    public ?string $state = null;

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
        $model->account = ModelData::string($data, 'account');
        $model->document = ModelData::string($data, 'document');
        $model->name = ModelData::string($data, 'name');
        $model->postalCode = ModelData::string($data, 'postalCode');
        $model->publicArea = ModelData::string($data, 'publicArea');
        $model->city = ModelData::string($data, 'city');
        $model->state = ModelData::string($data, 'state');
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
            'account' => $this->account,
            'document' => $this->document,
            'name' => $this->name,
            'postalCode' => $this->postalCode,
            'publicArea' => $this->publicArea,
            'city' => $this->city,
            'state' => $this->state,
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
