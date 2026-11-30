<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentLinkImageBase64QrCode()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentLinkImageBase64QrCodeArray`). Origem: `components.schemas.BolepixResult.properties.paymentLink.properties.imageBase64.properties.qrCode`.
 *
 * @phpstan-type BolepixResultPaymentLinkImageBase64QrCodeArray array{
 *     pix?: string|null,
 *     paymentLink?: string|null
 * }
 */
final class BolepixResultPaymentLinkImageBase64QrCode implements ModelInterface
{
    /**
     * QR Code Pix em base64.
     */
    public ?string $pix = null;

    /**
     * QR Code do link de pagamento em base64.
     */
    public ?string $paymentLink = null;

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
        $model->pix = ModelData::string($data, 'pix');
        $model->paymentLink = ModelData::string($data, 'paymentLink');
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
            'pix' => $this->pix,
            'paymentLink' => $this->paymentLink,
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
