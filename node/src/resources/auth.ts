import type { Requester } from '../http.js';
import type { AuthLoginRequest, AuthLoginResponse, RefreshTokenRequest, RefreshTokenResponse } from '../types.js';

/**
 * Rotas de autenticação.
 *
 * O cliente já faz o login e a renovação sozinho; use estes métodos só se
 * quiser controlar o token por conta própria.
 */
export class Auth {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Troca `clientId` e `clientSecret` por um token JWT (`POST /v1/auth/login`). */
  login(body: AuthLoginRequest): Promise<AuthLoginResponse> {
    return this.#http.request({ method: 'POST', path: '/v1/auth/login', body, authenticated: false });
  }

  /** Renova um token ainda válido (`POST /v1/auth/refresh-token`). */
  refreshToken(body: RefreshTokenRequest): Promise<RefreshTokenResponse> {
    return this.#http.request({ method: 'POST', path: '/v1/auth/refresh-token', body, authenticated: false });
  }
}
