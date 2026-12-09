import { readFileSync } from 'node:fs';
import { inspect } from 'node:util';
import { describe, expect, it } from 'vitest';
import {
  AuthenticationError,
  BadRequestError,
  ConnectionError,
  NotFoundError,
  ParceleCart,
  ParceleCartError,
  VERSION,
} from '../src/index.js';

// ---------------------------------------------------------------- utilidades

const fixture = (name: string): any =>
  JSON.parse(readFileSync(new URL(`../../fixtures/${name}.json`, import.meta.url), 'utf8'));

interface Call {
  url: string;
  method: string;
  headers: Record<string, string>;
  body?: any;
}

type Handler = (call: Call, init: RequestInit) => Response | Promise<Response>;

/** `fetch` falso: responde na ordem da lista e guarda cada chamada. */
function fakeFetch(handlers: Handler[]) {
  const calls: Call[] = [];
  let index = 0;
  const fn = async (input: RequestInfo | URL, init: RequestInit = {}) => {
    const call: Call = {
      url: String(input),
      method: init.method ?? 'GET',
      headers: { ...(init.headers as Record<string, string>) },
      body: typeof init.body === 'string' ? JSON.parse(init.body) : undefined,
    };
    calls.push(call);
    const handler = handlers[index++];
    if (!handler) throw new Error(`chamada inesperada: ${call.method} ${call.url}`);
    return handler(call, init);
  };
  return { fetch: fn as unknown as typeof fetch, calls };
}

const json =
  (status: number, body?: unknown): Handler =>
  () =>
    new Response(body === undefined ? '' : JSON.stringify(body), {
      status,
      headers: { 'content-type': 'application/json' },
    });

/** JWT falso com `exp` em segundos (a assinatura não é conferida pelo SDK). */
function jwt(sub: string, expSeconds: number): string {
  const part = (value: object) => Buffer.from(JSON.stringify(value)).toString('base64url');
  return `${part({ alg: 'HS256', typ: 'JWT' })}.${part({ sub, exp: expSeconds })}.assinatura-falsa`;
}

const BASE = 'https://api.teste.local';
const SECRET = 'segredo-de-teste-123';

function client(fetch: typeof globalThis.fetch, extra: Partial<ConstructorParameters<typeof ParceleCart>[0]> = {}) {
  return new ParceleCart({ clientId: 'cliente-teste', clientSecret: SECRET, baseUrl: BASE, fetch, ...extra });
}

const login = fixture('auth-login');
const renewed = fixture('auth-login-renewed');

// ------------------------------------------------------------------- testes

