import { pathSegment, type Requester } from '../http.js';
import type { ReceivableDaily, ReceivableMonthly } from '../types.js';

/** Número vira texto com dois dígitos (9 → "09"); texto passa como veio. */
function twoDigits(value: number | string): string {
  return typeof value === 'number' ? String(value).padStart(2, '0') : value;
}

/** Recebíveis (valores a receber) por dia ou por mês. */
export class Receivables {
  readonly #http: Requester;

  constructor(http: Requester) {
    this.#http = http;
  }

  /**
   * Recebíveis de um dia (`GET /v1/receivable/date/{year}/{month}/{day}`).
   * Aceita número ou texto: `getDaily(2026, 9, 2)` consulta 2026/09/02.
   */
  getDaily(year: number | string, month: number | string, day: number | string): Promise<ReceivableDaily> {
    const y = pathSegment(year, 'o ano');
    const m = pathSegment(twoDigits(month), 'o mês');
    const d = pathSegment(twoDigits(day), 'o dia');
    return this.#http.request({ method: 'GET', path: `/v1/receivable/date/${y}/${m}/${d}` });
  }

  /**
   * Recebíveis do mês, um item por dia (`GET /v1/receivable/{year}/{month}`).
   * Aceita número ou texto: `getMonthly(2026, 9)` consulta 2026/09.
   */
  getMonthly(year: number | string, month: number | string): Promise<ReceivableMonthly> {
    const y = pathSegment(year, 'o ano');
    const m = pathSegment(twoDigits(month), 'o mês');
    return this.#http.request({ method: 'GET', path: `/v1/receivable/${y}/${m}` });
  }
}
