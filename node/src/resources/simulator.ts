import type { Requester } from '../http.js';
import type { FeeSimulationRequest, FeeSimulationResult } from '../types.js';

/** Simulador de taxas. */
export class Simulator {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /** Simula as condições de pagamento (crédito por parcela, débito e Pix) para um valor (`POST /v1/simulator/consult-payment-fees`). */
  consultPaymentFees(body: FeeSimulationRequest): Promise<FeeSimulationResult> {
    return this.#http.request({ method: 'POST', path: '/v1/simulator/consult-payment-fees', body });
  }
}