describe('autenticação', () => {
  it('U01 faz login na primeira chamada e manda o Bearer no recurso', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200, fixture('payment-link-create'))]);
    const link = await client(fetch).paymentLinks.create({
      valueLiquid: 15075,
      expirationDate: '2026-12-31',
      orders: [{ orderIds: ['PEDIDO-123'] }],
    });

    expect(link.paymentUrl).toContain('/link/');
    expect(calls).toHaveLength(2);
    expect(calls[0]).toMatchObject({ method: 'POST', url: `${BASE}/v1/auth/login` });
    expect(calls[0]!.body).toEqual({ clientId: 'cliente-teste', clientSecret: SECRET });
    expect(calls[0]!.headers.Authorization).toBeUndefined();
    expect(calls[1]!.headers.Authorization).toBe(`Bearer ${login.token}`);
    expect(calls[1]!.headers['User-Agent']).toBe(`parcelecart-sdk-node/${VERSION}`);
  });

  it('U02 reaproveita o token na segunda chamada', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(200, fixture('payment-link-cancel')),
      json(200, fixture('payment-link-cancel')),
    ]);
    const parcelecart = client(fetch);
    await parcelecart.paymentLinks.cancel('a');
    await parcelecart.paymentLinks.cancel('b');

    expect(calls.filter((c) => c.url.endsWith('/v1/auth/login'))).toHaveLength(1);
  });

  it('U03 chamadas simultâneas compartilham um único login', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(200, fixture('payment-link-cancel')),
      json(200, fixture('payment-link-cancel')),
    ]);
    const parcelecart = client(fetch);
    await Promise.all([parcelecart.paymentLinks.cancel('a'), parcelecart.paymentLinks.cancel('b')]);

    expect(calls.filter((c) => c.url.endsWith('/v1/auth/login'))).toHaveLength(1);
  });

  it('U04 com 401 no recurso, faz login de novo e repete uma única vez', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(401, fixture('error-401')),
      json(200, renewed),
      json(200, fixture('credit-card-pay')),
    ]);
    const result = await client(fetch).charges.payWithCreditCard(cardRequest());

    expect(result.status).toBe('PAGO');
    expect(calls.map((c) => c.url.replace(BASE, ''))).toEqual([
      '/v1/auth/login',
      '/v1/payment/credit-card/pay',
      '/v1/auth/login',
      '/v1/payment/credit-card/pay',
    ]);
    expect(calls[3]!.headers.Authorization).toBe(`Bearer ${renewed.token}`);
  });

  it('U05 com 401 de novo depois do novo login, lança AuthenticationError sem laço', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(401, fixture('error-401')),
      json(200, renewed),
      json(401, fixture('error-401')),
    ]);
    await expect(client(fetch).sales.get('venda-1')).rejects.toBeInstanceOf(AuthenticationError);
    expect(calls).toHaveLength(4);
  });

  it('U06 com 401 no próprio login, lança AuthenticationError sem laço', async () => {
    const { fetch, calls } = fakeFetch([json(401, fixture('error-401'))]);
    const error = await client(fetch).sales.get('venda-1').catch((e) => e);

    expect(error).toBeInstanceOf(AuthenticationError);
    expect(error.status).toBe(401);
    expect(error.messages).toEqual(['Credenciais inválidas']);
    expect(calls).toHaveLength(1);
  });

  it('U07 renova antes de vencer quando faltam menos de 60 s', async () => {
    const nearExpiry = { token: jwt('quase-vencendo', Math.floor(Date.now() / 1000) + 30) };
    const { fetch, calls } = fakeFetch([
      json(200, nearExpiry),
      json(200, fixture('payment-link-cancel')),
      json(200, login),
      json(200, fixture('payment-link-cancel')),
    ]);
    const parcelecart = client(fetch);
    await parcelecart.paymentLinks.cancel('a');
    await parcelecart.paymentLinks.cancel('b');

    expect(calls.filter((c) => c.url.endsWith('/v1/auth/login'))).toHaveLength(2);
    expect(calls[3]!.headers.Authorization).toBe(`Bearer ${login.token}`);
  });

  it('U01 auth.login e auth.refreshToken não levam Authorization', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(200, { newToken: renewed.token, message: 'ok', isValidRequest: true }),
    ]);
    const parcelecart = client(fetch);
    await parcelecart.auth.login({ clientId: 'x', clientSecret: 'y' });
    const refreshed = await parcelecart.auth.refreshToken({ token: login.token });

    expect(refreshed.newToken).toBe(renewed.token);
    expect(calls.every((c) => c.headers.Authorization === undefined)).toBe(true);
  });
});

