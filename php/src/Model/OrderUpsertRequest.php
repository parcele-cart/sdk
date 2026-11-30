<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new OrderUpsertRequest()` e preencha as propriedades, ou use a forma em array
 * (`OrderUpsertRequestArray`). Origem: `components.schemas.OrderUpsertRequest`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type OrderUpsertRequestArray array{
 *     idTypeAllocated: string,
 *     typeAllocated: TypeAllocated::*,
 *     orders?: list<OrderInput|OrderInputArray>|null
 * }
 */
final class OrderUpsertRequest implements ModelInterface
{
    /**
     * Identificador da venda ou do link de pagamento.
     *
     * Obrigatório.
     */
    public ?string $idTypeAllocated = null;

    /**
     * Alvo da associação de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda).
     *
     * Obrigatório. Valores em {@see TypeAllocated}.
     *
     * @var TypeAllocated::*|null
     */
    public ?string $typeAllocated = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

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
        $model->idTypeAllocated = ModelData::string($data, 'idTypeAllocated');
        /** @var TypeAllocated::*|null $value */
        $value = ModelData::string($data, 'typeAllocated');
        $model->typeAllocated = $value;
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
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
            'idTypeAllocated' => $this->idTypeAllocated,
            'typeAllocated' => $this->typeAllocated,
            'orders' => ModelData::listToArray($this->orders),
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
