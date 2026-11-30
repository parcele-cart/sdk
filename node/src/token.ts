/** Validade usada quando o token não traz `exp` legível (240 minutos, como na documentação). */
const DEFAULT_LIFETIME_MS = 240 * 60 * 1000;

/** Renova antes de vencer, para a chamada não chegar com o token no limite. */
const RENEW_MARGIN_MS = 60 * 1000;

/** Lê o `exp` do JWT (sem validar a assinatura). Devolve `undefined` se não der. */
export function readJwtExpiry(token: string): number | undefined {
  const payload = token.split('.')[1];
  if (!payload) return undefined;
  try {
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4);
    const claims = JSON.parse(atob(padded)) as { exp?: unknown };
    return typeof claims.exp === 'number' ? claims.exp * 1000 : undefined;
  } catch {
    return undefined;
  }
}

/**
 * Guarda o token em memória e faz o login quando precisa.
 *
 * Chamadas simultâneas esperam o mesmo login. O token fica num campo privado
 * (`#token`), que não aparece em `console.log` nem em `JSON.stringify`.
 */
export class TokenManager {
  #token: string | undefined;
  #expiresAt = 0;
  #pending: Promise<string> | undefined;
  readonly #login: () => Promise<string>;
  readonly #now: () => number;

  constructor(login: () => Promise<string>, now: () => number = Date.now) {
    this.#login = login;
    this.#now = now;
  }

  /** Devolve um token válido, fazendo login se não houver ou se estiver perto de vencer. */
  async getToken(): Promise<string> {
    if (this.#token && this.#now() < this.#expiresAt - RENEW_MARGIN_MS) return this.#token;

    if (!this.#pending) {
      this.#pending = this.#login()
        .then((token) => {
          this.#token = token;
          this.#expiresAt = readJwtExpiry(token) ?? this.#now() + DEFAULT_LIFETIME_MS;
          return token;
        })
        .finally(() => {
          this.#pending = undefined;
        });
    }
    return this.#pending;
  }

  /** Descarta o token recusado pela API (só se ainda for o atual). */
  invalidate(token: string): void {
    if (this.#token === token) {
      this.#token = undefined;
      this.#expiresAt = 0;
    }
  }
}
