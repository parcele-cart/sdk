<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceivableMonthlyItem()` e preencha as propriedades, ou use a forma em array
 * (`ReceivableMonthlyItemArray`). Origem: `components.schemas.ReceivableMonthly.items`.
 *
 * @phpstan-type ReceivableMonthlyItemArray array{
 *     day?: string|null,
 *     value?: string|null
 * }
 */
final class ReceivableMonthlyItem implements ModelInterface
{
    /**
     * Data do dia.
     */
    public ?string $day = null;

    /**
     * Valor a receber no dia, formatado em reais.
     */
    public ?string $value = null;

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
        $model->day = ModelData::string($data, 'day');
        $model->value = ModelData::string($data, 'value');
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
            'day' => $this->day,
            'value' => $this->value,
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
