<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new ReceivableDaily()` e preencha as propriedades, ou use a forma em array
 * (`ReceivableDailyArray`). Origem: `components.schemas.ReceivableDaily`.
 *
 * @phpstan-import-type ReceivableDailyCardReceivableArray from ReceivableDailyCardReceivable
 * @phpstan-type ReceivableDailyArray array{
 *     cardReceivables?: list<ReceivableDailyCardReceivable|ReceivableDailyCardReceivableArray>|null,
 *     pixReceivables?: string|null
 * }
 */
final class ReceivableDaily implements ModelInterface
{
    /**
     * @var list<ReceivableDailyCardReceivable>|null
     */
    public ?array $cardReceivables = null;

    /**
     * Total de Pix a receber, formatado em reais.
     */
    public ?string $pixReceivables = null;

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
        $model->cardReceivables = ModelData::objectList($data, 'cardReceivables', ReceivableDailyCardReceivable::class);
        $model->pixReceivables = ModelData::string($data, 'pixReceivables');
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
            'cardReceivables' => ModelData::listToArray($this->cardReceivables),
            'pixReceivables' => $this->pixReceivables,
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
