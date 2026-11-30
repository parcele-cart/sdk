<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceiptPdfDataHeader()` e preencha as propriedades, ou use a forma em array
 * (`ReceiptPdfDataHeaderArray`). Origem: `components.schemas.ReceiptPdf.properties.data.properties.header`.
 *
 * @phpstan-type ReceiptPdfDataHeaderArray array{
 *     imageBase64?: string|null,
 *     title?: string|null,
 *     description?: string|null
 * }
 */
final class ReceiptPdfDataHeader implements ModelInterface
{
    /**
     * Logo do estabelecimento em base64.
     */
    public ?string $imageBase64 = null;

    public ?string $title = null;

    public ?string $description = null;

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
        $model->imageBase64 = ModelData::string($data, 'imageBase64');
        $model->title = ModelData::string($data, 'title');
        $model->description = ModelData::string($data, 'description');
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
            'imageBase64' => $this->imageBase64,
            'title' => $this->title,
            'description' => $this->description,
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
