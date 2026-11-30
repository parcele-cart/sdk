<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new FeeSimulationCondition()` e preencha as propriedades, ou use a forma em array
 * (`FeeSimulationConditionArray`). Origem: `components.schemas.FeeSimulationCondition`.
 *
 * @phpstan-type FeeSimulationConditionArray array{
 *     installment_amount?: int|float|null,
 *     original_amount?: int|float|null,
 *     installment?: int|null,
 *     total_amount?: int|float|null,
 *     total_effective_cost?: int|float|null
 * }
 */
final class FeeSimulationCondition implements ModelInterface
{
    /**
     * Valor de cada parcela.
     *
     * @var int|float|null
     */
    public $installment_amount;

    /**
     * Valor original informado.
     *
     * @var int|float|null
     */
    public $original_amount;

    /**
     * Número de parcelas da condição.
     */
    public ?int $installment = null;

    /**
     * Valor total da transação com taxas.
     *
     * @var int|float|null
     */
    public $total_amount;

    /**
     * Custo Efetivo Total (CET) da condição.
     *
     * @var int|float|null
     */
    public $total_effective_cost;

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
        $model->installment_amount = ModelData::number($data, 'installment_amount');
        $model->original_amount = ModelData::number($data, 'original_amount');
        $model->installment = ModelData::int($data, 'installment');
        $model->total_amount = ModelData::number($data, 'total_amount');
        $model->total_effective_cost = ModelData::number($data, 'total_effective_cost');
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
            'installment_amount' => $this->installment_amount,
            'original_amount' => $this->original_amount,
            'installment' => $this->installment,
            'total_amount' => $this->total_amount,
            'total_effective_cost' => $this->total_effective_cost,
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
