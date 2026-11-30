<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceiptPdfDataBodyItem()` e preencha as propriedades, ou use a forma em array
 * (`ReceiptPdfDataBodyItemArray`). Origem: `components.schemas.ReceiptPdf.properties.data.properties.body.items`.
 *
 * @phpstan-import-type ReceiptPdfContentItemArray from ReceiptPdfContentItem
 * @phpstan-type ReceiptPdfDataBodyItemArray array{
 *     title?: string|null,
 *     content?: list<ReceiptPdfContentItem|ReceiptPdfContentItemArray>|null
 * }
 */
final class ReceiptPdfDataBodyItem implements ModelInterface
{
    public ?string $title = null;

    /**
     * @var list<ReceiptPdfContentItem>|null
     */
    public ?array $content = null;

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
        $model->title = ModelData::string($data, 'title');
        $model->content = ModelData::objectList($data, 'content', ReceiptPdfContentItem::class);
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
            'title' => $this->title,
            'content' => ModelData::listToArray($this->content),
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
