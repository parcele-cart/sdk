<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new FeeSimulationRequest()` e preencha as propriedades, ou use a forma em array
 * (`FeeSimulationRequestArray`). Origem: `components.schemas.FeeSimulationRequest`.
 *
 * @phpstan-type FeeSimulationRequestArray array{
 *     value?: int|null,
 *     typeOut: TypeOut::*,
 *     feePayer?: FeeSimulationRequestFeePayer::*|null
 * }
 */
final class FeeSimulationRequest implements ModelInterface
{
    /**
     * Valor a simular, em centavos.
     */
    public ?int $value = null;

    /**
     * Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos).
     *
     * Obrigatório. Valores em {@see TypeOut}.
     *
     * @var TypeOut::*|null
     */
    public ?string $typeOut = null;

    /**
     * Opcional. Quem paga a taxa do cartão de crédito na simulação: `CUSTOMER` (repassa:
     * `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount`
     * igual ao valor). **Sem o campo**, a simulação repassa, como sempre (o mesmo que
     * `CUSTOMER`).
     *
     * Valores em {@see FeeSimulationRequestFeePayer}.
     *
     * @var FeeSimulationRequestFeePayer::*|null
     */
    public ?string $feePayer = null;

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
        $model->value = ModelData::int($data, 'value');
        /** @var TypeOut::*|null $value */
        $value = ModelData::string($data, 'typeOut');
        $model->typeOut = $value;
        /** @var FeeSimulationRequestFeePayer::*|null $value */
        $value = ModelData::string($data, 'feePayer');
        $model->feePayer = $value;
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
            'value' => $this->value,
            'typeOut' => $this->typeOut,
            'feePayer' => $this->feePayer,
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
