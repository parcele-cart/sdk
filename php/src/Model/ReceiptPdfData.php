<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceiptPdfData()` e preencha as propriedades, ou use a forma em array
 * (`ReceiptPdfDataArray`). Origem: `components.schemas.ReceiptPdf.properties.data`.
 *
 * @phpstan-import-type ReceiptPdfDataBodyItemArray from ReceiptPdfDataBodyItem
 * @phpstan-import-type ReceiptPdfDataHeaderArray from ReceiptPdfDataHeader
 * @phpstan-type ReceiptPdfDataArray array{
 *     header?: ReceiptPdfDataHeader|ReceiptPdfDataHeaderArray|null,
 *     body?: list<ReceiptPdfDataBodyItem|ReceiptPdfDataBodyItemArray>|null
 * }
 */
final class ReceiptPdfData implements ModelInterface
{
    public ?ReceiptPdfDataHeader $header = null;

    /**
     * @var list<ReceiptPdfDataBodyItem>|null
     */
    public ?array $body = null;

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
        $model->header = ModelData::object($data, 'header', ReceiptPdfDataHeader::class);
        $model->body = ModelData::objectList($data, 'body', ReceiptPdfDataBodyItem::class);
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
            'header' => $this->header !== null ? $this->header->toArray() : null,
            'body' => ModelData::listToArray($this->body),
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
