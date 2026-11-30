<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new FeeSimulationResult()` e preencha as propriedades, ou use a forma em array
 * (`FeeSimulationResultArray`). Origem: `components.schemas.FeeSimulationResult`.
 *
 * @phpstan-import-type FeeSimulationConditionArray from FeeSimulationCondition
 * @phpstan-type FeeSimulationResultArray array{
 *     CREDIT_CARD?: list<FeeSimulationCondition|FeeSimulationConditionArray>|null,
 *     DEBIT?: FeeSimulationCondition|FeeSimulationConditionArray|null,
 *     PIX?: FeeSimulationCondition|FeeSimulationConditionArray|null
 * }
 */
final class FeeSimulationResult implements ModelInterface
{
    /**
     * Condições de crédito, de 1 até o máximo de parcelas permitido.
     *
     * @var list<FeeSimulationCondition>|null
     */
    public ?array $CREDIT_CARD = null;

    public ?FeeSimulationCondition $DEBIT = null;

    public ?FeeSimulationCondition $PIX = null;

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
        $model->CREDIT_CARD = ModelData::objectList($data, 'CREDIT_CARD', FeeSimulationCondition::class);
        $model->DEBIT = ModelData::object($data, 'DEBIT', FeeSimulationCondition::class);
        $model->PIX = ModelData::object($data, 'PIX', FeeSimulationCondition::class);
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
            'CREDIT_CARD' => ModelData::listToArray($this->CREDIT_CARD),
            'DEBIT' => $this->DEBIT !== null ? $this->DEBIT->toArray() : null,
            'PIX' => $this->PIX !== null ? $this->PIX->toArray() : null,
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
