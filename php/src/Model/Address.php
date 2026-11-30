<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Endereço do pagador. Se enviado, todos os campos são obrigatórios.
 *
 * Monte com `new Address()` e preencha as propriedades, ou use a forma em array
 * (`AddressArray`). Origem: `components.schemas.Address`.
 *
 * @phpstan-type AddressArray array{
 *     postalCode?: string|null,
 *     street?: string|null,
 *     number?: string|null,
 *     complement?: string|null,
 *     neighborhood?: string|null,
 *     city?: string|null,
 *     state?: string|null
 * }
 */
final class Address implements ModelInterface
{
    /**
     * CEP (apenas números).
     */
    public ?string $postalCode = null;

    /**
     * Logradouro.
     */
    public ?string $street = null;

    /**
     * Número.
     */
    public ?string $number = null;

    /**
     * Complemento.
     */
    public ?string $complement = null;

    /**
     * Bairro.
     */
    public ?string $neighborhood = null;

    /**
     * Cidade.
     */
    public ?string $city = null;

    /**
     * UF.
     */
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
        $model->street = ModelData::string($data, 'street');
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
            'street' => $this->street,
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
