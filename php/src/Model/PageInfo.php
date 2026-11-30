<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Metadados de paginação (formato relay).
 *
 * Monte com `new PageInfo()` e preencha as propriedades, ou use a forma em array
 * (`PageInfoArray`). Origem: `components.schemas.PageInfo`.
 *
 * @phpstan-type PageInfoArray array{
 *     totalPages?: int|null,
 *     totalItems?: int|null,
 *     itemsPerPage?: int|null,
 *     currentPage?: int|null,
 *     hasPreviousPage?: bool|null,
 *     hasNextPage?: bool|null
 * }
 */
final class PageInfo implements ModelInterface
{
    public ?int $totalPages = null;

    public ?int $totalItems = null;

    public ?int $itemsPerPage = null;

    public ?int $currentPage = null;

    public ?bool $hasPreviousPage = null;

    public ?bool $hasNextPage = null;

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
        $model->totalPages = ModelData::int($data, 'totalPages');
        $model->totalItems = ModelData::int($data, 'totalItems');
        $model->itemsPerPage = ModelData::int($data, 'itemsPerPage');
        $model->currentPage = ModelData::int($data, 'currentPage');
        $model->hasPreviousPage = ModelData::bool($data, 'hasPreviousPage');
        $model->hasNextPage = ModelData::bool($data, 'hasNextPage');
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
            'totalPages' => $this->totalPages,
            'totalItems' => $this->totalItems,
            'itemsPerPage' => $this->itemsPerPage,
            'currentPage' => $this->currentPage,
            'hasPreviousPage' => $this->hasPreviousPage,
            'hasNextPage' => $this->hasNextPage,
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
