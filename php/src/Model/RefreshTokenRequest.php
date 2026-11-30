<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new RefreshTokenRequest()` e preencha as propriedades, ou use a forma em array
 * (`RefreshTokenRequestArray`). Origem: `components.schemas.RefreshTokenRequest`.
 *
 * @phpstan-type RefreshTokenRequestArray array{
 *     token: string
 * }
 */
final class RefreshTokenRequest implements ModelInterface
{
    /**
     * Token de acesso atual.
     *
     * Obrigatório.
     */
    public ?string $token = null;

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
        $model->token = ModelData::string($data, 'token');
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
            'token' => $this->token,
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
     * Esconde `token` em var_dump() e print_r().
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'token' => $this->token === null ? null : '***',
        ];
    }
}
