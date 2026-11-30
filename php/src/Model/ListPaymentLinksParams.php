<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Parâmetros de consulta de `GET /v1/payment-link/list`.
 *
 * Monte com `new ListPaymentLinksParams()` e preencha as propriedades, ou use a forma em array
 * (`ListPaymentLinksParamsArray`). Origem: `paths./v1/payment-link/list.get.parameters`.
 *
 * @phpstan-type ListPaymentLinksParamsArray array{
 *     orderOrientation?: OrderOrientation::*|null,
 *     orderField?: ListPaymentLinksParamsOrderField::*|null,
 *     page?: int|null,
 *     limit?: int|null,
 *     dateType: DateType::*,
 *     startDate: string,
 *     endDate: string,
 *     startTime: string,
 *     endTime: string,
 *     order?: string|null,
 *     status?: PaymentLinkStatus::*|null
 * }
 */
final class ListPaymentLinksParams implements ModelInterface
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
     * Padrão na API: `createdAt`. Valores em {@see ListPaymentLinksParamsOrderField}.
     *
     * @var ListPaymentLinksParamsOrderField::*|null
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
     * Padrão na API: `10`.
     */
    public ?int $limit = null;

    /**
     * Qual data usar no filtro do período: vencimento, criação, última atualização ou
     * pagamento.
     *
     * Obrigatório. Valores em {@see DateType}.
     *
     * @var DateType::*|null
     */
    public ?string $dateType = null;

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
     * Filtra por número de pedido (`orderIds`).
     */
    public ?string $order = null;

    /**
     * Filtra por status do link.
     *
     * Valores em {@see PaymentLinkStatus}.
     *
     * @var PaymentLinkStatus::*|null
     */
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
        /** @var OrderOrientation::*|null $value */
        $value = ModelData::string($data, 'orderOrientation');
        $model->orderOrientation = $value;
        /** @var ListPaymentLinksParamsOrderField::*|null $value */
        $value = ModelData::string($data, 'orderField');
        $model->orderField = $value;
        $model->page = ModelData::int($data, 'page');
        $model->limit = ModelData::int($data, 'limit');
        /** @var DateType::*|null $value */
        $value = ModelData::string($data, 'dateType');
        $model->dateType = $value;
        $model->startDate = ModelData::string($data, 'startDate');
        $model->endDate = ModelData::string($data, 'endDate');
        $model->startTime = ModelData::string($data, 'startTime');
        $model->endTime = ModelData::string($data, 'endTime');
        $model->order = ModelData::string($data, 'order');
        /** @var PaymentLinkStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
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
            'dateType' => $this->dateType,
            'startDate' => $this->startDate,
            'endDate' => $this->endDate,
            'startTime' => $this->startTime,
            'endTime' => $this->endTime,
            'order' => $this->order,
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
