<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new CreditCardChargeRequestPaymentLink()` e preencha as propriedades, ou use a forma em array
 * (`CreditCardChargeRequestPaymentLinkArray`). Origem: `components.schemas.CreditCardChargeRequest.properties.paymentLink`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type CreditCardChargeRequestPaymentLinkArray array{
 *     valueBrute: int,
 *     orders: list<OrderInput|OrderInputArray>,
 *     expirationDate: string
 * }
 */
final class CreditCardChargeRequestPaymentLink implements ModelInterface
{
    /**
     * Valor bruto da cobrança, em centavos.
     *
     * Obrigatório.
     */
    public ?int $valueBrute = null;

    /**
     * Obrigatório.
     *
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    /**
     * Data de expiração (`AAAA-MM-DD`).
     *
     * Obrigatório.
     */
    public ?string $expirationDate = null;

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
        $model->valueBrute = ModelData::int($data, 'valueBrute');
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        $model->expirationDate = ModelData::string($data, 'expirationDate');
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
            'valueBrute' => $this->valueBrute,
            'orders' => ModelData::listToArray($this->orders),
            'expirationDate' => $this->expirationDate,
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
