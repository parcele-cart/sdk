<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PaymentLinkListResponse()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkListResponseArray`). Origem: `components.schemas.PaymentLinkListResponse`.
 *
 * @phpstan-import-type PageInfoArray from PageInfo
 * @phpstan-import-type PaymentLinkListResponseEdgeArray from PaymentLinkListResponseEdge
 * @phpstan-type PaymentLinkListResponseArray array{
 *     pageInfo?: PageInfo|PageInfoArray|null,
 *     edges?: list<PaymentLinkListResponseEdge|PaymentLinkListResponseEdgeArray>|null
 * }
 */
final class PaymentLinkListResponse implements ModelInterface
{
    /**
     * Metadados de paginação (formato relay).
     */
    public ?PageInfo $pageInfo = null;

    /**
     * @var list<PaymentLinkListResponseEdge>|null
     */
    public ?array $edges = null;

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
        $model->pageInfo = ModelData::object($data, 'pageInfo', PageInfo::class);
        $model->edges = ModelData::objectList($data, 'edges', PaymentLinkListResponseEdge::class);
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
            'pageInfo' => $this->pageInfo !== null ? $this->pageInfo->toArray() : null,
            'edges' => ModelData::listToArray($this->edges),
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
