// Arquivo gerado por scripts/generate.mjs a partir de openapi/openapi.json.
// Não edite à mão: rode `npm run generate`.

import type { components } from './openapi.js';

/** Envelope de erro padrão da API ParceleCart. */
export type ApiError = components['schemas']['ApiError'];

export type MessageResponse = components['schemas']['MessageResponse'];

/** Metadados de paginação (formato relay). */
export type PageInfo = components['schemas']['PageInfo'];

/** Orientação da ordenação. */
export type OrderOrientation = components['schemas']['OrderOrientation'];

/** Data de referência do filtro: `DUE_DATE` (vencimento), `CREATION` (criação), `UPDATE` (última atualização), `PAYMENT_DATE` (pagamento). */
export type DateType = components['schemas']['DateType'];

/** Método de pagamento disponível no checkout. */
export type LinkMethod = components['schemas']['LinkMethod'];

/** Status do link de pagamento. */
export type PaymentLinkStatus = components['schemas']['PaymentLinkStatus'];

/** Status da venda. */
export type SaleStatus = components['schemas']['SaleStatus'];

/** Instrumento usado na tentativa de pagamento. */
export type PaymentInstrument = components['schemas']['PaymentInstrument'];

/** Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento). */
export type TypeOfSale = components['schemas']['TypeOfSale'];

/** Bandeira do cartão. */
export type Brand = components['schemas']['Brand'];

/** Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos). */
export type TypeOut = components['schemas']['TypeOut'];

/** Alvo da associação de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda). */
export type TypeAllocated = components['schemas']['TypeAllocated'];

/** Pedido associado a uma cobrança ou venda. */
export type OrderInput = components['schemas']['OrderInput'];

export type Order = components['schemas']['Order'];

/** Endereço do pagador. Se enviado, todos os campos são obrigatórios. */
export type Address = components['schemas']['Address'];

/** Dados do pagador. */
export type Customer = components['schemas']['Customer'];

/** Dados do cartão de crédito. */
export type CardInfo = components['schemas']['CardInfo'];

/** Notificação por e-mail do link de pagamento. */
export type EmailNotification = components['schemas']['EmailNotification'];

export type QrCode = components['schemas']['QrCode'];

export type AuthLoginRequest = components['schemas']['AuthLoginRequest'];

export type AuthLoginResponse = components['schemas']['AuthLoginResponse'];

export type RefreshTokenRequest = components['schemas']['RefreshTokenRequest'];

export type RefreshTokenResponse = components['schemas']['RefreshTokenResponse'];

export type PaymentLinkRequest = components['schemas']['PaymentLinkRequest'];

/** Link de pagamento criado. */
export type PaymentLink = components['schemas']['PaymentLink'];

export type PaymentLinkPaymentAttempt = components['schemas']['PaymentLinkPaymentAttempt'];

/** Detalhes de um link de pagamento. */
export type PaymentLinkDetail = components['schemas']['PaymentLinkDetail'];

export type PaymentLinkListNode = components['schemas']['PaymentLinkListNode'];

export type PaymentLinkListResponse = components['schemas']['PaymentLinkListResponse'];

export type ReceiptPdfContentItem = components['schemas']['ReceiptPdfContentItem'];

export type ReceiptPdf = components['schemas']['ReceiptPdf'];

export type BoletoPixRequest = components['schemas']['BoletoPixRequest'];

export type BolepixResult = components['schemas']['BolepixResult'];

export type PixQrCodeRequest = components['schemas']['PixQrCodeRequest'];

export type PixQrCodeResult = components['schemas']['PixQrCodeResult'];

export type CreditCardChargeRequest = components['schemas']['CreditCardChargeRequest'];

export type CreditCardChargeResult = components['schemas']['CreditCardChargeResult'];

export type OrderUpsertRequest = components['schemas']['OrderUpsertRequest'];

export type SaleListNode = components['schemas']['SaleListNode'];

export type SaleListResponse = components['schemas']['SaleListResponse'];

export type SaleDetail = components['schemas']['SaleDetail'];

export type ReceivableDaily = components['schemas']['ReceivableDaily'];

/** Um item por dia do mês. */
export type ReceivableMonthly = components['schemas']['ReceivableMonthly'];

export type FeeSimulationRequest = components['schemas']['FeeSimulationRequest'];

export type FeeSimulationCondition = components['schemas']['FeeSimulationCondition'];

export type FeeSimulationResult = components['schemas']['FeeSimulationResult'];
