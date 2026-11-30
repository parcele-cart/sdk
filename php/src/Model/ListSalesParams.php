<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Parâmetros de consulta de `GET /v1/sale/list`.
 *
 * Monte com `new ListSalesParams()` e preencha as propriedades, ou use a forma em array
 * (`ListSalesParamsArray`). Origem: `paths./v1/sale/list.get.parameters`.
 *
 * @phpstan-type ListSalesParamsArray array{
 *     orderOrientation?: OrderOrientation::*|null,
 *     orderField?: ListSalesParamsOrderField::*|null,
 *     page?: int|null,
 *     limit?: int|null,
 *     startDate: string,
 *     endDate: string,
 *     startTime: string,
 *     endTime: string,
 *     status?: SaleStatus::*|null,
 *     order?: string|null,
 *     typeOfPayment?: ListSalesParamsTypeOfPayment::*|null,
 *     typeOfSale?: TypeOfSale::*|null,
 *     installment?: int|null,
 *     minValueLiquid?: string|null,
 *     maxValueLiquid?: string|null,
 *     minValueBrute?: string|null,
 *     maxValueBrute?: string|null,
 *     brand?: Brand::*|null
 * }
 */
final class ListSalesParams implements ModelInterface
{
    /**
     * Orientação da ordenação.
     *
     * Valores em {@see OrderOrientation}.
     *
     * @var OrderOrientation::*|null
     */
    public ?string $orderOrientation = null;

    /**
     * Campo de ordenação.
     *
     * Valores em {@see ListSalesParamsOrderField}.
     *
     * @var ListSalesParamsOrderField::*|null
     */
    public ?string $orderField = null;

    /**
     * Número da página.
     *
     * Padrão na API: `1`.
     */
    public ?int $page = null;

    /**
     * Registros por página.
     *
     * Padrão na API: `20`.
     */
    public ?int $limit = null;

    /**
     * Data inicial do período, no formato `AAAA-MM-DD`.
     *
     * Obrigatório.
     */
    public ?string $startDate = null;

    /**
     * Data final do período, no formato `AAAA-MM-DD`.
     *
     * Obrigatório.
     */
    public ?string $endDate = null;

    /**
     * Hora inicial do período, no formato `HH:mm:ss`.
     *
     * Obrigatório.
     */
    public ?string $startTime = null;

    /**
     * Hora final do período, no formato `HH:mm:ss`.
     *
     * Obrigatório.
     */
    public ?string $endTime = null;

    /**
     * Filtra por status da venda.
     *
     * Valores em {@see SaleStatus}.
     *
     * @var SaleStatus::*|null
     */
    public ?string $status = null;

    /**
     * Filtra por número de pedido.
     */
    public ?string $order = null;

    /**
     * Tipo de pagamento.
     *
     * Valores em {@see ListSalesParamsTypeOfPayment}.
     *
     * @var ListSalesParamsTypeOfPayment::*|null
     */
    public ?string $typeOfPayment = null;

    /**
     * Canal da venda.
     *
     * Valores em {@see TypeOfSale}.
     *
     * @var TypeOfSale::*|null
     */
    public ?string $typeOfSale = null;

    /**
     * Número de parcelas.
     */
    public ?int $installment = null;

    /**
     * Valor líquido mínimo, em centavos.
     */
    public ?string $minValueLiquid = null;

    /**
     * Valor líquido máximo, em centavos.
     */
    public ?string $maxValueLiquid = null;

    /**
     * Valor bruto mínimo, em centavos.
     */
    public ?string $minValueBrute = null;

    /**
     * Valor bruto máximo, em centavos.
     */
    public ?string $maxValueBrute = null;

    /**
     * Bandeira do cartão.
     *
     * Valores em {@see Brand}.
     *
     * @var Brand::*|null
     */
    public ?string $brand = null;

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
        /** @var OrderOrientation::*|null $value */
        $value = ModelData::string($data, 'orderOrientation');
        $model->orderOrientation = $value;
        /** @var ListSalesParamsOrderField::*|null $value */
        $value = ModelData::string($data, 'orderField');
        $model->orderField = $value;
        $model->page = ModelData::int($data, 'page');
        $model->limit = ModelData::int($data, 'limit');
        $model->startDate = ModelData::string($data, 'startDate');
        $model->endDate = ModelData::string($data, 'endDate');
        $model->startTime = ModelData::string($data, 'startTime');
        $model->endTime = ModelData::string($data, 'endTime');
        /** @var SaleStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->order = ModelData::string($data, 'order');
        /** @var ListSalesParamsTypeOfPayment::*|null $value */
        $value = ModelData::string($data, 'typeOfPayment');
        $model->typeOfPayment = $value;
        /** @var TypeOfSale::*|null $value */
        $value = ModelData::string($data, 'typeOfSale');
        $model->typeOfSale = $value;
        $model->installment = ModelData::int($data, 'installment');
        $model->minValueLiquid = ModelData::string($data, 'minValueLiquid');
        $model->maxValueLiquid = ModelData::string($data, 'maxValueLiquid');
        $model->minValueBrute = ModelData::string($data, 'minValueBrute');
        $model->maxValueBrute = ModelData::string($data, 'maxValueBrute');
        /** @var Brand::*|null $value */
        $value = ModelData::string($data, 'brand');
        $model->brand = $value;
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
            'orderOrientation' => $this->orderOrientation,
            'orderField' => $this->orderField,
            'page' => $this->page,
            'limit' => $this->limit,
            'startDate' => $this->startDate,
            'endDate' => $this->endDate,
            'startTime' => $this->startTime,
            'endTime' => $this->endTime,
            'status' => $this->status,
            'order' => $this->order,
            'typeOfPayment' => $this->typeOfPayment,
            'typeOfSale' => $this->typeOfSale,
            'installment' => $this->installment,
            'minValueLiquid' => $this->minValueLiquid,
            'maxValueLiquid' => $this->maxValueLiquid,
            'minValueBrute' => $this->minValueBrute,
            'maxValueBrute' => $this->maxValueBrute,
            'brand' => $this->brand,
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
