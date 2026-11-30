import type { Requester } from '../http.js';
import type {
  BolepixResult,
  BoletoPixRequest,
  CreditCardChargeRequest,
  CreditCardChargeResult,
  PixQrCodeRequest,
  PixQrCodeResult,
} from '../types.js';

/**
 * Cobranças: cartão de crédito, Pix QR Code e Bolepix.
 *
 * O resultado de negócio (aprovado, recusado, `errors`) vem no corpo da
 * resposta e é devolvido, não lançado. Erro só para resposta HTTP fora de 2xx.
 */
export class Charges {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Gera um Bolepix (boleto com Pix) para um link (`POST /v1/payment-link/add-payment-boleto-pix`). */
  createBoletoPix(body: BoletoPixRequest): Promise<BolepixResult> {
    return this.#http.request({ method: 'POST', path: '/v1/payment-link/add-payment-boleto-pix', body });
  }

  /** Gera o Pix QR Code de um link (`POST /v1/payment/pix-qrcode/generate`). */
  generatePixQrCode(body: PixQrCodeRequest): Promise<PixQrCodeResult> {
    return this.#http.request({ method: 'POST', path: '/v1/payment/pix-qrcode/generate', body });
  }

  /**
   * Cria o link e cobra no cartão de crédito numa chamada só
   * (`POST /v1/payment/credit-card/pay`). `valueBrute` em centavos.
   *
   * Recebe os dados do cartão: chame só do seu servidor, nunca do navegador.
   * Esta chamada nunca é repetida automaticamente, para não cobrar duas vezes.
   */
  payWithCreditCard(body: CreditCardChargeRequest): Promise<CreditCardChargeResult> {
    return this.#http.request({ method: 'POST', path: '/v1/payment/credit-card/pay', body });
  }
}
