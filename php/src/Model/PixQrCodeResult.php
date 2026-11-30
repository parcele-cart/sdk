<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PixQrCodeResult()` e preencha as propriedades, ou use a forma em array
 * (`PixQrCodeResultArray`). Origem: `components.schemas.PixQrCodeResult`.
 *
 * @phpstan-import-type PixQrCodeResultPixQrCodeArray from PixQrCodeResultPixQrCode
 * @phpstan-type PixQrCodeResultArray array{
 *     status?: string|null,
 *     message?: string|null,
 *     errors?: list<string>|null,
 *     idPaymentLink?: string|null,
 *     pixQrCode?: PixQrCodeResultPixQrCode|PixQrCodeResultPixQrCodeArray|null
 * }
 */
final class PixQrCodeResult implements ModelInterface
{
    public ?string $status = null;

    public ?string $message = null;

    /**
     * @var list<string>|null
     */
    public ?array $errors = null;

    public ?string $idPaymentLink = null;

    public ?PixQrCodeResultPixQrCode $pixQrCode = null;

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
        $model->status = ModelData::string($data, 'status');
        $model->message = ModelData::string($data, 'message');
        $model->errors = ModelData::stringList($data, 'errors');
        $model->idPaymentLink = ModelData::string($data, 'idPaymentLink');
        $model->pixQrCode = ModelData::object($data, 'pixQrCode', PixQrCodeResultPixQrCode::class);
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
            'status' => $this->status,
            'message' => $this->message,
            'errors' => $this->errors,
            'idPaymentLink' => $this->idPaymentLink,
            'pixQrCode' => $this->pixQrCode !== null ? $this->pixQrCode->toArray() : null,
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
