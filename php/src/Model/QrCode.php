<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new QrCode()` e preencha as propriedades, ou use a forma em array
 * (`QrCodeArray`). Origem: `components.schemas.QrCode`.
 *
 * @phpstan-type QrCodeArray array{
 *     paymentUrl?: string|null
 * }
 */
final class QrCode implements ModelInterface
{
    /**
     * Imagem do QR Code em base64 apontando para a URL do checkout.
     */
    public ?string $paymentUrl = null;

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
        $model->paymentUrl = ModelData::string($data, 'paymentUrl');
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
            'paymentUrl' => $this->paymentUrl,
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
