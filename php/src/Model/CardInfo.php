<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Dados do cartão de crédito.
 *
 * Monte com `new CardInfo()` e preencha as propriedades, ou use a forma em array
 * (`CardInfoArray`). Origem: `components.schemas.CardInfo`.
 *
 * @phpstan-type CardInfoArray array{
 *     number: string,
 *     holderName: string,
 *     month: int,
 *     year: int,
 *     cvv: string
 * }
 */
final class CardInfo implements ModelInterface
{
    /**
     * Número do cartão (apenas números).
     *
     * Obrigatório.
     */
    public ?string $number = null;

    /**
     * Nome impresso no cartão.
     *
     * Obrigatório.
     */
    public ?string $holderName = null;

    /**
     * Mês de validade (MM).
     *
     * Obrigatório.
     */
    public ?int $month = null;

    /**
     * Ano de validade (AAAA).
     *
     * Obrigatório.
     */
    public ?int $year = null;

    /**
     * Código de segurança.
     *
     * Obrigatório.
     */
    public ?string $cvv = null;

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
        $model->number = ModelData::string($data, 'number');
        $model->holderName = ModelData::string($data, 'holderName');
        $model->month = ModelData::int($data, 'month');
        $model->year = ModelData::int($data, 'year');
        $model->cvv = ModelData::string($data, 'cvv');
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
            'number' => $this->number,
            'holderName' => $this->holderName,
            'month' => $this->month,
            'year' => $this->year,
            'cvv' => $this->cvv,
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    public function jsonSerialize(): array
    {
        return $this->toArray();
    }

    /**
     * Esconde `number`, `holderName`, `month`, `year`, `cvv` em var_dump() e print_r().
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'number' => $this->number === null ? null : '***',
            'holderName' => $this->holderName === null ? null : '***',
            'month' => $this->month === null ? null : '***',
            'year' => $this->year === null ? null : '***',
            'cvv' => $this->cvv === null ? null : '***',
        ];
    }
}
