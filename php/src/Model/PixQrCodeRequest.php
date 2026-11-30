<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PixQrCodeRequest()` e preencha as propriedades, ou use a forma em array
 * (`PixQrCodeRequestArray`). Origem: `components.schemas.PixQrCodeRequest`.
 *
 * @phpstan-import-type PixQrCodeRequestPaymentLinkArray from PixQrCodeRequestPaymentLink
 * @phpstan-type PixQrCodeRequestArray array{
 *     paymentLink: PixQrCodeRequestPaymentLink|PixQrCodeRequestPaymentLinkArray
 * }
 */
final class PixQrCodeRequest implements ModelInterface
{
    /**
     * Obrigatório.
     */
    public ?PixQrCodeRequestPaymentLink $paymentLink = null;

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
        $model->paymentLink = ModelData::object($data, 'paymentLink', PixQrCodeRequestPaymentLink::class);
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
            'paymentLink' => $this->paymentLink !== null ? $this->paymentLink->toArray() : null,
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
