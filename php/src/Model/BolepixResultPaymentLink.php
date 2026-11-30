<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentLink()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentLinkArray`). Origem: `components.schemas.BolepixResult.properties.paymentLink`.
 *
 * @phpstan-import-type BolepixResultPaymentLinkChargeDocumentArray from BolepixResultPaymentLinkChargeDocument
 * @phpstan-import-type BolepixResultPaymentLinkImageBase64Array from BolepixResultPaymentLinkImageBase64
 * @phpstan-import-type OrderArray from Order
 * @phpstan-type BolepixResultPaymentLinkArray array{
 *     idPayment?: string|null,
 *     paymentLinkId?: string|null,
 *     valueLiquid?: int|float|null,
 *     expirationDate?: string|null,
 *     paymentDate?: string|null,
 *     paymentUrl?: string|null,
 *     chargeDocument?: BolepixResultPaymentLinkChargeDocument|BolepixResultPaymentLinkChargeDocumentArray|null,
 *     imageBase64?: BolepixResultPaymentLinkImageBase64|BolepixResultPaymentLinkImageBase64Array|null,
 *     orders?: list<Order|OrderArray>|null,
 *     dateTimePtBr?: string|null,
 *     status?: string|null
 * }
 */
final class BolepixResultPaymentLink implements ModelInterface
{
    public ?string $idPayment = null;

    public ?string $paymentLinkId = null;

    /**
     * Valor líquido, em reais.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    public ?string $expirationDate = null;

    /**
     * Pode vir `null`.
     */
    public ?string $paymentDate = null;

    public ?string $paymentUrl = null;

    public ?BolepixResultPaymentLinkChargeDocument $chargeDocument = null;

    public ?BolepixResultPaymentLinkImageBase64 $imageBase64 = null;

    /**
     * @var list<Order>|null
     */
    public ?array $orders = null;

    public ?string $dateTimePtBr = null;

    public ?string $status = null;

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
        $model->idPayment = ModelData::string($data, 'idPayment');
        $model->paymentLinkId = ModelData::string($data, 'paymentLinkId');
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->paymentDate = ModelData::string($data, 'paymentDate');
        $model->paymentUrl = ModelData::string($data, 'paymentUrl');
        $model->chargeDocument = ModelData::object($data, 'chargeDocument', BolepixResultPaymentLinkChargeDocument::class);
        $model->imageBase64 = ModelData::object($data, 'imageBase64', BolepixResultPaymentLinkImageBase64::class);
        $model->orders = ModelData::objectList($data, 'orders', Order::class);
        $model->dateTimePtBr = ModelData::string($data, 'dateTimePtBr');
        $model->status = ModelData::string($data, 'status');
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
            'idPayment' => $this->idPayment,
            'paymentLinkId' => $this->paymentLinkId,
            'valueLiquid' => $this->valueLiquid,
            'expirationDate' => $this->expirationDate,
            'paymentDate' => $this->paymentDate,
            'paymentUrl' => $this->paymentUrl,
            'chargeDocument' => $this->chargeDocument !== null ? $this->chargeDocument->toArray() : null,
            'imageBase64' => $this->imageBase64 !== null ? $this->imageBase64->toArray() : null,
            'orders' => ModelData::listToArray($this->orders),
            'dateTimePtBr' => $this->dateTimePtBr,
            'status' => $this->status,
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
