<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PixQrCodeRequestPaymentLink()` e preencha as propriedades, ou use a forma em array
 * (`PixQrCodeRequestPaymentLinkArray`). Origem: `components.schemas.PixQrCodeRequest.properties.paymentLink`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type PixQrCodeRequestPaymentLinkArray array{
 *     expirationDate: string,
 *     valueLiquid: int,
 *     orders?: list<OrderInput|OrderInputArray>|null
 * }
 */
final class PixQrCodeRequestPaymentLink implements ModelInterface
{
    /**
     * Data de expiração (`AAAA-MM-DD`).
     *
     * Obrigatório.
     */
    public ?string $expirationDate = null;

    /**
     * Valor líquido da cobrança, em centavos.
     *
     * Obrigatório.
     */
    public ?int $valueLiquid = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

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
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->valueLiquid = ModelData::int($data, 'valueLiquid');
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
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
            'expirationDate' => $this->expirationDate,
            'valueLiquid' => $this->valueLiquid,
            'orders' => ModelData::listToArray($this->orders),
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
