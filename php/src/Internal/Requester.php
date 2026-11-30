<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\Exception\AuthenticationException;

/**
 * Faz as chamadas autenticadas: pega o token, envia e, se a API responder
 * 401, faz login de novo e repete uma única vez. Uso interno do SDK.
 *
 * @internal
 */
final class Requester
{
    private HttpClient $http;
    private TokenManager $tokens;

    public function __construct(HttpClient $http, TokenManager $tokens)
    {
        $this->http = $http;
        $this->tokens = $tokens;
    }

    /**
     * @param 'GET'|'POST' $method
     * @param array<string, string|list<string>> $query
     * @param bool $authenticated `false` só nas rotas de autenticação, que não levam `Authorization`.
     * @return mixed O JSON da resposta decodificado.
     */
    public function request(string $method, string $path, array $query = [], ?JsonBody $body = null, bool $authenticated = true)
    {
        if (!$authenticated) {
            return $this->http->send($method, $path, $query, $body, null);
        }

        $bearer = $this->tokens->getBearer();
        try {
            return $this->http->send($method, $path, $query, $body, $bearer);
        } catch (AuthenticationException $exception) {
            $this->tokens->invalidate($bearer);
            $renewed = $this->tokens->getBearer();
            return $this->http->send($method, $path, $query, $body, $renewed);
        }
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [];
    }
}
