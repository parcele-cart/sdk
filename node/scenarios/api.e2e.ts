// Cenários contra a API de verdade (sandbox ou release-v2).
// Catálogo e regras: ../../scenarios/README.md. Rodar: `npm run test:e2e`.
// Sem as variáveis de ambiente, tudo aparece como pulado e nada é chamado.
import { afterAll, describe, expect, it } from 'vitest';
import {
  AuthenticationError,
  BadRequestError,
  NotFoundError,
  ParceleCart,
  type CreditCardChargeRequest,
  type ParceleCartOptions,
  type PaymentLinkRequest,
} from '../src/index.js';
import { isProductionUrl } from './guard.js';

// ------------------------------------------------------------ configuração

const env = process.env;
const clientId = env.PARCELECART_CLIENT_ID ?? '';
const clientSecret = env.PARCELECART_CLIENT_SECRET ?? '';
const target: Pick<ParceleCartOptions, 'environment' | 'baseUrl'> = env.PARCELECART_BASE_URL
  ? { baseUrl: env.PARCELECART_BASE_URL }
  : { environment: env.PARCELECART_ENVIRONMENT as ParceleCartOptions['environment'] };

const configured = Boolean(clientId && clientSecret && (env.PARCELECART_BASE_URL || env.PARCELECART_ENVIRONMENT));
const isProduction = env.PARCELECART_ENVIRONMENT === 'production' || isProductionUrl(env.PARCELECART_BASE_URL);
const productionBlocked = isProduction && env.PARCELECART_E2E_ALLOW_PRODUCTION !== '1';

/** Cenários que podem rodar no ambiente escolhido. */
const enabled = configured && !productionBlocked;
/** Cenários que geram cobrança no banco ou no cartão: nunca em produção. */
const outsideProduction = enabled && !isProduction;
const cardEnabled = outsideProduction && env.PARCELECART_E2E_CARD === '1';
const bolepixEnabled = outsideProduction && env.PARCELECART_E2E_BOLEPIX === '1';

if (!configured) {
  console.warn(
    '[cenários] Pulados: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL).',
  );
} else if (productionBlocked) {
  console.warn('[cenários] Produção recusada. Para rodar os cenários seguros em produção: PARCELECART_E2E_ALLOW_PRODUCTION=1.');
}

// Datas no fuso de São Paulo, no formato AAAA-MM-DD.
const formatDate = (date: Date) =>
  new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Sao_Paulo', year: 'numeric', month: '2-digit', day: '2-digit' }).format(date);
const DAY = 24 * 60 * 60 * 1000;
const today = formatDate(new Date());
const tomorrow = formatDate(new Date(Date.now() + DAY));
const weekAgo = formatDate(new Date(Date.now() - 7 * DAY));
const [year, month, day] = today.split('-') as [string, string, string];

/** Prefixo dos pedidos desta rodada, para achar no banco. */
const runTag = `SDK-E2E-NODE-${new Date().toISOString().replace(/[-:TZ.]/g, '').slice(0, 14)}`;

const parcelecart = enabled ? new ParceleCart({ clientId, clientSecret, ...target }) : (undefined as unknown as ParceleCart);

/** Links criados nesta rodada; os que ainda estiverem abertos são cancelados no fim. */
const openLinks = new Set<string>();

afterAll(async () => {
  for (const id of openLinks) {
    await parcelecart.paymentLinks.cancel(id).catch((error) => {
      console.warn(`[cenários] Não consegui cancelar o link ${id}: ${(error as Error).message}`);
    });
  }
});

// ----------------------------------------------------------------- cenários

