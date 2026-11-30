<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new SaleListResponseEdge()` e preencha as propriedades, ou use a forma em array
 * (`SaleListResponseEdgeArray`). Origem: `components.schemas.SaleListResponse.properties.edges.items`.
 *
 * @phpstan-import-type SaleListNodeArray from SaleListNode
 * @phpstan-type SaleListResponseEdgeArray array{
 *     cursor?: string|null,
 *     node?: SaleListNode|SaleListNodeArray|null
 * }
 */
final class SaleListResponseEdge implements ModelInterface
{
    public ?string $cursor = null;

    public ?SaleListNode $node = null;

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
        $model->cursor = ModelData::string($data, 'cursor');
        $model->node = ModelData::object($data, 'node', SaleListNode::class);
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
            'cursor' => $this->cursor,
            'node' => $this->node !== null ? $this->node->toArray() : null,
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
