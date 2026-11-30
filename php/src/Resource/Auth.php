<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\AuthLoginRequest;
use ParceleCart\Sdk\Model\AuthLoginResponse;
use ParceleCart\Sdk\Model\RefreshTokenRequest;
use ParceleCart\Sdk\Model\RefreshTokenResponse;

/**
 * Rotas de autenticação.
 *
 * O cliente já faz o login e a renovação sozinho; use estes métodos só se
 * quiser controlar o token por conta própria.
 *
 * @phpstan-import-type AuthLoginRequestArray from AuthLoginRequest
 * @phpstan-import-type RefreshTokenRequestArray from RefreshTokenRequest
 */
final class Auth
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->auth()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Troca `clientId` e `clientSecret` por um token JWT (`POST /v1/auth/login`).
     *
     * @param AuthLoginRequest|AuthLoginRequestArray $request
     * @throws ParceleCartException
     */
    public function login($request): AuthLoginResponse
    {
        $body = JsonBody::take($request, AuthLoginRequest::class, 'auth()->login()');
        $result = $this->http->request('POST', '/v1/auth/login', [], $body, false);
        return AuthLoginResponse::fromArray(ModelData::asArray($result));
    }

    /**
     * Renova um token ainda válido (`POST /v1/auth/refresh-token`).
     *
     * @param RefreshTokenRequest|RefreshTokenRequestArray $request
     * @throws ParceleCartException
     */
    public function refreshToken($request): RefreshTokenResponse
    {
        $body = JsonBody::take($request, RefreshTokenRequest::class, 'auth()->refreshToken()');
        $result = $this->http->request('POST', '/v1/auth/refresh-token', [], $body, false);
        return RefreshTokenResponse::fromArray(ModelData::asArray($result));
    }
}
