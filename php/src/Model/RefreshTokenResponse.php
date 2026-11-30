<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new RefreshTokenResponse()` e preencha as propriedades, ou use a forma em array
 * (`RefreshTokenResponseArray`). Origem: `components.schemas.RefreshTokenResponse`.
 *
 * @phpstan-type RefreshTokenResponseArray array{
 *     newToken?: string|null,
 *     message?: string|null,
 *     isValidRequest?: bool|null
 * }
 */
final class RefreshTokenResponse implements ModelInterface
{
    /**
     * Token de acesso (novo, ou o mesmo se ainda estiver válido).
     */
    public ?string $newToken = null;

    /**
     * Mensagem amigável de retorno.
     */
    public ?string $message = null;

    /**
     * Indica se a requisição foi válida.
     */
    public ?bool $isValidRequest = null;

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
        $model->newToken = ModelData::string($data, 'newToken');
        $model->message = ModelData::string($data, 'message');
        $model->isValidRequest = ModelData::bool($data, 'isValidRequest');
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
            'newToken' => $this->newToken,
            'message' => $this->message,
            'isValidRequest' => $this->isValidRequest,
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
     * Esconde `newToken` em var_dump() e print_r().
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'newToken' => $this->newToken === null ? null : '***',
            'message' => $this->message,
            'isValidRequest' => $this->isValidRequest,
        ];
    }
}
