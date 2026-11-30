import type { Requester } from '../http.js';
import type { OrderUpsertRequest } from '../types.js';

/** Pedidos associados a links de pagamento ou vendas. */
export class Orders {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Adiciona ou atualiza pedidos de um link ou de uma venda (`POST /v1/order`). A API não devolve corpo. */
  async upsert(body: OrderUpsertRequest): Promise<void> {
    await this.#http.request<unknown>({ method: 'POST', path: '/v1/order', body });
  }
}
