import { pathSegment, type Requester } from '../http.js';
import type {
  ListPaymentLinksParams,
  MessageResponse,
  PaymentLink,
  PaymentLinkDetail,
  PaymentLinkListResponse,
  PaymentLinkRequest,
  ReceiptPdf,
} from '../types.js';

/** Links de pagamento. */
export class PaymentLinks {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Cria um link de pagamento (`POST /v1/payment-link`). `valueLiquid` em centavos. */
  create(body: PaymentLinkRequest): Promise<PaymentLink> {
    return this.#http.request({ method: 'POST', path: '/v1/payment-link', body });
  }

  /** Lista os links de pagamento de um período (`GET /v1/payment-link/list`). */
  list(params: ListPaymentLinksParams): Promise<PaymentLinkListResponse> {
    return this.#http.request({ method: 'GET', path: '/v1/payment-link/list', query: params });
  }

  /** Consulta um link de pagamento, com pedidos e tentativas (`GET /v1/payment-link/{idLinkPayment}`). */
  get(idLinkPayment: string): Promise<PaymentLinkDetail> {
    const id = pathSegment(idLinkPayment, 'o id do link de pagamento');
    return this.#http.request({ method: 'GET', path: `/v1/payment-link/${id}` });
  }

  /** Comprovante do link pago (`GET /v1/payment-link/receipt-pdf/{idPaymentLink}`). */
  getReceiptPdf(idPaymentLink: string): Promise<ReceiptPdf> {
    const id = pathSegment(idPaymentLink, 'o id do link de pagamento');
    return this.#http.request({ method: 'GET', path: `/v1/payment-link/receipt-pdf/${id}` });
  }

  /** Cancela um link de pagamento pendente (`POST /v1/payment-link/cancel/{id}`). */
  cancel(id: string): Promise<MessageResponse> {
    const segment = pathSegment(id, 'o id do link de pagamento');
    return this.#http.request({ method: 'POST', path: `/v1/payment-link/cancel/${segment}` });
  }
}
