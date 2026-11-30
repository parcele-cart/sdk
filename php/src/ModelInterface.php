<?php

declare(strict_types=1);

namespace ParceleCart\Sdk;

/**
 * Contrato comum dos modelos gerados a partir do openapi.json
 * (namespace `ParceleCart\Sdk\Model`).
 *
 * Todo modelo tem propriedades públicas com o mesmo nome dos campos da API,
 * `fromArray()` para montar a partir de um array e `toArray()` para voltar
 * ao formato da API (campos nulos ficam de fora).
 */
interface ModelInterface extends \JsonSerializable
{
    /**
     * Monta o modelo a partir de um array no formato da API (por exemplo, o
     * JSON já decodificado). Campos desconhecidos são ignorados.
     *
     * @param array<mixed> $data
     * @return static
     */
    public static function fromArray(array $data);

    /**
     * Converte para array no formato da API. Campos nulos ficam de fora.
     *
     * @return array<string, mixed>
     */
    public function toArray(): array;
}
