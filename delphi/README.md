# ParceleCart SDK para Delphi

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em Delphi: links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos,
vendas, recebíveis e simulador de taxas.

- Um só código do **Delphi 7 ao Delphi 12**.
- Sem DLL e sem biblioteca de terceiros: HTTPS pelo WinHTTP do próprio Windows.
- Login e renovação do token automáticos.
- Respostas em `record`: nada para liberar, nada de vazamento de memória.
- Erros com classe própria (`EParceleCartBadRequest`, `EParceleCartAuthentication`…).

## Sumário

1. [Requisitos](#1-requisitos)
2. [Instalação](#2-instalação)
3. [Primeiros passos](#3-primeiros-passos)
4. [Configuração](#4-configuração)
5. [Exemplos por recurso](#5-exemplos-por-recurso)
6. [Modelos](#6-modelos)
7. [Erros](#7-erros)
8. [Valores, datas e status](#8-valores-datas-e-status)
9. [Segurança](#9-segurança)
10. [Para quem mantém o SDK](#10-para-quem-mantém-o-sdk)

---

## 1. Requisitos

- **Delphi 7 ou mais novo**: 7, 2007, 2009 a XE8, 10 Seattle a 12 Athens.
  Win32 e Win64.
- **Windows com TLS 1.2** no WinHTTP: Windows 8.1, 10, 11 e Server 2012 R2 ou
  mais novo já vêm prontos. **Windows 7** precisa da atualização
  [KB3140245](https://support.microsoft.com/kb/3140245) (veja
  [Não conecta?](#não-conecta)).
- Nenhuma DLL extra (nada de OpenSSL).
- Credenciais de integrador da ParceleCart: `ClientId` e `ClientSecret`.
- Uso **só no servidor** ou em sistema interno da sua empresa. O SDK manda o seu
  segredo e, na cobrança de cartão, os dados do cartão: nunca distribua o
  segredo dentro de um programa instalado na máquina do cliente final.

## 2. Instalação

### Com o Boss (Delphi XE ou mais novo)

```bash
boss install github.com/parcele-cart/sdk
```

O Boss lê o `boss.json` da raiz do repositório e coloca `delphi/src` no
caminho de busca do projeto.

### Manual (funciona em todas as versões, inclusive Delphi 7)

1. Baixe o
   [`parcelecart-sdk-delphi-0.1.0.zip`](https://github.com/parcele-cart/sdk/releases/download/delphi-v0.1.0/parcelecart-sdk-delphi-0.1.0.zip)
   e descompacte numa pasta (por exemplo `C:\Componentes\ParceleCart`). O `.zip`
   traz só as units de `delphi\src`.
2. Aponte o Delphi para essa pasta:
   - **Delphi 2009 ou mais novo:** *Tools > Options > Language > Delphi >
     Library > Library Path* (ou só no projeto: *Project > Options > Delphi
     Compiler > Search path*).
   - **Delphi 7 e 2007:** *Tools > Environment Options > Library > Library
     path* (ou *Project > Options > Directories/Conditionals > Search path*).
3. No seu código, use as units:

```pascal
uses
  ParceleCart.Client,   // TParceleCartClient e opções
  ParceleCart.Models,   // records de envio e de resposta
  ParceleCart.Errors,   // exceções
  ParceleCart.Text;     // ParceleCartStrings, ParceleCartCurrencyToText
```

As outras units (`ParceleCart.Json`, `ParceleCart.Http`, `ParceleCart.WinHttp`,
`ParceleCart.Resources`) entram sozinhas.

> No Delphi XE2 ou mais novo, se aparecer *File not found: SysUtils.dcu*,
> confira em *Project > Options > Delphi Compiler > Unit scope names* se há
> `System;Winapi;System.Win`. O SDK usa os nomes curtos (`SysUtils`, `Windows`)
> para compilar também no Delphi 7.

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bat
setx PARCELECART_CLIENT_ID seu-client-id
setx PARCELECART_CLIENT_SECRET seu-client-secret
```

**Passo 2.** Crie o cliente uma vez e reaproveite em toda a aplicação:

```pascal
var
  Api: TParceleCartClient;

procedure IniciarParceleCart;
begin
  Api := TParceleCartClient.Create(ParceleCartOptions(
    GetEnvironmentVariable('PARCELECART_CLIENT_ID'),
    GetEnvironmentVariable('PARCELECART_CLIENT_SECRET'),
    peSandbox)); // troque para peProduction quando for ao ar
end;

procedure EncerrarParceleCart;
begin
  Api.Free;
end;
```

> `GetEnvironmentVariable` com um parâmetro existe na `SysUtils` das versões
> novas. No Delphi 7, use a da unit `Windows` ou leia de um arquivo de
> configuração protegido.

**Passo 3.** Crie seu primeiro link de pagamento:

```pascal
var
  Req: TPaymentLinkRequest;
  Link: TPaymentLink;
begin
  Req := NewPaymentLinkRequest;          // sempre comece com NewXxx
  Req.valueLiquid := 15075;              // R$ 150,75 em centavos
  Req.expirationDate := '2026-12-31';
  SetLength(Req.orders, 1);
  Req.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123']);

  Link := Api.PaymentLinks.CreateLink(Req);

  ShowMessage(Link.paymentUrl);          // envie esta URL para o seu cliente pagar
end;
```

Pronto. O login aconteceu sozinho na primeira chamada, e o token é renovado
quando precisa. `Link` é um `record`: não precisa liberar nada.

> O método se chama `CreateLink` (e não `Create`) porque `Create` é o nome do
> construtor no Delphi.

### Onde vai o token?

Você **não passa o token** em nenhum método. O cliente cuida disso:

1. Na primeira chamada, faz `POST /v1/auth/login` com o seu `ClientId` e
   `ClientSecret` e guarda o token em memória.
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
Por isso, crie o cliente **uma vez** e use em toda a aplicação. O cliente pode
ser usado por várias threads ao mesmo tempo (um login por vez).

Se quiser controlar o token por conta própria, `Api.Auth.Login(...)` e
`Api.Auth.RefreshToken(...)` também estão disponíveis.

## 4. Configuração

Crie as opções com `ParceleCartOptions(ClientId, ClientSecret, Ambiente)` (ou
`NewParceleCartOptions`) e ajuste o que precisar antes de criar o cliente:

```pascal
var
  Options: TParceleCartOptions;
begin
  Options := ParceleCartOptions(ClientId, ClientSecret, peSandbox);
  Options.TimeoutMs := 10000;
  Options.MaxRetries := 1;
  Api := TParceleCartClient.Create(Options);
end;
```

| Campo | Obrigatório | Padrão | O que faz |
|---|---|---|---|
| `ClientId` | sim | | Credencial do integrador |
| `ClientSecret` | sim | | Segredo do integrador |
| `Environment` | sim* | | `peSandbox` ou `peProduction` |
| `BaseUrl` | não | | Outro endereço da API (*substitui o `Environment`) |
| `TimeoutMs` | não | `30000` | Tempo máximo de cada chamada **inteira** (conexão, envio e leitura da resposta), em milissegundos |
| `MaxRetries` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 (de 0 a 10) |
| `Transport` | não | WinHTTP | Outro cliente HTTP (implemente `IParceleCartTransport`), por exemplo em testes |
| `Runtime` | não | relógio do Windows | Relógio e espera; só para testes |

| Ambiente | Endereço |
|---|---|
| `peSandbox` | `https://api-sandbox.parcelecart.com.br` |
| `peProduction` | `https://api.parcelecart.com.br` |

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes.

O SDK **nunca segue redirecionamento**: uma resposta 3xx vira `EParceleCart`
com o status (301, 302, 307, 308). Seguir reenviaria o corpo (dados do cartão,
segredo) e o token para outro endereço. Se aparecer um 3xx, confira o
`BaseUrl` (por exemplo, `http://` no lugar de `https://`).

Opção faltando ou inválida gera `EParceleCartArgument` na criação do cliente,
antes de qualquer chamada à API.

> **Sempre** crie as opções e os registros com `ParceleCartOptions`/`NewXxx`.
> Variável local de `record` não é zerada pelo Delphi: sem isso, um número ou
> uma flag pode vir com lixo de memória.

### Não conecta?

O SDK usa o WinHTTP do Windows (objeto COM `WinHttp.WinHttpRequest.5.1`) e pede
TLS 1.2 ou 1.3 (em Windows mais antigo, que não aceita esse pedido, TLS 1.0 a 1.2). O erro chega como `EParceleCartConnection` com a mensagem do Windows.

- **Windows 7 / Server 2008 R2:** instale a
  [KB3140245](https://support.microsoft.com/kb/3140245) e ative TLS 1.1/1.2
  como padrão do WinHTTP (a página da Microsoft tem o "Easy fix" que grava a
  chave `DefaultSecureProtocols` no registro). Sem isso, a conexão falha com
  erro de segurança (12175).
- **Proxy:** o WinHTTP usa a configuração de `netsh winhttp show proxy`, não a
  do navegador. Para copiar a do navegador: `netsh winhttp import proxy source=ie`.
- **Firewall/antivírus:** libere a saída HTTPS (porta 443) para
  `api.parcelecart.com.br` e `api-sandbox.parcelecart.com.br`.
- **Threads:** o SDK chama `CoInitialize`/`CoUninitialize` sozinho a cada
  chamada; funciona na thread principal, em serviço e em threads próprias.

## 5. Exemplos por recurso

| Recurso | Métodos |
|---|---|
| `PaymentLinks` | [`CreateLink`](#links-de-pagamento), [`List`](#links-de-pagamento), [`Get`](#links-de-pagamento), [`GetReceiptPdf`](#links-de-pagamento), [`Cancel`](#links-de-pagamento) |
| `Charges` | [`GeneratePixQrCode`](#cobranças), [`PayWithCreditCard`](#cobranças), [`CreateBoletoPix`](#cobranças) |
| `Orders` | [`Upsert`](#pedidos-vendas-recebíveis-e-simulador) |
| `Sales` | [`List`](#pedidos-vendas-recebíveis-e-simulador), [`Get`](#pedidos-vendas-recebíveis-e-simulador) |
| `Receivables` | [`GetDaily`](#pedidos-vendas-recebíveis-e-simulador), [`GetMonthly`](#pedidos-vendas-recebíveis-e-simulador) |
| `Simulator` | [`ConsultPaymentFees`](#pedidos-vendas-recebíveis-e-simulador) |
| `Auth` | `Login`, `RefreshToken` (opcional: o cliente já cuida do token) |

Os exemplos abaixo usam `Api` como o cliente criado no passo 2.

### Links de pagamento

```pascal
var
  Req: TPaymentLinkRequest;
  Link: TPaymentLink;
  Detail: TPaymentLinkDetail;
  Params: TListPaymentLinksParams;
  Page: TPaymentLinkListResponse;
  Receipt: TReceiptPdf;
  I: Integer;
begin
  // Criar, liberando só Pix e cartão no checkout
  Req := NewPaymentLinkRequest;
  Req.valueLiquid := 10000; // R$ 100,00
  Req.expirationDate := '2026-12-31';
  SetLength(Req.orders, 1);
  Req.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123']);
  Req.orders[0].description := 'Assinatura de dezembro';
  Req.availableLinkMethods := ParceleCartStrings([LinkMethod_PIX_QR_CODE, LinkMethod_CARD]);
  Req.urlRedirect := 'https://sualoja.com.br/obrigado';
  Req.notifications.email.to_ := ParceleCartStrings(['cliente@exemplo.com']);
  Link := Api.PaymentLinks.CreateLink(Req);

  // Consultar (com pedidos e tentativas de pagamento)
  Detail := Api.PaymentLinks.Get(Link.id);
  WriteLn(Detail.status); // 'PENDENTE', 'PAGO', 'CANCELADO'...

  // Listar os criados em setembro, mais novos primeiro
  Params := NewListPaymentLinksParams;
  Params.dateType := DateType_CREATION;
  Params.startDate := '2026-09-01';
  Params.endDate := '2026-09-30';
  Params.startTime := '00:00:00';
  Params.endTime := '23:59:59';
  Params.orderField := ListPaymentLinksParamsOrderField_createdAt;
  Params.orderOrientation := OrderOrientation_DESC;
  Params.HasPage := True;
  Params.page := 1;
  Params.HasLimit := True;
  Params.limit := 20;
  Page := Api.PaymentLinks.List(Params);
  for I := 0 to High(Page.edges) do
    WriteLn(Page.edges[I].node.id, ' ', Page.edges[I].node.status);
  WriteLn(Page.pageInfo.hasNextPage);

  // Comprovante de um link pago
  Receipt := Api.PaymentLinks.GetReceiptPdf(Link.id);
  WriteLn(Receipt.urlPdf);

  // Cancelar um link pendente
  Api.PaymentLinks.Cancel(Link.id);
end;
```

### Cobranças

```pascal
var
  PixReq: TPixQrCodeRequest;
  Pix: TPixQrCodeResult;
  CardReq: TCreditCardChargeRequest;
  Charge: TCreditCardChargeResult;
  BolepixReq: TBoletoPixRequest;
  Bolepix: TBolepixResult;
begin
  // Pix QR Code: cria o link e devolve o copia e cola
  PixReq := NewPixQrCodeRequest;
  PixReq.paymentLink.expirationDate := '2026-12-31';
  PixReq.paymentLink.valueLiquid := 5000;
  SetLength(PixReq.paymentLink.orders, 1);
  PixReq.paymentLink.orders[0].orderIds := ParceleCartStrings(['PEDIDO-124']);
  Pix := Api.Charges.GeneratePixQrCode(PixReq);
  WriteLn(Pix.pixQrCode.emv);           // código copia e cola
  WriteLn(Pix.pixQrCode.qrcode.base64); // imagem do QR Code

  // Cartão de crédito: cria o link e cobra numa chamada só
  CardReq := NewCreditCardChargeRequest;
  CardReq.customer.name := 'Maria Silva';
  CardReq.customer.email := 'maria@exemplo.com';
  CardReq.customer.document := '12345678909';
  CardReq.payment.installment := 3;
  CardReq.cardInfo.number := '4761120000000148';
  CardReq.cardInfo.holderName := 'MARIA SILVA';
  CardReq.cardInfo.month := 12;
  CardReq.cardInfo.year := 2034;
  CardReq.cardInfo.cvv := '111';
  CardReq.paymentLink.valueBrute := 30000;
  CardReq.paymentLink.expirationDate := '2026-12-31';
  SetLength(CardReq.paymentLink.orders, 1);
  CardReq.paymentLink.orders[0].orderIds := ParceleCartStrings(['PEDIDO-125']);
  Charge := Api.Charges.PayWithCreditCard(CardReq);
  if Charge.status = CreditCardChargeResultStatus_PAGO then
    WriteLn('Aprovado')
  else
    WriteLn(Charge.message); // motivo, em texto amigável

  // Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
  BolepixReq := NewBoletoPixRequest;
  BolepixReq.customer.name := 'Maria Silva';
  BolepixReq.customer.email := 'maria@exemplo.com';
  BolepixReq.customer.document := '12345678909';
  BolepixReq.payment.dueDate := '2026-12-20';
  BolepixReq.payment.valueLiquid := 25000;
  SetLength(BolepixReq.payment.orders, 1);
  BolepixReq.payment.orders[0].orderIds := ParceleCartStrings(['PEDIDO-126']);
  // showPixOnPDF e showDocument já vêm True do NewBoletoPixRequest
  BolepixReq.payment.showImagesBase64 := False; // o padrão é True
  Bolepix := Api.Charges.CreateBoletoPix(BolepixReq);
  WriteLn(Bolepix.paymentLink.chargeDocument.urlPdf);
end;
```

### Pedidos, vendas, recebíveis e simulador

```pascal
var
  OrderReq: TOrderUpsertRequest;
  SalesParams: TListSalesParams;
  Sales: TSaleListResponse;
  Sale: TSaleDetail;
  Month: TReceivableMonthly;
  Day: TReceivableDaily;
  FeeReq: TFeeSimulationRequest;
  Fees: TFeeSimulationResult;
  I: Integer;
begin
  // Associar pedidos a um link (PAYMENTS) ou a uma venda (SALES)
  OrderReq := NewOrderUpsertRequest;
  OrderReq.idTypeAllocated := Link.id;
  OrderReq.typeAllocated := TypeAllocated_PAYMENTS;
  SetLength(OrderReq.orders, 1);
  OrderReq.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123', 'PEDIDO-123-B']);
  Api.Orders.Upsert(OrderReq);

  // Vendas de um período e o detalhe de uma venda
  SalesParams := NewListSalesParams;
  SalesParams.startDate := '2026-09-01';
  SalesParams.endDate := '2026-09-30';
  SalesParams.startTime := '00:00:00';
  SalesParams.endTime := '23:59:59';
  SalesParams.status := SaleStatus_CONFIRMADA;
  Sales := Api.Sales.List(SalesParams);
  if Length(Sales.edges) > 0 then
    Sale := Api.Sales.Get(Sales.edges[0].node.id);

  // Recebíveis: aceita número ou texto (9 vira "09")
  Month := Api.Receivables.GetMonthly(2026, 9);
  Day := Api.Receivables.GetDaily(2026, 9, 2);

  // Simulador: condições para R$ 100,00
  FeeReq := NewFeeSimulationRequest;
  FeeReq.HasValue := True;
  FeeReq.value := 10000;
  FeeReq.typeOut := TypeOut_CENTS;
  Fees := Api.Simulator.ConsultPaymentFees(FeeReq);
  for I := 0 to High(Fees.CREDIT_CARD) do
    WriteLn(Fees.CREDIT_CARD[I].installment, 'x de ',
      ParceleCartCurrencyToText(Fees.CREDIT_CARD[I].installment_amount));
end;
```

## 6. Modelos

Tudo o que você envia e recebe é um `record` da unit `ParceleCart.Models`,
gerado a partir da documentação da API. Records não têm métodos (assim
compilam no Delphi 7) e não precisam ser liberados.

| Regra | Exemplo |
|---|---|
| Nome do tipo: `T` + nome da documentação | `TPaymentLinkRequest`, `TPaymentLink`, `TSaleDetail` |
| Objeto dentro de objeto: `T<Pai><Campo>` | `TCreditCardChargeRequestPayment`, `TPixQrCodeResultPixQrCode` |
| Campos com o **mesmo nome da API** | `valueLiquid`, `expirationDate`, `idPaymentLink` |
| Palavra reservada do Delphi ganha `_` no fim | `type` → `type_`, `to` → `to_` (no JSON continua `type` e `to`) |
| Comece sempre com `NewXxx` | `Req := NewPaymentLinkRequest;` |
| `NewXxx` já traz os **padrões da API** de campos obrigatórios booleanos e de texto | `NewBoletoPixRequest`: `showPixOnPDF`, `showDocument` e `showImagesBase64` = `True`; `NewCreditCardChargeRequest`: `paymentMethod` = `CREDIT_CARD` |
| Padrão **numérico** não é aplicado | `installment` (padrão 18 na API) começa em 0: informe as parcelas |
| Lista de textos | `TParceleCartStringArray`; monte com `ParceleCartStrings(['A', 'B'])` |
| Lista de objetos | `T<Item>Array` (`TOrderInputArray`); monte com `SetLength` e preencha por índice |
| Número ou booleano **opcional** tem flag `HasXxx` | `FeeReq.HasValue := True; FeeReq.value := 10000;` |
| Número ou booleano **obrigatório** não tem flag | sempre vai no JSON (`valueLiquid`, `showPixOnPDF`) |
| Valores fixos (enums) são constantes de texto | `PaymentLinkStatus_PAGO`, `LinkMethod_CARD`, `Brand_ELO_DEBITO` |

Na resposta, `HasXxx = False` quer dizer que o campo não veio (ou veio nulo).
Texto que não veio fica vazio (`''`). A leitura não aplica padrões: vale só o
que a API devolveu.

Campo opcional com padrão na API (por exemplo, `orderField` = `createdAt` na
listagem) não é preenchido pelo `NewXxx`: se você não informar, ele não vai na
requisição e a própria API aplica o padrão. Item de lista criado com
`SetLength` começa zerado; se o item tiver padrões, preencha com `NewXxx`
(`Req.orders[0] := NewOrderInput;`).

Na hora de enviar, **não vão no JSON**: texto vazio, lista vazia, objeto sem
nenhum campo preenchido e campo opcional com `HasXxx = False`.

Os status e outros valores fixos são `string`, não enumeração do Delphi: se a
API passar a devolver um valor novo, o seu programa continua funcionando e
recebe o texto como veio.

```pascal
if Link.status = PaymentLinkStatus_PAGO then
  LiberarPedido;
```

Records úteis: `TPaymentLinkRequest`, `TPaymentLink`, `TPaymentLinkDetail`,
`TListPaymentLinksParams`, `TCreditCardChargeRequest`, `TCreditCardChargeResult`,
`TPixQrCodeRequest`, `TPixQrCodeResult`, `TBoletoPixRequest`, `TBolepixResult`,
`TOrderUpsertRequest`, `TListSalesParams`, `TSaleDetail`, `TReceivableDaily`,
`TReceivableMonthly`, `TFeeSimulationResult`.

## 7. Erros

Resposta da API fora de 2xx vira uma exceção com classe própria. Todas herdam
de `EParceleCart` (unit `ParceleCart.Errors`).

| Classe | Quando | `Status` |
|---|---|---|
| `EParceleCartBadRequest` | Dados recusados pela API | 400 |
| `EParceleCartAuthentication` | Credenciais inválidas | 401 |
| `EParceleCartNotFound` | Recurso não existe | 404 |
| `EParceleCartConnection` | Sem resposta: rede, TLS ou tempo esgotado | 0 |
| `EParceleCart` | Qualquer outro status | o da resposta |

Toda `EParceleCart` traz `Status`, `Messages` (lista de mensagens da API),
`ApiPath` (rota informada pela API) e `ResponseBody` (corpo da resposta). A
mensagem segue o formato `ParceleCart respondeu 400: <mensagens separadas por "; ">`.

```pascal
try
  Link := Api.PaymentLinks.CreateLink(Req);
except
  on E: EParceleCartBadRequest do
    ShowMessage('Corrija os dados: ' + ParceleCartJoin(E.Messages, '; '));
  on E: EParceleCartAuthentication do
    ShowMessage('Confira o ClientId e o ClientSecret');
  on E: EParceleCartConnection do
    ShowMessage('Sem resposta da ParceleCart; tente de novo mais tarde');
  on E: EParceleCart do
    ShowMessage(IntToStr(E.Status) + ' ' + E.Message);
end;
```

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `status` e `message`. Erro só quando a API não aceitou o pedido.

`EParceleCartArgument` (fora da hierarquia acima) avisa de opção ou parâmetro
inválido antes de chamar a API, por exemplo `Informe o id da venda.`.

Os erros nunca trazem o token, o `ClientSecret` nem os dados do cartão.

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo. Por exemplo, `TPaymentLink.valueLiquid` volta **em reais** |
| Tipo dos valores | `Currency` (exato, sem erro de arredondamento); inteiros em `Integer` |
| Separador decimal | O SDK sempre usa ponto no JSON, mesmo com o Windows em português (vírgula). Para mostrar, use `ParceleCartCurrencyToText` ou `FormatFloat` |
| Datas | Texto `AAAA-MM-DD` |
| Horas | Texto `HH:mm:ss` |
| Acentos | Enviados e recebidos em UTF-8. No Delphi 7/2007 (`string` ANSI), letras fora da página de código do Windows viram `?` |
| Status do link | `PENDENTE`, `PROCESSANDO`, `PAGO`, `EXPIRADO`, `CANCELADO`, `ESTORNADA` |
| Status da venda | `PENDENTE`, `CONFIRMADA`, `DESFEITA`, `NEGADA`, `ESTORNADA` |

## 9. Segurança

- Credenciais só em variável de ambiente, cofre de segredos ou arquivo de
  configuração com acesso restrito.
- Use o SDK no servidor ou em sistema interno. A cobrança de cartão recebe o
  número do cartão: não registre o corpo da requisição em log.
- O token fica só em memória, dentro do cliente.
- Redirecionamento nunca é seguido, e resposta 2xx que não é JSON vira erro
  sem o corpo (no login, ele poderia trazer o token).
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

```
delphi/
├── src/                       units do SDK (Library Path / Boss)
│   ├── ParceleCart.Client.pas     TParceleCartClient e opções
│   ├── ParceleCart.Resources.pas  um método por rota
│   ├── ParceleCart.Models.pas     GERADO a partir de ../openapi/openapi.json
│   ├── ParceleCart.Errors.pas     exceções
│   ├── ParceleCart.Http.pas       login, token, retentativas, IParceleCartTransport
│   ├── ParceleCart.WinHttp.pas    transporte padrão (WinHTTP via COM)
│   ├── ParceleCart.Json.pas       JSON próprio (adaptador usado pelos modelos)
│   └── ParceleCart.Text.pas       UTF-8, URL, números com ponto, Base64
├── tests/                     DUnit: U01–U17, UD01–UD03, UW01–UW03 (WinHTTP, opcional) e cenários E01–E18
├── samples/CriarLink.dpr      exemplo de console
├── scripts/generate-models.mjs  gerador dos modelos (Node, sem dependências)
└── VALIDAR.md                 roteiro para compilar e testar no Windows
```

```bash
node delphi/scripts/generate-models.mjs          # regenera ParceleCart.Models.pas
node delphi/scripts/generate-models.mjs --check  # só confere (é o que o CI roda)
```

- **Um só código do Delphi 7 ao 12:** sem generics, sem `record` com métodos,
  sem métodos anônimos, sem `for..in`, sem `strict private`, sem variável
  inline, sem `Exit(valor)`. Units com nome curto (`SysUtils`, `Windows`).
  Ramos `{$IFDEF UNICODE}` só na conversão de UTF-8 e no escape de JSON.
- **Fontes em ASCII puro e CRLF:** o Delphi 7 não lê UTF-8. Letra acentuada em
  texto vira `#nnn` (`'Informe o m'#234's'`); comentários sem acento. O CI
  recusa caractere fora do ASCII. O gerador já escreve assim.
- **JSON:** `ParceleCart.Models.pas` só chama funções de `ParceleCart.Json.pas`
  (`JsonPut*`, `JsonGet*`...). Para trocar a biblioteca de JSON, reimplemente
  essa unit com os mesmos nomes (a lista está em `ADAPTER`, no gerador).
- **HTTP:** tudo passa por `IParceleCartTransport`. Para outro cliente HTTP
  (Indy, Synapse, `THTTPClient`), implemente a interface e passe em
  `Options.Transport`.
- **Testes:** sem compilador no CI. Quem valida segue o [VALIDAR.md](VALIDAR.md).
  Cenários contra a API (E01–E18) estão em
  [`../scenarios/README.md`](../scenarios/README.md).
- **Versão:** `ParceleCartSdkVersion` em `ParceleCart.Http.pas` e `version` em
  `../boss.json` andam juntos (há teste). A tag `delphi-vX.Y.Z` (igual às duas)
  dispara o workflow `../.github/workflows/delphi-release.yml`, que confere os
  modelos e o ASCII e anexa o `parcelecart-sdk-delphi-X.Y.Z.zip` (units de
  `src/` e o `LICENSE`) a uma Release do GitHub. Valide antes no Windows
  ([VALIDAR.md](VALIDAR.md)): o CI não compila.
- **Boss:** lê as versões das **tags do Git** (SemVer, como `v0.1.0`); este
  repositório usa `<linguagem>-vX.Y.Z`, que o Boss não deve entender (não
  validado). Por isso a documentação só mostra `boss install` sem versão.
  Fixar versão pelo Boss exige outra estratégia de tags (por exemplo, reservar
  `vX.Y.Z` para o Delphi ou publicar o Delphi num repositório próprio).

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
