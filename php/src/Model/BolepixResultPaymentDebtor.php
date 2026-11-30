<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentDebtor()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentDebtorArray`). Origem: `components.schemas.BolepixResult.properties.payment.properties.debtor`.
 *
 * @phpstan-type BolepixResultPaymentDebtorArray array{
 *     postalCode?: string|null,
 *     name?: string|null,
 *     document?: string|null,
 *     publicArea?: string|null,
 *     number?: string|null,
 *     complement?: string|null,
 *     neighborhood?: string|null,
 *     city?: string|null,
 *     state?: string|null
 * }
 */
final class BolepixResultPaymentDebtor implements ModelInterface
{
    public ?string $postalCode = null;

    public ?string $name = null;

    public ?string $document = null;

    public ?string $publicArea = null;

    public ?string $number = null;

    /**
     * Pode vir `null`.
     */
    public ?string $complement = null;

    public ?string $neighborhood = null;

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
        $model->postalCode = ModelData::string($data, 'postalCode');
        $model->name = ModelData::string($data, 'name');
        $model->document = ModelData::string($data, 'document');
        $model->publicArea = ModelData::string($data, 'publicArea');
        $model->number = ModelData::string($data, 'number');
        $model->complement = ModelData::string($data, 'complement');
        $model->neighborhood = ModelData::string($data, 'neighborhood');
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
            'postalCode' => $this->postalCode,
            'name' => $this->name,
            'document' => $this->document,
            'publicArea' => $this->publicArea,
            'number' => $this->number,
            'complement' => $this->complement,
            'neighborhood' => $this->neighborhood,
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
