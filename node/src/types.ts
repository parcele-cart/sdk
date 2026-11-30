import type { operations } from './generated/openapi.js';

export * from './generated/schemas.js';

/** Filtros de `paymentLinks.list` (mesmos nomes da documentação). */
export type ListPaymentLinksParams = NonNullable<operations['listPaymentLinks']['parameters']['query']>;

/** Filtros de `sales.list` (mesmos nomes da documentação). */
export type ListSalesParams = NonNullable<operations['listSales']['parameters']['query']>;

/** Resultado da consulta de recebíveis do mês: um item por dia. */
export type ReceivableMonthlyItem = import('./generated/schemas.js').ReceivableMonthly[number];
