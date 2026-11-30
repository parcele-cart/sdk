<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Envelope de erro padrão da API ParceleCart.
 *
 * Monte com `new ApiError()` e preencha as propriedades, ou use a forma em array
 * (`ApiErrorArray`). Origem: `components.schemas.ApiError`.
 *
 * @phpstan-type ApiErrorArray array{
 *     message?: list<string>|null,
 *     statusCode?: int|null,
 *     path?: string|null
 * }
 */
final class ApiError implements ModelInterface
{
    /**
     * Lista de mensagens que descrevem o erro.
     *
     * @var list<string>|null
     */
    public ?array $message = null;

    /**
     * Código HTTP do erro.
     */
    public ?int $statusCode = null;

    /**
     * Rota interna que gerou o erro.
     */
    public ?string $path = null;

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
        $model->message = ModelData::stringList($data, 'message');
        $model->statusCode = ModelData::int($data, 'statusCode');
        $model->path = ModelData::string($data, 'path');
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
            'message' => $this->message,
            'statusCode' => $this->statusCode,
            'path' => $this->path,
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