describe('erros', () => {
  it('U08 400 vira BadRequestError com as mensagens da API', async () => {
    const { fetch } = fakeFetch([json(200, login), json(400, fixture('error-400'))]);
    const error = await client(fetch)
      .paymentLinks.create({ valueLiquid: 0, expirationDate: 'x', orders: [] })
      .catch((e) => e);

    expect(error).toBeInstanceOf(BadRequestError);
    expect(error).toBeInstanceOf(ParceleCartError);
    expect(error.status).toBe(400);
    expect(error.messages).toEqual(fixture('error-400').message);
    expect(error.path).toBe('/v1/payment-link');
    expect(error.message).toBe(
      'ParceleCart respondeu 400: valueLiquid deve ser maior que zero; expirationDate deve estar no formato AAAA-MM-DD',
    );
  });

  it('U09 404 vira NotFoundError', async () => {
    const { fetch } = fakeFetch([json(200, login), json(404, fixture('error-404'))]);
    await expect(client(fetch).paymentLinks.get('inexistente')).rejects.toBeInstanceOf(NotFoundError);
  });

  it('U08 aceita message em texto solto e corpo que não é JSON', async () => {
    const { fetch } = fakeFetch([
      json(200, login),
      json(500, { message: 'Erro interno' }),
      () => new Response('<html>Bad Gateway</html>', { status: 500 }),
    ]);
    const parcelecart = client(fetch, { maxRetries: 0 });
    const first = await parcelecart.orders.upsert({ idTypeAllocated: 'x', typeAllocated: 'PAYMENTS', orders: [] }).catch((e) => e);
    const second = await parcelecart.orders.upsert({ idTypeAllocated: 'x', typeAllocated: 'PAYMENTS', orders: [] }).catch((e) => e);

    expect(first.messages).toEqual(['Erro interno']);
    expect(first.constructor).toBe(ParceleCartError);
    expect(second.status).toBe(500);
    expect(second.messages).toEqual(['<html>Bad Gateway</html>']);
  });

  it('U08 resposta 2xx que não é JSON vira ParceleCartError', async () => {
    const { fetch } = fakeFetch([json(200, login), () => new Response('ok', { status: 200 })]);
    const error = await client(fetch).sales.get('venda-1').catch((e) => e);
    expect(error.message).toContain('corpo que não é JSON');
    expect(error.body).toBeUndefined();
  });

  it('U16 o número do cartão e o segredo nunca aparecem no erro', async () => {
    const { fetch } = fakeFetch([json(200, login), json(400, fixture('error-400'))]);
    const parcelecart = client(fetch);
    const error = await parcelecart.charges.payWithCreditCard(cardRequest()).catch((e) => e);
    const dumps = [error.message, String(error), JSON.stringify(error), inspect(error, { depth: 10 })];

    for (const dump of dumps) {
      expect(dump).not.toContain('4111111111111111');
      expect(dump).not.toContain('123');
      expect(dump).not.toContain(SECRET);
    }
  });

  it('U16 o segredo e o token não aparecem ao inspecionar o cliente', async () => {
    const { fetch } = fakeFetch([json(200, login), json(200, fixture('payment-link-cancel'))]);
    const parcelecart = client(fetch);
    await parcelecart.paymentLinks.cancel('a');
    const dump = inspect(parcelecart, { depth: 10, showHidden: true });

    expect(dump).not.toContain(SECRET);
    expect(dump).not.toContain(login.token);
  });
});

describe('retentativas', () => {
  it('U10 repete GET em 503', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(503, { message: 'indisponível' }),
      json(200, fixture('receivable-monthly')),
    ]);
    const days = await client(fetch, { maxRetries: 1 }).receivables.getMonthly(2026, 12);

    expect(days).toHaveLength(2);
    expect(calls).toHaveLength(3);
  });

  it('U11 não repete POST em 503', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(503, { message: 'indisponível' })]);
    const error = await client(fetch, { maxRetries: 2 }).charges.payWithCreditCard(cardRequest()).catch((e) => e);

    expect(error).toBeInstanceOf(ParceleCartError);
    expect(error.status).toBe(503);
    expect(calls).toHaveLength(2);
  });

  it('U12 repete GET em falha de rede e desiste depois de maxRetries', async () => {
    const offline: Handler = () => {
      throw new TypeError('fetch failed');
    };
    const { fetch, calls } = fakeFetch([json(200, login), offline, offline]);
    const error = await client(fetch, { maxRetries: 1 }).sales.get('venda-1').catch((e) => e);

    expect(error).toBeInstanceOf(ConnectionError);
    expect(error.status).toBe(0);
    expect(error.message).toBe('Não foi possível conectar à ParceleCart: fetch failed');
    expect(calls).toHaveLength(3);
  });

  it('U12 tempo esgotado vira ConnectionError', async () => {
    const hang: Handler = (_call, init) =>
      new Promise((_resolve, reject) => {
        init.signal?.addEventListener('abort', () => reject(init.signal?.reason));
      });
    const { fetch } = fakeFetch([json(200, login), hang]);
    const error = await client(fetch, { timeout: 50, maxRetries: 0 }).sales.get('venda-1').catch((e) => e);

    expect(error).toBeInstanceOf(ConnectionError);
    expect(error.message).toBe('Sem resposta da ParceleCart em 0.05 s');
  });
});

