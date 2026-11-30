<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PixQrCodeResultPixQrCodeQrcode()` e preencha as propriedades, ou use a forma em array
 * (`PixQrCodeResultPixQrCodeQrcodeArray`). Origem: `components.schemas.PixQrCodeResult.properties.pixQrCode.properties.qrcode`.
 *
 * @phpstan-type PixQrCodeResultPixQrCodeQrcodeArray array{
 *     base64?: string|null
 * }
 */
final class PixQrCodeResultPixQrCodeQrcode implements ModelInterface
{
    /**
     * Imagem do QR Code em base64.
     */
    public ?string $base64 = null;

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
        $model->base64 = ModelData::string($data, 'base64');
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
            'base64' => $this->base64,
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
