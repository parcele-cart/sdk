<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentLinkChargeDocument()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentLinkChargeDocumentArray`). Origem: `components.schemas.BolepixResult.properties.paymentLink.properties.chargeDocument`.
 *
 * @phpstan-type BolepixResultPaymentLinkChargeDocumentArray array{
 *     urlPdf?: string|null,
 *     urlImage?: string|null
 * }
 */
final class BolepixResultPaymentLinkChargeDocument implements ModelInterface
{
    public ?string $urlPdf = null;

    public ?string $urlImage = null;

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
        $model->urlImage = ModelData::string($data, 'urlImage');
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
            'urlImage' => $this->urlImage,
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
