<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Pedido associado a uma cobrança ou venda.
 *
 * Monte com `new Order()` e preencha as propriedades, ou use a forma em array
 * (`OrderArray`). Origem: `components.schemas.Order`.
 *
 * @phpstan-type OrderArray array{
 *     orderIds: list<string>,
 *     type?: string|null,
 *     description?: string|null,
 *     id?: string|null
 * }
 */
final class Order implements ModelInterface
{
    /**
     * Códigos de identificação do pedido.
     *
     * Obrigatório. Padrão na API: `[]`.
     *
     * @var list<string>|null
     */
    public ?array $orderIds = null;

    /**
     * Tipo do pedido (livre).
     */
    public ?string $type = null;

    /**
     * Descrição do pedido.
     */
    public ?string $description = null;

    /**
     * Identificador interno do pedido.
     */
    public ?string $id = null;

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
        $model->orderIds = ModelData::stringList($data, 'orderIds');
        $model->type = ModelData::string($data, 'type');
        $model->description = ModelData::string($data, 'description');
        $model->id = ModelData::string($data, 'id');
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
            'orderIds' => $this->orderIds,
            'type' => $this->type,
            'description' => $this->description,
            'id' => $this->id,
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
