<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceiptPdf()` e preencha as propriedades, ou use a forma em array
 * (`ReceiptPdfArray`). Origem: `components.schemas.ReceiptPdf`.
 *
 * @phpstan-import-type ReceiptPdfDataArray from ReceiptPdfData
 * @phpstan-type ReceiptPdfArray array{
 *     urlPdf?: string|null,
 *     data?: ReceiptPdfData|ReceiptPdfDataArray|null
 * }
 */
final class ReceiptPdf implements ModelInterface
{
    /**
     * URL temporária para download do PDF do comprovante.
     *
     * Pode vir `null`.
     */
    public ?string $urlPdf = null;

    public ?ReceiptPdfData $data = null;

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
        $model->urlPdf = ModelData::string($data, 'urlPdf');
        $model->data = ModelData::object($data, 'data', ReceiptPdfData::class);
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
            'urlPdf' => $this->urlPdf,
            'data' => $this->data !== null ? $this->data->toArray() : null,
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
