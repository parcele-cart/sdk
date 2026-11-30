<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;

/**
 * Um item por dia do mês.
 *
 * Lista no topo do contrato: não vira objeto. A consulta devolve
 * `list<ReceivableMonthlyItem>`; esta classe só converte a lista. Origem:
 * `components.schemas.ReceivableMonthly`.
 *
 * @phpstan-import-type ReceivableMonthlyItemArray from ReceivableMonthlyItem
 * @phpstan-type ReceivableMonthlyArray list<ReceivableMonthlyItem|ReceivableMonthlyItemArray>
 */
final class ReceivableMonthly
{
    private function __construct()
    {
    }

    /**
     * Converte a lista da API (JSON decodificado) em objetos.
     *
     * @param array<mixed> $data
     * @return list<ReceivableMonthlyItem>
     */
    public static function fromArray(array $data): array
    {
        return ModelData::mapList($data, ReceivableMonthlyItem::class);
    }

    /**
     * Converte a lista de objetos de volta para o formato da API.
     *
     * @param list<ReceivableMonthlyItem> $items
     * @return list<array<string, mixed>>
     */
    public static function toArray(array $items): array
    {
        return ModelData::listToArray($items) ?? [];
    }
}
