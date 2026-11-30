<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentLinkImageBase64()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentLinkImageBase64Array`). Origem: `components.schemas.BolepixResult.properties.paymentLink.properties.imageBase64`.
 *
 * @phpstan-import-type BolepixResultPaymentLinkImageBase64QrCodeArray from BolepixResultPaymentLinkImageBase64QrCode
 * @phpstan-type BolepixResultPaymentLinkImageBase64Array array{
 *     boleto?: string|null,
 *     qrCode?: BolepixResultPaymentLinkImageBase64QrCode|BolepixResultPaymentLinkImageBase64QrCodeArray|null
 * }
 */
final class BolepixResultPaymentLinkImageBase64 implements ModelInterface
{
    /**
     * Imagem do boleto em base64.
     */
    public ?string $boleto = null;

    public ?BolepixResultPaymentLinkImageBase64QrCode $qrCode = null;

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
        $model->boleto = ModelData::string($data, 'boleto');
        $model->qrCode = ModelData::object($data, 'qrCode', BolepixResultPaymentLinkImageBase64QrCode::class);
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
            'boleto' => $this->boleto,
            'qrCode' => $this->qrCode !== null ? $this->qrCode->toArray() : null,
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
