<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new SaleListNode()` e preencha as propriedades, ou use a forma em array
 * (`SaleListNodeArray`). Origem: `components.schemas.SaleListNode`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type SaleListNodeArray array{
 *     id?: string|null,
 *     dateOfSale?: string|null,
 *     dateOfReceivables?: string|null,
 *     valueLiquid?: int|float|null,
 *     valueBrute?: int|float|null,
 *     brand?: string|null,
 *     installment?: int|null,
 *     typeOfPayment?: string|null,
 *     typeOfSale?: TypeOfSale::*|null,
 *     cardNumber?: string|null,
 *     cardHolder?: string|null,
 *     status?: SaleStatus::*|null,
 *     orders?: list<OrderInput|OrderInputArray>|null,
 *     createdAt?: string|null
 * }
 */
final class SaleListNode implements ModelInterface
{
    public ?string $id = null;

    /**
     * Data da venda. Pode vir `null` em vendas antigas sem data registrada.
     *
     * Pode vir `null`.
     */
    public ?string $dateOfSale = null;

    /**
     * Pode vir `null`.
     */
    public ?string $dateOfReceivables = null;

    /**
     * Valor líquido, em reais.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    /**
     * Valor bruto, em reais.
     *
     * @var int|float|null
     */
    public $valueBrute;

    public ?string $brand = null;

    public ?int $installment = null;

    public ?string $typeOfPayment = null;

    /**
     * Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento).
     *
     * Valores em {@see TypeOfSale}.
     *
     * @var TypeOfSale::*|null
     */
    public ?string $typeOfSale = null;

    /**
     * Número do cartão mascarado.
     */
    public ?string $cardNumber = null;

    public ?string $cardHolder = null;

    /**
     * Status da venda.
     *
     * Valores em {@see SaleStatus}.
     *
     * @var SaleStatus::*|null
     */
    public ?string $status = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    public ?string $createdAt = null;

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
        $model->id = ModelData::string($data, 'id');
        $model->dateOfSale = ModelData::string($data, 'dateOfSale');
        $model->dateOfReceivables = ModelData::string($data, 'dateOfReceivables');
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->valueBrute = ModelData::number($data, 'valueBrute');
        $model->brand = ModelData::string($data, 'brand');
        $model->installment = ModelData::int($data, 'installment');
        $model->typeOfPayment = ModelData::string($data, 'typeOfPayment');
        /** @var TypeOfSale::*|null $value */
        $value = ModelData::string($data, 'typeOfSale');
        $model->typeOfSale = $value;
        $model->cardNumber = ModelData::string($data, 'cardNumber');
        $model->cardHolder = ModelData::string($data, 'cardHolder');
        /** @var SaleStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        $model->createdAt = ModelData::string($data, 'createdAt');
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
            'id' => $this->id,
            'dateOfSale' => $this->dateOfSale,
            'dateOfReceivables' => $this->dateOfReceivables,
            'valueLiquid' => $this->valueLiquid,
            'valueBrute' => $this->valueBrute,
            'brand' => $this->brand,
            'installment' => $this->installment,
            'typeOfPayment' => $this->typeOfPayment,
            'typeOfSale' => $this->typeOfSale,
            'cardNumber' => $this->cardNumber,
            'cardHolder' => $this->cardHolder,
            'status' => $this->status,
            'orders' => ModelData::listToArray($this->orders),
            'createdAt' => $this->createdAt,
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
