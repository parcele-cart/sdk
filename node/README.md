# ParceleCart SDK para Node.js

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em Node.js, com TypeScript: links de pagamento, cobranças (cartão, Pix e
Bolepix), pedidos, vendas, recebíveis e simulador de taxas.

- Login e renovação do token automáticos.
- Tipos completos do que você envia e do que recebe, com as descrições da
  documentação aparecendo no editor.
- Erros com classe própria (`BadRequestError`, `AuthenticationError`…).
- Sem dependências: usa o `fetch` nativo do Node.

## Sumário

1. [Requisitos](#1-requisitos)
2. [Instalação](#2-instalação)
3. [Primeiros passos](#3-primeiros-passos)
4. [Configuração](#4-configuração)
5. [Exemplos por recurso](#5-exemplos-por-recurso)
6. [Tipos](#6-tipos)
7. [Erros](#7-erros)
8. [Valores, datas e status](#8-valores-datas-e-status)
9. [Segurança](#9-segurança)
10. [Para quem mantém o SDK](#10-para-quem-mantém-o-sdk)

---

## 1. Requisitos

- Node.js **18 ou mais novo**.
- Credenciais de integrador da ParceleCart: `clientId` e `clientSecret`.
- Uso **só no servidor**. O SDK manda o seu segredo e, na cobrança de cartão,
  os dados do cartão: nunca use no navegador nem em app.

## 2. Instalação

```bash
npm install https://github.com/parcele-cart/sdk/releases/download/node-v0.1.0/parcelecart-sdk-0.1.0.tgz
# ou
yarn add https://github.com/parcele-cart/sdk/releases/download/node-v0.1.0/parcelecart-sdk-0.1.0.tgz
# ou
pnpm add https://github.com/parcele-cart/sdk/releases/download/node-v0.1.0/parcelecart-sdk-0.1.0.tgz
```

> O pacote é distribuído pelas [Releases do GitHub](https://github.com/parcele-cart/sdk/releases),
> não pelo npm. Para atualizar, troque a versão no link (nas duas posições) e rode
> o comando de novo. O `import` continua o mesmo: `@parcelecart/sdk`.

Funciona com `import` (ESM) e com `require` (CommonJS).

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bash
PARCELECART_CLIENT_ID=seu-client-id
PARCELECART_CLIENT_SECRET=seu-client-secret
```

**Passo 2.** Crie o cliente uma vez e reaproveite em toda a aplicação:

```ts
import { ParceleCart } from '@parcelecart/sdk';

export const parcelecart = new ParceleCart({
  clientId: process.env.PARCELECART_CLIENT_ID!,
  clientSecret: process.env.PARCELECART_CLIENT_SECRET!,
  environment: 'sandbox', // troque para 'production' quando for ao ar
});
```

Com CommonJS:

```js
const { ParceleCart } = require('@parcelecart/sdk');
```

**Passo 3.** Crie seu primeiro link de pagamento:

```ts
const link = await parcelecart.paymentLinks.create({
  valueLiquid: 15075, // R$ 150,75 em centavos
  expirationDate: '2026-12-31',
  orders: [{ orderIds: ['PEDIDO-123'] }],
});

console.log(link.paymentUrl); // envie esta URL para o seu cliente pagar
```

Pronto. O login aconteceu sozinho na primeira chamada, e o token é renovado
quando precisa.

### Onde vai o token?

Você **não passa o token** em nenhum método. O cliente cuida disso:

1. Na primeira chamada, faz `POST /v1/auth/login` com o seu `clientId` e
   `clientSecret` e guarda o token em memória.
2. Em toda chamada seguinte, coloca o token no cabeçalho
   `Authorization: Bearer <token>`.
3. Perto de vencer (validade de 240 minutos), faz um login novo antes da
   chamada. Se a API recusar o token (401), faz login de novo e repete a
   chamada uma vez.

Para o código acima, o que vai pela rede é isto:

```text
→ POST /v1/auth/login
    Content-Type: application/json
    corpo: {"clientId":"...","clientSecret":"***"}
← 200  { "token": "eyJhbGciOi..." }

→ POST /v1/payment-link
    Authorization: Bearer eyJhbGciOi...
    Content-Type: application/json
    corpo: {"valueLiquid":15075,"expirationDate":"2026-12-31","orders":[{"orderIds":["PEDIDO-123"]}]}
← 200
```

Na segunda chamada, o login não se repete: o mesmo token é reaproveitado.
Por isso, crie o cliente **uma vez** e use em toda a aplicação.

Se quiser controlar o token por conta própria, `parcelecart.auth.login(...)` e
`parcelecart.auth.refreshToken(...)` também estão disponíveis.

## 4. Configuração

| Opção | Obrigatória | Padrão | O que faz |
|---|---|---|---|
| `clientId` | sim | | Credencial do integrador |
| `clientSecret` | sim | | Segredo do integrador |
| `environment` | sim* | | `'sandbox'` ou `'production'` |
| `baseUrl` | não | | Outro endereço da API (*substitui o `environment`) |
| `timeout` | não | `30000` | Tempo máximo de cada chamada, em milissegundos |
| `maxRetries` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 |
| `fetch` | não | `fetch` global | Outra implementação de `fetch` (por exemplo, em testes) |

| Ambiente | Endereço |
|---|---|
| `sandbox` | `https://api-sandbox.parcelecart.com.br` |
| `production` | `https://api.parcelecart.com.br` |

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes.

## 5. Exemplos por recurso

| Recurso | Métodos |
|---|---|
| `paymentLinks` | [`create`](#links-de-pagamento), [`list`](#links-de-pagamento), [`get`](#links-de-pagamento), [`getReceiptPdf`](#links-de-pagamento), [`cancel`](#links-de-pagamento) |
| `charges` | [`generatePixQrCode`](#cobranças), [`payWithCreditCard`](#cobranças), [`createBoletoPix`](#cobranças) |
| `orders` | [`upsert`](#pedidos-vendas-recebíveis-e-simulador) |
| `sales` | [`list`](#pedidos-vendas-recebíveis-e-simulador), [`get`](#pedidos-vendas-recebíveis-e-simulador) |
| `receivables` | [`getDaily`](#pedidos-vendas-recebíveis-e-simulador), [`getMonthly`](#pedidos-vendas-recebíveis-e-simulador) |
| `simulator` | [`consultPaymentFees`](#pedidos-vendas-recebíveis-e-simulador) |
| `auth` | `login`, `refreshToken` (opcional: o cliente já cuida do token) |

### Links de pagamento

```ts
// Criar, liberando só Pix e cartão no checkout
const link = await parcelecart.paymentLinks.create({
  valueLiquid: 10000, // R$ 100,00
  expirationDate: '2026-12-31',
  orders: [{ orderIds: ['PEDIDO-123'], description: 'Assinatura de dezembro' }],
  availableLinkMethods: ['PIX_QR_CODE', 'CARD'],
  urlRedirect: 'https://sualoja.com.br/obrigado',
  notifications: { email: { to: ['cliente@exemplo.com'] } },
});

// Consultar (com pedidos e tentativas de pagamento)
const detail = await parcelecart.paymentLinks.get(link.id!);
console.log(detail.status); // 'PENDENTE', 'PAGO', 'CANCELADO'…

// Listar os criados em setembro, mais novos primeiro
const page = await parcelecart.paymentLinks.list({
  dateType: 'CREATION',
  startDate: '2026-09-01',
  endDate: '2026-09-30',
  startTime: '00:00:00',
  endTime: '23:59:59',
  orderField: 'createdAt',
  orderOrientation: 'DESC',
  page: 1,
  limit: 20,
});
for (const { node } of page.edges ?? []) console.log(node?.id, node?.status);
console.log(page.pageInfo?.hasNextPage);

// Comprovante de um link pago
const receipt = await parcelecart.paymentLinks.getReceiptPdf(link.id!);
console.log(receipt.urlPdf);

// Cancelar um link pendente
await parcelecart.paymentLinks.cancel(link.id!);
```

### Cobranças

```ts
// Pix QR Code: cria o link e devolve o copia e cola
const pix = await parcelecart.charges.generatePixQrCode({
  paymentLink: { expirationDate: '2026-12-31', valueLiquid: 5000, orders: [{ orderIds: ['PEDIDO-124'] }] },
});
console.log(pix.pixQrCode?.emv); // código copia e cola
console.log(pix.pixQrCode?.qrcode?.base64); // imagem do QR Code

// Cartão de crédito: cria o link e cobra numa chamada só
const charge = await parcelecart.charges.payWithCreditCard({
  customer: { name: 'Maria Silva', email: 'maria@exemplo.com', document: '12345678909' },
  payment: { paymentMethod: 'CREDIT_CARD', installment: 3 },
  cardInfo: { number: '4761120000000148', holderName: 'MARIA SILVA', month: 12, year: 2034, cvv: '111' },
  paymentLink: { valueBrute: 30000, orders: [{ orderIds: ['PEDIDO-125'] }], expirationDate: '2026-12-31' },
});
if (charge.status === 'PAGO') {
  // aprovado
} else {
  console.log(charge.message); // motivo, em texto amigável
}

// Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
const bolepix = await parcelecart.charges.createBoletoPix({
  customer: { name: 'Maria Silva', email: 'maria@exemplo.com', document: '12345678909' },
  payment: {
    dueDate: '2026-12-20',
    valueLiquid: 25000,
    orders: [{ orderIds: ['PEDIDO-126'] }],
    showPixOnPDF: true,
    showDocument: true,
    showImagesBase64: false,
  },
});
console.log(bolepix.paymentLink?.chargeDocument?.urlPdf);
```

### Pedidos, vendas, recebíveis e simulador

```ts
// Associar pedidos a um link (PAYMENTS) ou a uma venda (SALES)
await parcelecart.orders.upsert({
  idTypeAllocated: link.id!,
  typeAllocated: 'PAYMENTS',
  orders: [{ orderIds: ['PEDIDO-123', 'PEDIDO-123-B'] }],
});

// Vendas de um período e o detalhe de uma venda
const sales = await parcelecart.sales.list({
  startDate: '2026-09-01',
  endDate: '2026-09-30',
  startTime: '00:00:00',
  endTime: '23:59:59',
  status: 'CONFIRMADA',
});
const sale = await parcelecart.sales.get(sales.edges?.[0]?.node?.id ?? '');

// Recebíveis: aceita número ou texto (9 vira "09")
const month = await parcelecart.receivables.getMonthly(2026, 9);
const day = await parcelecart.receivables.getDaily(2026, 9, 2);

// Simulador: condições para R$ 100,00
const fees = await parcelecart.simulator.consultPaymentFees({ value: 10000, typeOut: 'CENTS' });
console.log(fees.CREDIT_CARD?.map((c) => `${c.installment}x de ${c.installment_amount}`));
```

## 6. Tipos

Todo método já sabe o que você envia e o que volta. Ao passar o mouse no
editor, aparece a descrição de cada campo, a mesma da documentação.

```ts
import type { PaymentLinkRequest, PaymentLink, PaymentLinkStatus } from '@parcelecart/sdk';

const request: PaymentLinkRequest = {
  valueLiquid: 10000,
  expirationDate: '2026-12-31',
  orders: [{ orderIds: ['PEDIDO-1'] }],
};
```

O TypeScript avisa antes de rodar:

```ts
await parcelecart.paymentLinks.create({ valueLiquid: 100, expirationDate: '2026-12-31' });
// ✗ falta `orders`

if (link.status === 'APROVADO') {}
// ✗ 'APROVADO' não é um status de link

await parcelecart.orders.upsert({ idTypeAllocated: 'x', typeAllocated: 'LINK' });
// ✗ só 'PAYMENTS' ou 'SALES'
```

Os tipos seguem a documentação. Campos que a documentação não garante na
resposta aparecem como opcionais (`?`): trate o caso de não virem.

Tipos úteis: `PaymentLinkRequest`, `PaymentLink`, `PaymentLinkDetail`,
`ListPaymentLinksParams`, `CreditCardChargeRequest`, `CreditCardChargeResult`,
`PixQrCodeRequest`, `PixQrCodeResult`, `BoletoPixRequest`, `BolepixResult`,
`OrderUpsertRequest`, `ListSalesParams`, `SaleDetail`, `ReceivableDaily`,
`ReceivableMonthly`, `FeeSimulationResult`, `PaymentLinkStatus`, `SaleStatus`.

## 7. Erros

Resposta da API fora de 2xx vira um erro com classe própria. Todos herdam de
`ParceleCartError`.

| Classe | Quando | `status` |
|---|---|---|
| `BadRequestError` | Dados recusados pela API | 400 |
| `AuthenticationError` | Credenciais inválidas | 401 |
| `NotFoundError` | Recurso não existe | 404 |
| `ConnectionError` | Sem resposta: rede ou tempo esgotado | 0 |
| `ParceleCartError` | Qualquer outro status | o da resposta |

```ts
import { BadRequestError, AuthenticationError, ConnectionError, ParceleCartError } from '@parcelecart/sdk';

try {
  await parcelecart.paymentLinks.create(request);
} catch (error) {
  if (error instanceof BadRequestError) {
    console.error('Corrija os dados:', error.messages); // lista de mensagens da API
  } else if (error instanceof AuthenticationError) {
    console.error('Confira o clientId e o clientSecret');
  } else if (error instanceof ConnectionError) {
    console.error('Sem resposta da ParceleCart; tente de novo mais tarde');
  } else if (error instanceof ParceleCartError) {
    console.error(error.status, error.message);
  } else {
    throw error;
  }
}
```

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `status` e `message`. Erro só quando a API não aceitou o pedido.

Os erros nunca trazem o token, o `clientSecret` nem os dados do cartão.

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo. Por exemplo, `PaymentLink.valueLiquid` volta **em reais** |
| Datas | Texto `AAAA-MM-DD` |
| Horas | Texto `HH:mm:ss` |
| Status do link | `PENDENTE`, `PROCESSANDO`, `PAGO`, `EXPIRADO`, `CANCELADO`, `ESTORNADA` |
| Status da venda | `PENDENTE`, `CONFIRMADA`, `DESFEITA`, `NEGADA`, `ESTORNADA` |

## 9. Segurança

- Credenciais só em variável de ambiente ou cofre de segredos.
- O SDK roda **só no servidor**. A cobrança de cartão recebe o número do
  cartão: não registre o corpo da requisição em log.
- O token fica só em memória, dentro do cliente.
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

```bash
npm install
npm run generate     # regenera os tipos a partir de ../openapi/openapi.json
npm run typecheck    # tipos do código e o teste de tipos (test/types.check.ts)
npm test             # testes sem rede (U01–U17)
npm run build        # gera dist/esm e dist/cjs
```

Cenários contra a API (E01–E18), descritos em
[`../scenarios/README.md`](../scenarios/README.md):

```bash
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  npm run test:e2e
```

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