describe.runIf(enabled)(`Cenários contra a API (${env.PARCELECART_BASE_URL ?? env.PARCELECART_ENVIRONMENT ?? "sem ambiente"})`, () => {
  let linkId: string | undefined;
  let saleId: string | undefined;
  let paidCardLinkId: string | undefined;

  it('E01 login válido', async () => {
    const { token } = await parcelecart.auth.login({ clientId, clientSecret });
    expect(token).toBeTypeOf('string');
    expect(token!.split('.')).toHaveLength(3);
  });

  it('E02 login inválido', async () => {
    const wrong = new ParceleCart({ clientId, clientSecret: 'segredo-invalido-cenario-e02', ...target });
    const error = await wrong.sales
      .list({ startDate: today, endDate: today, startTime: '00:00:00', endTime: '23:59:59' })
      .catch((e) => e);
    expect(error).toBeInstanceOf(AuthenticationError);
    expect(error.status).toBe(401);
  });

  it('E03 simulador de taxas', async () => {
    const fees = await parcelecart.simulator.consultPaymentFees({ value: 10000, typeOut: 'CENTS' });
    expect(fees.CREDIT_CARD?.length ?? 0).toBeGreaterThanOrEqual(1);
    expect(fees.DEBIT).toBeDefined();
    expect(fees.PIX).toBeDefined();
  });

  it('E04 criar link', async () => {
    const link = await parcelecart.paymentLinks.create({
      valueLiquid: 100,
      expirationDate: tomorrow,
      orders: [{ orderIds: [`${runTag}-E04`], description: 'Cenário E04 do SDK' }],
      availableLinkMethods: ['PIX_QR_CODE', 'CARD'],
    });
    // Entra na limpeza antes das verificações: é cancelado mesmo se alguma falhar.
    if (link.id) openLinks.add(link.id);
    expect(link.id).toBeTruthy();
    expect(link.paymentUrl).toMatch(/^https?:\/\//);
    expect(link.status).toBe('PENDENTE');
    linkId = link.id;
  });

  it('E05 consultar link', async (context) => {
    if (!linkId) return context.skip();
    const detail = await parcelecart.paymentLinks.get(linkId);
    expect(detail.id).toBe(linkId);
    expect(detail.status).toBe('PENDENTE');
    expect(detail.orders?.flatMap((order) => order.orderIds)).toContain(`${runTag}-E04`);
  });

  it('E06 listar links', async (context) => {
    if (!linkId) return context.skip();
    const page = await parcelecart.paymentLinks.list({
      dateType: 'CREATION',
      startDate: today,
      endDate: today,
      startTime: '00:00:00',
      endTime: '23:59:59',
      orderField: 'createdAt',
      orderOrientation: 'DESC',
      limit: 50,
    });
    expect(page.pageInfo).toBeDefined();
    expect(page.edges?.map((edge) => edge.node?.id)).toContain(linkId);
  });

  it('E07 associar pedido', async (context) => {
    if (!linkId) return context.skip();
    await parcelecart.orders.upsert({
      idTypeAllocated: linkId,
      typeAllocated: 'PAYMENTS',
      orders: [{ orderIds: [`${runTag}-E07`], description: 'Cenário E07 do SDK' }],
    });
    const detail = await parcelecart.paymentLinks.get(linkId);
    expect(detail.orders?.flatMap((order) => order.orderIds)).toContain(`${runTag}-E07`);
  });

  it('E08 cancelar link', async (context) => {
    if (!linkId) return context.skip();
    const result = await parcelecart.paymentLinks.cancel(linkId);
    expect(result.message).toBeTruthy();
    openLinks.delete(linkId);
    const detail = await parcelecart.paymentLinks.get(linkId);
    expect(detail.status).toBe('CANCELADO');
  });

  it('E09 link inexistente', async () => {
    const error = await parcelecart.paymentLinks.get('00000000-0000-4000-8000-000000000000').catch((e) => e);
    expect(error).toBeInstanceOf(NotFoundError);
    expect(error.status).toBe(404);
  });

  it('E10 dados inválidos', async () => {
    const invalid = { valueLiquid: 100, expirationDate: 'data-invalida' } as unknown as PaymentLinkRequest;
    const error = await parcelecart.paymentLinks.create(invalid).catch((e) => e);
    expect(error).toBeInstanceOf(BadRequestError);
    expect(error.messages.length).toBeGreaterThanOrEqual(1);
  });

  it.runIf(outsideProduction)('E11 Pix QR Code', async () => {
    const pix = await parcelecart.charges.generatePixQrCode({
      paymentLink: { expirationDate: tomorrow, valueLiquid: 100, orders: [{ orderIds: [`${runTag}-E11`] }] },
    });
    if (pix.idPaymentLink) openLinks.add(pix.idPaymentLink);
    expect(pix.idPaymentLink).toBeTruthy();
    expect(pix.pixQrCode?.emv).toBeTruthy();
  });

  it('E12 listar vendas', async () => {
    const page = await parcelecart.sales.list({
      startDate: weekAgo,
      endDate: today,
      startTime: '00:00:00',
      endTime: '23:59:59',
      limit: 5,
    });
    expect(page.pageInfo).toBeDefined();
    saleId = page.edges?.[0]?.node?.id;
  });

  it('E13 consultar venda', async (context) => {
    if (!saleId) return context.skip();
    const sale = await parcelecart.sales.get(saleId);
    expect(sale.id).toBe(saleId);
  });

  it('E14 recebíveis do mês', async () => {
    const days = await parcelecart.receivables.getMonthly(year, month);
    expect(Array.isArray(days)).toBe(true);
  });

  it('E15 recebíveis do dia', async () => {
    const receivables = await parcelecart.receivables.getDaily(year, month, day);
    expect(receivables).toBeTypeOf('object');
    expect(Array.isArray(receivables)).toBe(false);
  });

  it.runIf(cardEnabled)('E16 cobrança no cartão', async () => {
    const request: CreditCardChargeRequest = {
      customer: { name: 'Cliente Teste SDK', email: 'sdk-e2e@example.com', document: env.PARCELECART_E2E_DOCUMENT ?? '' },
      payment: { paymentMethod: 'CREDIT_CARD', installment: 1 },
      cardInfo: {
        number: env.PARCELECART_E2E_CARD_NUMBER ?? '',
        holderName: env.PARCELECART_E2E_CARD_HOLDER ?? 'CLIENTE TESTE',
        month: Number(env.PARCELECART_E2E_CARD_MONTH ?? 12),
        year: Number(env.PARCELECART_E2E_CARD_YEAR ?? new Date().getFullYear() + 2),
        cvv: env.PARCELECART_E2E_CARD_CVV ?? '',
      },
      paymentLink: { valueBrute: 100, orders: [{ orderIds: [`${runTag}-E16`] }], expirationDate: tomorrow },
    };
    const result = await parcelecart.charges.payWithCreditCard(request);
    // Entra na limpeza antes das verificações; sai só se o pagamento foi aprovado.
    if (result.idPaymentLink) openLinks.add(result.idPaymentLink);
    expect(result.idPaymentLink).toBeTruthy();
    expect(['PENDENTE', 'PROCESSANDO', 'PAGO', 'CANCELADO', 'ESTORNADO']).toContain(result.status);
    if (result.status === 'PAGO') {
      paidCardLinkId = result.idPaymentLink;
      openLinks.delete(result.idPaymentLink!);
    }
  });

  it.runIf(cardEnabled)('E17 comprovante', async (context) => {
    if (!paidCardLinkId) return context.skip();
    const receipt = await parcelecart.paymentLinks.getReceiptPdf(paidCardLinkId);
    expect(receipt.urlPdf).toMatch(/^https?:\/\//);
  });

  it.runIf(bolepixEnabled)('E18 Bolepix', async () => {
    const result = await parcelecart.charges.createBoletoPix({
      customer: { name: 'Cliente Teste SDK', email: 'sdk-e2e@example.com', document: env.PARCELECART_E2E_DOCUMENT ?? '' },
      payment: {
        dueDate: tomorrow,
        valueLiquid: 500,
        orders: [{ orderIds: [`${runTag}-E18`] }],
        showPixOnPDF: true,
        showDocument: true,
        showImagesBase64: false,
      },
    });
    const id = result.paymentLink?.paymentLinkId;
    if (id) openLinks.add(id);
    expect(id).toBeTruthy();
  });
});
