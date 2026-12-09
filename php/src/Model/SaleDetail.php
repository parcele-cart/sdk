<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new SaleDetail()` e preencha as propriedades, ou use a forma em array
 * (`SaleDetailArray`). Origem: `components.schemas.SaleDetail`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type SaleDetailArray array{
 *     id?: string|null,
 *     dateOfSale?: string|null,
 *     valueLiquid?: int|float|null,
 *     valueBrute?: int|float|null,
 *     status?: SaleStatus::*|null,
 *     typeOfPayment?: string|null,
 *     installment?: int|null,
 *     typeOfSale?: TypeOfSale::*|null,
 *     fee_tr?: string|null,
 *     cardNumber?: string|null,
 *     cardHolder?: string|null,
 *     brand?: string|null,
 *     establishmentName?: string|null,
 *     clientReceipt?: string|null,
 *     merchantReceipt?: string|null,
 *     debtorName?: string|null,
 *     debtorTaxId?: string|null,
 *     debtorBankName?: string|null,
 *     endToEnd?: string|null,
 *     orders?: list<OrderInput|OrderInputArray>|null
 * }
 */
final class SaleDetail implements ModelInterface
{
    public ?string $id = null;

    /**
     * Data da venda. Pode vir `null` em vendas antigas sem data registrada.
     *
     * Pode vir `null`.
     */
    public ?string $dateOfSale = null;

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

    /**
     * Status da venda.
     *
     * Valores em {@see SaleStatus}.
     *
     * @var SaleStatus::*|null
     */
    public ?string $status = null;

    public ?string $typeOfPayment = null;

    public ?int $installment = null;

    /**
     * Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento).
     *
     * Valores em {@see TypeOfSale}.
     *
     * @var TypeOfSale::*|null
     */
    public ?string $typeOfSale = null;

    /**
     * Taxa da transação.
     */
    public ?string $fee_tr = null;

    /**
     * Número do cartão mascarado.
     */
    public ?string $cardNumber = null;

    public ?string $cardHolder = null;

    public ?string $brand = null;

    public ?string $establishmentName = null;

    /**
     * Comprovante da via do cliente.
     */
    public ?string $clientReceipt = null;

    /**
     * Comprovante da via do estabelecimento.
     */
    public ?string $merchantReceipt = null;

    public ?string $debtorName = null;

    public ?string $debtorTaxId = null;

    public ?string $debtorBankName = null;

    /**
     * Identificador end-to-end da transação Pix.
     *
     * Pode vir `null`.
     */
    public ?string $endToEnd = null;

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
        $model->id = ModelData::string($data, 'id');
        $model->dateOfSale = ModelData::string($data, 'dateOfSale');
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->valueBrute = ModelData::number($data, 'valueBrute');
        /** @var SaleStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->typeOfPayment = ModelData::string($data, 'typeOfPayment');
        $model->installment = ModelData::int($data, 'installment');
        /** @var TypeOfSale::*|null $value */
        $value = ModelData::string($data, 'typeOfSale');
        $model->typeOfSale = $value;
        $model->fee_tr = ModelData::string($data, 'fee_tr');
        $model->cardNumber = ModelData::string($data, 'cardNumber');
        $model->cardHolder = ModelData::string($data, 'cardHolder');
        $model->brand = ModelData::string($data, 'brand');
        $model->establishmentName = ModelData::string($data, 'establishmentName');
        $model->clientReceipt = ModelData::string($data, 'clientReceipt');
        $model->merchantReceipt = ModelData::string($data, 'merchantReceipt');
        $model->debtorName = ModelData::string($data, 'debtorName');
        $model->debtorTaxId = ModelData::string($data, 'debtorTaxId');
        $model->debtorBankName = ModelData::string($data, 'debtorBankName');
        $model->endToEnd = ModelData::string($data, 'endToEnd');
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
            'id' => $this->id,
            'dateOfSale' => $this->dateOfSale,
            'valueLiquid' => $this->valueLiquid,
            'valueBrute' => $this->valueBrute,
            'status' => $this->status,
            'typeOfPayment' => $this->typeOfPayment,
            'installment' => $this->installment,
            'typeOfSale' => $this->typeOfSale,
            'fee_tr' => $this->fee_tr,
            'cardNumber' => $this->cardNumber,
            'cardHolder' => $this->cardHolder,
            'brand' => $this->brand,
            'establishmentName' => $this->establishmentName,
            'clientReceipt' => $this->clientReceipt,
            'merchantReceipt' => $this->merchantReceipt,
            'debtorName' => $this->debtorName,
            'debtorTaxId' => $this->debtorTaxId,
            'debtorBankName' => $this->debtorBankName,
            'endToEnd' => $this->endToEnd,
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