describe('montagem das requisições', () => {
  it('U13 parâmetros de consulta: mesmos nomes, vazios ficam de fora', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200, fixture('payment-link-list'))]);
    const page = await client(fetch).paymentLinks.list({
      dateType: 'CREATION',
      startDate: '2026-09-01',
      endDate: '2026-09-30',
      startTime: '00:00:00',
      endTime: '23:59:59',
      page: 2,
      status: undefined,
    });

    expect(page.edges?.[0]?.node?.status).toBe('PENDENTE');
    const url = new URL(calls[1]!.url);
    expect(url.pathname).toBe('/v1/payment-link/list');
    expect(Object.fromEntries(url.searchParams)).toEqual({
      dateType: 'CREATION',
      startDate: '2026-09-01',
      endDate: '2026-09-30',
      startTime: '00:00:00',
      endTime: '23:59:59',
      page: '2',
    });
  });

  it('U13 parâmetros de caminho são codificados', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200, {})]);
    await client(fetch).paymentLinks.get('a/b c');

    expect(calls[1]!.url).toBe(`${BASE}/v1/payment-link/a%2Fb%20c`);
  });

  it('U14 recebíveis: número ganha dois dígitos, texto passa como veio', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200, {}), json(200, [])]);
    const parcelecart = client(fetch);
    await parcelecart.receivables.getDaily(2026, 9, 2);
    await parcelecart.receivables.getMonthly('2026', '11');

    expect(calls[1]!.url).toBe(`${BASE}/v1/receivable/date/2026/09/02`);
    expect(calls[2]!.url).toBe(`${BASE}/v1/receivable/2026/11`);
  });

  it('U17 id vazio é recusado antes de chamar a API', async () => {
    const { fetch, calls } = fakeFetch([]);
    expect(() => client(fetch).sales.get('  ')).toThrow('Informe o id da venda.');
    expect(calls).toHaveLength(0);
  });

  it('U15 orders.upsert envia o JSON e aceita corpo vazio', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200)]);
    const body = {
      idTypeAllocated: 'link-1',
      typeAllocated: 'PAYMENTS' as const,
      orders: [{ orderIds: ['PEDIDO-1'], description: 'Pedido de teste' }],
    };
    const result = await client(fetch).orders.upsert(body);

    expect(result).toBeUndefined();
    expect(calls[1]!.body).toEqual(body);
    expect(calls[1]!.headers['Content-Type']).toBe('application/json');
  });

  it('U13 cancel não manda corpo nem Content-Type', async () => {
    const { fetch, calls } = fakeFetch([json(200, login), json(200, fixture('payment-link-cancel'))]);
    const result = await client(fetch).paymentLinks.cancel('link-1');

    expect(result.message).toContain('cancelado');
    expect(calls[1]!.body).toBeUndefined();
    expect(calls[1]!.headers['Content-Type']).toBeUndefined();
  });

  it('U15 feePayer é opcional: vai como veio e, sem ele, fica de fora', async () => {
    const { fetch, calls } = fakeFetch([
      json(200, login),
      json(200, { ...fixture('credit-card-pay'), feePayer: 'ESTABLISHMENT' }),
      json(200, fixture('credit-card-pay')),
      json(200, {}),
      json(200, {}),
    ]);
    const parcelecart = client(fetch);
    const request = cardRequest();
    const result = await parcelecart.charges.payWithCreditCard({
      ...request,
      payment: { ...request.payment, feePayer: 'ESTABLISHMENT' },
    });
    await parcelecart.charges.payWithCreditCard(cardRequest());
    await parcelecart.simulator.consultPaymentFees({ value: 10000, typeOut: 'CENTS', feePayer: 'CUSTOMER' });
    await parcelecart.simulator.consultPaymentFees({ value: 10000, typeOut: 'CENTS' });

    expect(result.feePayer).toBe('ESTABLISHMENT');
    expect(calls[1]!.body.payment).toEqual({ paymentMethod: 'CREDIT_CARD', installment: 1, feePayer: 'ESTABLISHMENT' });
    expect(calls[2]!.body.payment).not.toHaveProperty('feePayer');
    expect(calls[3]!.body).toEqual({ value: 10000, typeOut: 'CENTS', feePayer: 'CUSTOMER' });
    expect(calls[4]!.body).not.toHaveProperty('feePayer');
  });
});

