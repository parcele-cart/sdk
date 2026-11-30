import { AuthenticationError, ConnectionError, ParceleCartError, errorFromResponse } from './errors.js';
import type { TokenManager } from './token.js';
import { VERSION } from './version.js';

/** Uma requisição para a API. */
export interface RequestOptions {
  method: 'GET' | 'POST';
  /** Caminho a partir da raiz da API, já com os parâmetros de caminho codificados. */
  path: string;
  /** Parâmetros de consulta. Valores vazios (`undefined`, `null`, `''`) não vão na URL. */
  query?: object;
  /** Corpo enviado como JSON. */
  body?: unknown;
  /** `false` só nas rotas de autenticação, que não levam `Authorization`. */
  authenticated?: boolean;
}

/** Configuração do transporte HTTP. */
export interface TransportConfig {
  baseUrl: string;
  timeoutMs: number;
  maxRetries: number;
  fetch: typeof fetch;
  /** Espera entre retentativas. Trocada nos testes. */
  sleep?: (ms: number) => Promise<void>;
}

/** Status que justificam repetir um `GET`. */
const RETRYABLE_STATUS = new Set([429, 502, 503, 504]);

const defaultSleep = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms));

/** Espera da retentativa: 0,5 s, 1 s, 2 s…, com variação de ±20%. */
function backoff(attempt: number): number {
  return 500 * 2 ** attempt * (0.8 + Math.random() * 0.4);
}

/** Monta a URL final, sem perder um eventual prefixo de caminho do `baseUrl`. */
export function buildUrl(baseUrl: string, path: string, query?: object): string {
  const url = baseUrl.replace(/\/+$/, '') + path;
  if (!query) return url;

  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query)) {
    if (value === undefined || value === null || value === '') continue;
    if (Array.isArray(value)) {
      for (const item of value) params.append(key, String(item));
    } else {
      params.append(key, String(value));
    }
  }
  const search = params.toString();
  return search ? `${url}?${search}` : url;
}

/** Codifica um parâmetro de caminho e recusa valor vazio. */
export function pathSegment(value: string | number, name: string): string {
  const text = String(value ?? '').trim();
  // "." e ".." mudariam a rota (o fetch normaliza esses segmentos).
  if (text.length === 0 || text === '.' || text === '..') throw new TypeError(`Informe ${name}.`);
  return encodeURIComponent(text);
}

/**
 * Envia requisições: timeout, retentativas de `GET` e tradução de erros.
 * Não conhece o login; só recebe o token pronto.
 */
export class Transport {
  readonly #config: TransportConfig;

  constructor(config: TransportConfig) {
    this.#config = config;
  }

  async send<T>(options: RequestOptions, token?: string): Promise<T> {
    const { baseUrl, timeoutMs, maxRetries, fetch } = this.#config;
    const sleep = this.#config.sleep ?? defaultSleep;
    const url = buildUrl(baseUrl, options.path, options.query);

    const headers: Record<string, string> = {
      Accept: 'application/json',
      'User-Agent': `parcelecart-sdk-node/${VERSION}`,
    };
    if (token) headers.Authorization = `Bearer ${token}`;

    let payload: string | undefined;
    if (options.body !== undefined) {
      headers['Content-Type'] = 'application/json';
      payload = JSON.stringify(options.body);
    }

    // POST nunca é repetido aqui: repetir uma cobrança pode cobrar duas vezes.
    const retries = options.method === 'GET' ? maxRetries : 0;

    for (let attempt = 0; ; attempt++) {
      let response: Response;
      let text: string;
      try {
        response = await fetch(url, {
          method: options.method,
          headers,
          body: payload,
          // Nunca seguir redirecionamento: o fetch reenviaria o corpo (dados do
          // cartão, clientSecret) para outro endereço. Um 3xx vira erro.
          redirect: 'manual',
          signal: AbortSignal.timeout(timeoutMs),
        });
        text = await response.text();
      } catch (error) {
        if (attempt < retries) {
          await sleep(backoff(attempt));
          continue;
        }
        throw connectionError(error, timeoutMs);
      }

      if (RETRYABLE_STATUS.has(response.status) && attempt < retries) {
        await sleep(backoff(attempt));
        continue;
      }

      return parseResponse<T>(response.status, text);
    }
  }
}

/** Interpreta a resposta: corpo vazio vira `undefined`; fora de 2xx vira erro. */
function parseResponse<T>(status: number, text: string): T {
  let body: unknown;
  let isJson = true;
  if (text.trim().length > 0) {
    try {
      body = JSON.parse(text);
    } catch {
      body = text;
      isJson = false;
    }
  }

  if (status < 200 || status >= 300) throw errorFromResponse(status, body);

  if (!isJson) {
    // Sem o corpo no erro: numa resposta de login ele poderia trazer o token.
    throw new ParceleCartError(`ParceleCart respondeu ${status} com um corpo que não é JSON`, {
      status,
      messages: [],
    });
  }
  return body as T;
}

/** Traduz a falha do `fetch` (rede ou tempo esgotado) em `ConnectionError`. */
function connectionError(error: unknown, timeoutMs: number): ConnectionError {
  const name = (error as { name?: string } | undefined)?.name;
  const message =
    name === 'TimeoutError' || name === 'AbortError'
      ? `Sem resposta da ParceleCart em ${timeoutMs / 1000} s`
      : `Não foi possível conectar à ParceleCart: ${(error as Error)?.message ?? String(error)}`;
  return new ConnectionError(message, { status: 0, messages: [], cause: error });
}

/**
 * Faz as chamadas autenticadas: pega o token, envia e, se a API responder 401,
 * faz login de novo e repete uma única vez.
 */
export class Requester {
  readonly #transport: Transport;
  readonly #tokens: TokenManager;

  constructor(transport: Transport, tokens: TokenManager) {
    this.#transport = transport;
    this.#tokens = tokens;
  }

  async request<T>(options: RequestOptions): Promise<T> {
    if (options.authenticated === false) return this.#transport.send<T>(options);

    const token = await this.#tokens.getToken();
    try {
      return await this.#transport.send<T>(options, token);
    } catch (error) {
      if (!(error instanceof AuthenticationError)) throw error;
      this.#tokens.invalidate(token);
      const renewed = await this.#tokens.getToken();
      return this.#transport.send<T>(options, renewed);
    }
  }
}
