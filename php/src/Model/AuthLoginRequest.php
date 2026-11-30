<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new AuthLoginRequest()` e preencha as propriedades, ou use a forma em array
 * (`AuthLoginRequestArray`). Origem: `components.schemas.AuthLoginRequest`.
 *
 * @phpstan-type AuthLoginRequestArray array{
 *     clientId: string,
 *     clientSecret: string
 * }
 */
final class AuthLoginRequest implements ModelInterface
{
    /**
     * ID de identificação do estabelecimento, gerado no Portal de Vendas.
     *
     * Obrigatório.
     */
    public ?string $clientId = null;

    /**
     * Chave secreta de identificação do estabelecimento, gerada no Portal de Vendas.
     *
     * Obrigatório.
     */
    public ?string $clientSecret = null;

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
        $model->clientId = ModelData::string($data, 'clientId');
        $model->clientSecret = ModelData::string($data, 'clientSecret');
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
            'clientId' => $this->clientId,
            'clientSecret' => $this->clientSecret,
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
     * Esconde `clientSecret` em var_dump() e print_r().
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'clientId' => $this->clientId,
            'clientSecret' => $this->clientSecret === null ? null : '***',
        ];
    }
}