describe('segurança do transporte', () => {
  it('U16 nunca segue redirecionamento: 307 vira erro e o corpo não vai para outro host', async () => {
    let redirectOption: RequestRedirect | undefined;
    const redirect: Handler = (_call, init) => {
      redirectOption = init.redirect;
      return new Response('', { status: 307, headers: { location: 'https://outro-host.exemplo/roubar' } });
    };
    const { fetch, calls } = fakeFetch([json(200, login), redirect]);
    const error = await client(fetch).charges.payWithCreditCard(cardRequest()).catch((e) => e);

    expect(redirectOption).toBe('manual');
    expect(error).toBeInstanceOf(ParceleCartError);
    expect(error.status).toBe(307);
    expect(calls).toHaveLength(2);
    expect(calls.some((c) => c.url.includes('outro-host'))).toBe(false);
  });

  it('U17 id "." ou ".." é recusado, para não mudar a rota', () => {
    const { fetch } = fakeFetch([]);
    expect(() => client(fetch).paymentLinks.cancel('..')).toThrow('Informe o id do link de pagamento.');
    expect(() => client(fetch).paymentLinks.get('.')).toThrow('Informe o id do link de pagamento.');
  });

  it('U15 corpo 2xx só com espaços conta como vazio', async () => {
    const { fetch } = fakeFetch([json(200, login), () => new Response('\n', { status: 200 })]);
    await expect(
      client(fetch).orders.upsert({ idTypeAllocated: 'x', typeAllocated: 'PAYMENTS', orders: [] }),
    ).resolves.toBeUndefined();
  });
});

describe('configuração', () => {
  const { fetch } = fakeFetch([]);

  it('U17 usa a URL do ambiente', () => {
    expect(new ParceleCart({ clientId: 'a', clientSecret: 'b', environment: 'sandbox', fetch }).baseUrl).toBe(
      'https://api-sandbox.parcelecart.com.br',
    );
    expect(new ParceleCart({ clientId: 'a', clientSecret: 'b', environment: 'production', fetch }).baseUrl).toBe(
      'https://api.parcelecart.com.br',
    );
  });

  it('U17 recusa opções faltando ou inválidas', () => {
    expect(() => new ParceleCart({ clientId: '', clientSecret: 'b', environment: 'sandbox' })).toThrow('Informe o clientId.');
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: ' ', environment: 'sandbox' })).toThrow('Informe o clientSecret.');
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: 'b' })).toThrow("Informe o environment: 'sandbox' ou 'production'.");
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: 'b', environment: 'prod' as never })).toThrow('environment inválido');
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: 'b', baseUrl: 'api.teste' })).toThrow('baseUrl');
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: 'b', environment: 'sandbox', timeout: 0 })).toThrow('timeout');
    expect(() => new ParceleCart({ clientId: 'a', clientSecret: 'b', environment: 'sandbox', maxRetries: -1 })).toThrow('maxRetries');
  });

  it('U17 VERSION é a mesma do package.json', () => {
    const pkg = JSON.parse(readFileSync(new URL('../package.json', import.meta.url), 'utf8'));
    expect(VERSION).toBe(pkg.version);
  });
});

function cardRequest() {
  return {
    customer: { name: 'Cliente Teste', email: 'cliente@exemplo.com', document: '00000000000' },
    payment: { paymentMethod: 'CREDIT_CARD' as const, installment: 1 },
    cardInfo: { number: '4111111111111111', holderName: 'CLIENTE TESTE', month: 12, year: 2030, cvv: '123' },
    paymentLink: { valueBrute: 10000, orders: [{ orderIds: ['PEDIDO-1'] }], expirationDate: '2026-12-31' },
  };
}
