// Teste de tipos: este arquivo não roda, só é compilado (`npm run typecheck`).
// Cada `@ts-expect-error` prova que o TypeScript recusa um envio ou uso errado;
// se a tipagem ficar frouxa, a linha deixa de dar erro e o build quebra.
import type {
  CreditCardChargeRequest,
  CreditCardChargeResult,
  PaymentLink,
  PaymentLinkDetail,
  PaymentLinkStatus,
  ReceivableMonthly,
} from '../src/index.js';
import { ParceleCart } from '../src/index.js';

declare const parcelecart: ParceleCart;

export async function envio() {
  // Envio certo compila.
  await parcelecart.paymentLinks.create({
    valueLiquid: 15075,
    expirationDate: '2026-12-31',
    orders: [{ orderIds: ['PEDIDO-1'] }],
    availableLinkMethods: ['CARD', 'PIX_QR_CODE'],
  });

  // @ts-expect-error falta `orders`, que é obrigatório
  await parcelecart.paymentLinks.create({ valueLiquid: 100, expirationDate: '2026-12-31' });

  // @ts-expect-error valor em texto: a API espera número (centavos)
  await parcelecart.paymentLinks.create({ valueLiquid: '100', expirationDate: '2026-12-31', orders: [] });

  await parcelecart.paymentLinks.create({
    valueLiquid: 100,
    expirationDate: '2026-12-31',
    orders: [],
    // @ts-expect-error método de pagamento que não existe
    availableLinkMethods: ['DINHEIRO'],
  });

  // @ts-expect-error campo que não existe no contrato
  await parcelecart.paymentLinks.create({ valueLiquid: 100, expirationDate: '2026-12-31', orders: [], desconto: 10 });

  const card: CreditCardChargeRequest = {
    customer: { name: 'Cliente', email: 'cliente@exemplo.com', document: '00000000000' },
    // @ts-expect-error esta rota só aceita CREDIT_CARD
    payment: { paymentMethod: 'PIX', installment: 1 },
    cardInfo: { number: '4111111111111111', holderName: 'CLIENTE', month: 12, year: 2030, cvv: '123' },
    paymentLink: { valueBrute: 100, orders: [], expirationDate: '2026-12-31' },
  };
  void card;

  // @ts-expect-error a listagem exige o período e o tipo de data
  await parcelecart.paymentLinks.list({ startDate: '2026-09-01' });

  await parcelecart.orders.upsert({
    idTypeAllocated: 'link-1',
    // @ts-expect-error alvo inválido: só PAYMENTS ou SALES
    typeAllocated: 'LINK',
    orders: [],
  });

  // @ts-expect-error typeOut é obrigatório
  await parcelecart.simulator.consultPaymentFees({ value: 10000 });
}

export async function resposta() {
  const link: PaymentLink = await parcelecart.paymentLinks.create({
    valueLiquid: 100,
    expirationDate: '2026-12-31',
    orders: [],
  });

  // O status é uma lista fechada de valores.
  const status: PaymentLinkStatus | undefined = link.status;
  if (status === 'PAGO' || status === 'CANCELADO') void status;
  // @ts-expect-error status que não existe na API
  if (link.status === 'APROVADO') void 0;

  // @ts-expect-error o id é texto, não número
  const id: number = link.id;
  void id;

  const detail: PaymentLinkDetail = await parcelecart.paymentLinks.get('link-1');
  // Pedidos e tentativas vêm tipados.
  detail.orders?.forEach((order) => order.orderIds.map((code) => code.toUpperCase()));
  detail.payments?.forEach((attempt) => attempt.type);

  const charge: CreditCardChargeResult = await parcelecart.charges.payWithCreditCard({} as CreditCardChargeRequest);
  // @ts-expect-error status de cobrança que não existe
  if (charge.status === 'RECUSADO') void 0;

  const pix = await parcelecart.charges.generatePixQrCode({ paymentLink: { expirationDate: '2026-12-31', valueLiquid: 100 } });
  const copiaECola: string | undefined = pix.pixQrCode?.emv;
  void copiaECola;

  const month: ReceivableMonthly = await parcelecart.receivables.getMonthly(2026, 12);
  month.forEach((day) => `${day.day}: ${day.value}`);

  const fees = await parcelecart.simulator.consultPaymentFees({ value: 10000, typeOut: 'CENTS' });
  fees.CREDIT_CARD?.forEach((condition) => condition.installment);

  // upsert não devolve nada.
  const nothing: void = await parcelecart.orders.upsert({ idTypeAllocated: 'x', typeAllocated: 'SALES' });
  void nothing;
}
