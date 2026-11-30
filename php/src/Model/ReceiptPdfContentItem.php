<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceiptPdfContentItem()` e preencha as propriedades, ou use a forma em array
 * (`ReceiptPdfContentItemArray`). Origem: `components.schemas.ReceiptPdfContentItem`.
 *
 * @phpstan-type ReceiptPdfContentItemArray array{
 *     key?: string|null,
 *     value?: string|null,
 *     isLarge?: bool|null
 * }
 */
final class ReceiptPdfContentItem implements ModelInterface
{
    /**
     * Rótulo do campo.
     */
    public ?string $key = null;

    /**
     * Valor do campo.
     */
    public ?string $value = null;

    /**
     * Indica se o campo deve receber destaque visual.
     */
    public ?bool $isLarge = null;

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
        $model->key = ModelData::string($data, 'key');
        $model->value = ModelData::string($data, 'value');
        $model->isLarge = ModelData::bool($data, 'isLarge');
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
            'key' => $this->key,
            'value' => $this->value,
            'isLarge' => $this->isLarge,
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
