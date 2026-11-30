import { AuthenticationError } from './errors.js';
import { Requester, Transport } from './http.js';
import { Auth } from './resources/auth.js';
import { Charges } from './resources/charges.js';
import { Orders } from './resources/orders.js';
import { PaymentLinks } from './resources/paymentLinks.js';
import { Receivables } from './resources/receivables.js';
import { Sales } from './resources/sales.js';
import { Simulator } from './resources/simulator.js';
import { TokenManager } from './token.js';
import type { AuthLoginResponse } from './types.js';

/** Ambiente da API. */
export type Environment = 'sandbox' | 'production';

/** Endereço de cada ambiente. */
export const ENVIRONMENT_URLS: Record<Environment, string> = {
  sandbox: 'https://api-sandbox.parcelecart.com.br',
  production: 'https://api.parcelecart.com.br',
};

/** Opções do cliente. */
export interface ParceleCartOptions {
  /** Credencial do integrador. */
  clientId: string;
  /** Segredo do integrador. Fica só em memória; nunca vai para log nem erro. */
  clientSecret: string;
  /** `sandbox` ou `production`. Obrigatório, a não ser que `baseUrl` seja informado. */
  environment?: Environment;
  /** Endereço da API, no lugar do `environment` (testes, homologação interna). */
  baseUrl?: string;
  /** Tempo máximo de cada requisição, em milissegundos. Padrão: 30000. */
  timeout?: number;
  /** Quantas vezes repetir um `GET` em falha de rede, 429, 502, 503 ou 504. Padrão: 2. */
  maxRetries?: number;
  /** Implementação de `fetch` (padrão: a global do Node 18+). Útil em testes. */
  fetch?: typeof fetch;
}

/**
 * Cliente da API da ParceleCart.
 *
 * ```ts
 * const parcelecart = new ParceleCart({
 *   clientId: process.env.PARCELECART_CLIENT_ID!,
 *   clientSecret: process.env.PARCELECART_CLIENT_SECRET!,
 *   environment: 'sandbox',
 * });
 * const link = await parcelecart.paymentLinks.create({ ... });
 * ```
 *
 * O login acontece na primeira chamada e o token é renovado sozinho.
 */
export class ParceleCart {
  /** Endereço da API usado por este cliente. */
  readonly baseUrl: string;

  /** Autenticação manual (opcional: o cliente já cuida do token). */
  readonly auth: Auth;
  /** Links de pagamento. */
  readonly paymentLinks: PaymentLinks;
  /** Cobranças: cartão de crédito, Pix QR Code e Bolepix. */
  readonly charges: Charges;
  /** Pedidos. */
  readonly orders: Orders;
  /** Vendas. */
  readonly sales: Sales;
  /** Recebíveis. */
  readonly receivables: Receivables;
  /** Simulador de taxas. */
  readonly simulator: Simulator;

  constructor(options: ParceleCartOptions) {
    if (!options || typeof options !== 'object') throw new TypeError('Informe as opções do cliente.');
    const { clientId, clientSecret } = options;
    if (typeof clientId !== 'string' || clientId.trim() === '') throw new TypeError('Informe o clientId.');
    if (typeof clientSecret !== 'string' || clientSecret.trim() === '') throw new TypeError('Informe o clientSecret.');

    this.baseUrl = resolveBaseUrl(options);

    const timeoutMs = options.timeout ?? 30_000;
    if (!Number.isFinite(timeoutMs) || timeoutMs <= 0) throw new TypeError('timeout deve ser maior que zero (milissegundos).');

    const maxRetries = options.maxRetries ?? 2;
    if (!Number.isInteger(maxRetries) || maxRetries < 0) throw new TypeError('maxRetries deve ser um inteiro maior ou igual a zero.');

    const fetchImpl = options.fetch ?? globalThis.fetch;
    if (typeof fetchImpl !== 'function') {
      throw new TypeError('fetch não está disponível: use Node 18 ou mais novo, ou passe a opção fetch.');
    }

    const transport = new Transport({
      baseUrl: this.baseUrl,
      timeoutMs,
      maxRetries,
      fetch: fetchImpl.bind(globalThis),
    });

    // O segredo fica só neste fechamento: não vira propriedade do cliente.
    const tokens = new TokenManager(async () => {
      const response = await transport.send<AuthLoginResponse>({
        method: 'POST',
        path: '/v1/auth/login',
        body: { clientId, clientSecret },
      });
      if (!response?.token) {
        throw new AuthenticationError('ParceleCart não devolveu o token no login', { status: 200, messages: [] });
      }
      return response.token;
    });

    const requester = new Requester(transport, tokens);
    this.auth = new Auth(requester);
    this.paymentLinks = new PaymentLinks(requester);
    this.charges = new Charges(requester);
    this.orders = new Orders(requester);
    this.sales = new Sales(requester);
    this.receivables = new Receivables(requester);
    this.simulator = new Simulator(requester);
  }
}

function resolveBaseUrl(options: ParceleCartOptions): string {
  if (options.baseUrl !== undefined) {
    if (typeof options.baseUrl !== 'string' || !/^https?:\/\//.test(options.baseUrl)) {
      throw new TypeError('baseUrl deve começar com http:// ou https://.');
    }
    return options.baseUrl.replace(/\/+$/, '');
  }
  const environment = options.environment;
  if (environment === undefined) {
    throw new TypeError("Informe o environment: 'sandbox' ou 'production'.");
  }
  const url = ENVIRONMENT_URLS[environment];
  if (!url) throw new TypeError(`environment inválido: use 'sandbox' ou 'production'.`);
  return url;
}
