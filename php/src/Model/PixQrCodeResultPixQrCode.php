<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PixQrCodeResultPixQrCode()` e preencha as propriedades, ou use a forma em array
 * (`PixQrCodeResultPixQrCodeArray`). Origem: `components.schemas.PixQrCodeResult.properties.pixQrCode`.
 *
 * @phpstan-import-type PixQrCodeResultPixQrCodeQrcodeArray from PixQrCodeResultPixQrCodeQrcode
 * @phpstan-type PixQrCodeResultPixQrCodeArray array{
 *     emv?: string|null,
 *     qrcode?: PixQrCodeResultPixQrCodeQrcode|PixQrCodeResultPixQrCodeQrcodeArray|null
 * }
 */
final class PixQrCodeResultPixQrCode implements ModelInterface
{
    /**
     * Código Pix copia e cola.
     */
    public ?string $emv = null;

    public ?PixQrCodeResultPixQrCodeQrcode $qrcode = null;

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
        $model->emv = ModelData::string($data, 'emv');
        $model->qrcode = ModelData::object($data, 'qrcode', PixQrCodeResultPixQrCodeQrcode::class);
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
            'emv' => $this->emv,
            'qrcode' => $this->qrcode !== null ? $this->qrcode->toArray() : null,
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
