<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceivableDailyCardReceivable()` e preencha as propriedades, ou use a forma em array
 * (`ReceivableDailyCardReceivableArray`). Origem: `components.schemas.ReceivableDaily.properties.cardReceivables.items`.
 *
 * @phpstan-type ReceivableDailyCardReceivableArray array{
 *     creditValue?: string|null,
 *     debitValue?: string|null,
 *     brand?: string|null
 * }
 */
final class ReceivableDailyCardReceivable implements ModelInterface
{
    /**
     * Valor de crédito a receber, formatado em reais.
     */
    public ?string $creditValue = null;

    /**
     * Valor de débito a receber, formatado em reais.
     */
    public ?string $debitValue = null;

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
        $model->creditValue = ModelData::string($data, 'creditValue');
        $model->debitValue = ModelData::string($data, 'debitValue');
        $model->brand = ModelData::string($data, 'brand');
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
            'creditValue' => $this->creditValue,
            'debitValue' => $this->debitValue,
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
