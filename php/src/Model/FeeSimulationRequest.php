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
 *     typeOut: TypeOut::*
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
