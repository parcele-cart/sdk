import { pathSegment, type Requester } from '../http.js';
import type { ListSalesParams, SaleDetail, SaleListResponse } from '../types.js';

/** Vendas (cartão, Pix e boleto) do estabelecimento. */
export class Sales {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Lista as vendas de um período (`GET /v1/sale/list`). */
  list(params: ListSalesParams): Promise<SaleListResponse> {
    return this.#http.request({ method: 'GET', path: '/v1/sale/list', query: params });
  }

  /** Consulta uma venda (`GET /v1/sale/{id}`). */
  get(id: string): Promise<SaleDetail> {
    const segment = pathSegment(id, 'o id da venda');
    return this.#http.request({ method: 'GET', path: `/v1/sale/${segment}` });
  }
}
