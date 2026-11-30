<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Dados do pagador.
 *
 * Monte com `new Customer()` e preencha as propriedades, ou use a forma em array
 * (`CustomerArray`). Origem: `components.schemas.Customer`.
 *
 * @phpstan-import-type AddressArray from Address
 * @phpstan-type CustomerArray array{
 *     name: string,
 *     email: string,
 *     document: string,
 *     ip?: string|null,
 *     address?: Address|AddressArray|null
 * }
 */
final class Customer implements ModelInterface
{
    /**
     * Nome completo do pagador.
     *
     * Obrigatório.
     */
    public ?string $name = null;

    /**
     * E-mail do pagador.
     *
     * Obrigatório.
     */
    public ?string $email = null;

    /**
     * CPF ou CNPJ do pagador (apenas números).
     *
     * Obrigatório.
     */
    public ?string $document = null;

    /**
     * IP de origem da requisição.
     */
    public ?string $ip = null;

    /**
     * Endereço do pagador. Se enviado, todos os campos são obrigatórios.
     */
    public ?Address $address = null;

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
        $model->name = ModelData::string($data, 'name');
        $model->email = ModelData::string($data, 'email');
        $model->document = ModelData::string($data, 'document');
        $model->ip = ModelData::string($data, 'ip');
        $model->address = ModelData::object($data, 'address', Address::class);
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
            'name' => $this->name,
            'email' => $this->email,
            'document' => $this->document,
            'ip' => $this->ip,
            'address' => $this->address !== null ? $this->address->toArray() : null,
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    public function jsonSerialize(): array
    {
        return $this->toArray();
    }

    /**
     * Esconde `document` em var_dump() e print_r().
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'name' => $this->name,
            'email' => $this->email,
            'document' => $this->document === null ? null : '***',
            'ip' => $this->ip,
            'address' => $this->address,
        ];
    }
}
