# ParceleCart SDK para .NET (C# e VB.NET)

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em .NET: links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos,
vendas, recebíveis e simulador de taxas.

- Login e renovação do token automáticos.
- Modelos completos do que você envia e do que recebe, com as descrições da
  documentação aparecendo no IntelliSense.
- Erros com classe própria (`BadRequestException`, `AuthenticationException`…).
- Todo método tem versão assíncrona (`CreateAsync`) e síncrona (`Create`), para
  código novo e para sistemas legados em WinForms ou VB.NET.
- Um pacote só para .NET Framework 4.6.1 ou mais novo e .NET 10. Única
  dependência: `Newtonsoft.Json`.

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

- **.NET Framework 4.6.1 ou mais novo** (recomendado 4.8), no Windows, ou
  **.NET 10**. Apps que ainda estão no .NET 8 ou 9 e outras plataformas
  compatíveis com .NET Standard 2.0 também funcionam.
- C# ou VB.NET (o mesmo pacote serve aos dois).

O NuGet escolhe sozinho a versão certa da biblioteca para o seu projeto:

| Seu projeto | Versão usada do pacote |
|---|---|
| .NET Framework 4.6.1 | `netstandard2.0` |
| .NET Framework 4.6.2 a 4.8.x | `net462` |
| .NET 10 ou mais novo | `net10.0` |
| .NET 8 e 9 | `net8.0` |
| .NET Core 2.0+, .NET 5 a 7, Mono | `netstandard2.0` |

- Credenciais de integrador da ParceleCart: `ClientId` e `ClientSecret`.
- Uso **no servidor ou no sistema interno da empresa** (por exemplo, o sistema
  do cartório no Windows). O SDK manda o seu segredo e, na cobrança de cartão,
  os dados do cartão: nunca embuta as credenciais num app instalado na máquina
  do cliente final.
- Acesso de saída por HTTPS com **TLS 1.2**. Veja
  [Não conecta?](#não-conecta-tls-12--net-framework-antigo) se o Windows for antigo.

## 2. Instalação

**Passo 1.** Baixe o
[`ParceleCart.Sdk.0.1.0.nupkg`](https://github.com/parcele-cart/sdk/releases/download/csharp-v0.1.0/ParceleCart.Sdk.0.1.0.nupkg)
e salve numa pasta `pacotes`, ao lado da sua solução (`.sln`).

**Passo 2.** Na mesma pasta da solução, crie o `nuget.config` (se já existir,
acrescente a fonte e o mapeamento nele):

```xml
<?xml version="1.0" encoding="utf-8"?>
<configuration>
  <packageSources>
    <add key="nuget.org" value="https://api.nuget.org/v3/index.json" />
    <add key="parcelecart" value="./pacotes" />
  </packageSources>
  <packageSourceMapping>
    <packageSource key="nuget.org">
      <package pattern="*" />
    </packageSource>
    <packageSource key="parcelecart">
      <package pattern="ParceleCart.*" />
    </packageSource>
  </packageSourceMapping>
</configuration>
```

O `packageSourceMapping` faz os pacotes `ParceleCart.*` virem só da pasta
`pacotes`, nunca do nuget.org, onde alguém poderia publicar um pacote falso com
o mesmo nome; o resto (como o `Newtonsoft.Json`) continua vindo do nuget.org. O
mapeamento precisa do NuGet 6 ou mais novo (Visual Studio 2022 ou .NET SDK 6+).

**Passo 3.** Instale:

```bash
dotnet add package ParceleCart.Sdk --version 0.1.0
```

No Visual Studio (Console do Gerenciador de Pacotes):

```powershell
Install-Package ParceleCart.Sdk -Version 0.1.0
```

Ou direto no `.csproj` / `.vbproj`:

```xml
<PackageReference Include="ParceleCart.Sdk" Version="0.1.0" />
```

O pacote traz junto o `Newtonsoft.Json` 13.0.3 (ou mais novo, se o seu projeto
já usar).

> O pacote é distribuído pelas [Releases do GitHub](https://github.com/parcele-cart/sdk/releases),
> não pelo nuget.org. Para atualizar, salve o `.nupkg` da nova versão na pasta
> `pacotes` e troque a versão no comando (ou no `PackageReference`). O namespace
> continua o mesmo: `ParceleCart.Sdk`.

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bash
PARCELECART_CLIENT_ID=seu-client-id
PARCELECART_CLIENT_SECRET=seu-client-secret
```

No Windows (para o usuário que roda o sistema):

```powershell
setx PARCELECART_CLIENT_ID "seu-client-id"
setx PARCELECART_CLIENT_SECRET "seu-client-secret"
```

**Passo 2.** Crie o cliente uma vez e reaproveite em toda a aplicação:

```csharp
using ParceleCart.Sdk;

var parcelecart = new ParceleCartClient(new ParceleCartOptions
{
    ClientId = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_ID"),
    ClientSecret = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_SECRET"),
    Environment = ParceleCartEnvironment.Sandbox, // troque para Production quando for ao ar
});
```

No ASP.NET Core, registre como singleton:

```csharp
builder.Services.AddSingleton(new ParceleCartClient(new ParceleCartOptions { /* ... */ }));
```

**Passo 3.** Crie seu primeiro link de pagamento:

```csharp
var link = await parcelecart.PaymentLinks.CreateAsync(new PaymentLinkRequest
{
    ValueLiquid = 15075, // R$ 150,75 em centavos
    ExpirationDate = "2026-12-31",
    Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" } } },
});

Console.WriteLine(link.PaymentUrl); // envie esta URL para o seu cliente pagar
```

Pronto. O login aconteceu sozinho na primeira chamada, e o token é renovado
quando precisa.

**Em VB.NET**, com a versão síncrona (sem `Async`/`Await`):

```vb
Imports ParceleCart.Sdk

Module Pagamentos
    ' Crie uma vez e reaproveite em todo o sistema.
    Public ReadOnly ParceleCartApi As New ParceleCartClient(New ParceleCartOptions With {
        .ClientId = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_ID"),
        .ClientSecret = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_SECRET"),
        .Environment = ParceleCartEnvironment.Sandbox
    })

    Sub CriarLink()
        Dim link = ParceleCartApi.PaymentLinks.Create(New PaymentLinkRequest With {
            .ValueLiquid = 15075, ' R$ 150,75 em centavos
            .ExpirationDate = "2026-12-31",
            .Orders = {New OrderInput With {.OrderIds = {"PEDIDO-123"}}}
        })

        Console.WriteLine(link.PaymentUrl) ' envie esta URL para o seu cliente pagar
    End Sub
End Module
```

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
Chamadas ao mesmo tempo (várias threads) esperam um único login. Por isso,
crie o cliente **uma vez** e use em toda a aplicação.

Se quiser controlar o token por conta própria, `parcelecart.Auth.LoginAsync(...)`
e `parcelecart.Auth.RefreshTokenAsync(...)` também estão disponíveis.

## 4. Configuração

| Opção | Obrigatória | Padrão | O que faz |
|---|---|---|---|
| `ClientId` | sim | | Credencial do integrador |
| `ClientSecret` | sim | | Segredo do integrador |
| `Environment` | sim* | | `ParceleCartEnvironment.Sandbox` ou `ParceleCartEnvironment.Production` |
| `BaseUrl` | não | | Outro endereço da API (*substitui o `Environment`) |
| `Timeout` | não | 30 segundos | Tempo máximo de cada chamada (`TimeSpan`) |
| `MaxRetries` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 |
| `HttpClient` | não | um próprio | `HttpClient` da aplicação (o SDK não o descarta). Desligue o redirecionamento nele (veja abaixo) |
| `HttpMessageHandler` | não | um próprio | Handler usado pelo cliente (testes, proxy). Não use junto com `HttpClient`. Desligue o redirecionamento nele (veja abaixo) |

| Ambiente | Endereço |
|---|---|
| `Sandbox` | `https://api-sandbox.parcelecart.com.br` |
| `Production` | `https://api.parcelecart.com.br` |

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes. Opção faltando ou inválida gera `ArgumentException` já ao
criar o cliente, antes de qualquer chamada.

**Redirecionamento nunca é seguido.** Uma resposta 3xx (por exemplo, 307) vira
`ParceleCartException` com o status, porque seguir o redirecionamento
reenviaria o corpo, com os dados do cartão, para outro endereço. O handler
padrão do SDK já vem assim. Se você passar o seu `HttpClient` ou
`HttpMessageHandler`, desligue o redirecionamento nele também:

```csharp
var handler = new HttpClientHandler { AllowAutoRedirect = false, Proxy = meuProxy };
var parcelecart = new ParceleCartClient(new ParceleCartOptions
{
    // ClientId, ClientSecret, Environment...
    HttpMessageHandler = handler,
});
```

### Assíncrono ou síncrono?

| Versão | Exemplo | Quando usar |
|---|---|---|
| Assíncrona | `await parcelecart.Sales.GetAsync(id, cancellationToken)` | Código novo, ASP.NET, serviços |
| Síncrona | `parcelecart.Sales.Get(id)` | Sistema legado, WinForms, VB.NET sem `Await` |

A versão síncrona não trava a tela do WinForms (o SDK nunca precisa voltar
para a thread da tela) e lança a mesma exceção da assíncrona, não uma
`AggregateException`. Toda versão assíncrona aceita um `CancellationToken`
opcional.

O cliente implementa `IDisposable`: ao descartá-lo, o `HttpClient` criado pelo
SDK é liberado. Como ele deve viver a aplicação inteira, normalmente você não
precisa descartar.

## 5. Exemplos por recurso

| Recurso | Métodos (cada um também com o sufixo `Async`) |
|---|---|
| `PaymentLinks` | [`Create`](#links-de-pagamento), [`List`](#links-de-pagamento), [`Get`](#links-de-pagamento), [`GetReceiptPdf`](#links-de-pagamento), [`Cancel`](#links-de-pagamento) |
| `Charges` | [`GeneratePixQrCode`](#cobranças), [`PayWithCreditCard`](#cobranças), [`CreateBoletoPix`](#cobranças) |
| `Orders` | [`Upsert`](#pedidos-vendas-recebíveis-e-simulador) |
| `Sales` | [`List`](#pedidos-vendas-recebíveis-e-simulador), [`Get`](#pedidos-vendas-recebíveis-e-simulador) |
| `Receivables` | [`GetDaily`](#pedidos-vendas-recebíveis-e-simulador), [`GetMonthly`](#pedidos-vendas-recebíveis-e-simulador) |
| `Simulator` | [`ConsultPaymentFees`](#pedidos-vendas-recebíveis-e-simulador) |
| `Auth` | `Login`, `RefreshToken` (opcional: o cliente já cuida do token) |

### Links de pagamento

```csharp
// Criar, liberando só Pix e cartão no checkout
var link = await parcelecart.PaymentLinks.CreateAsync(new PaymentLinkRequest
{
    ValueLiquid = 10000, // R$ 100,00
    ExpirationDate = "2026-12-31",
    Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" }, Description = "Assinatura de dezembro" } },
    AvailableLinkMethods = new[] { LinkMethod.PixQrCode, LinkMethod.Card },
    UrlRedirect = "https://sualoja.com.br/obrigado",
    Notifications = new EmailNotification
    {
        Email = new EmailNotificationEmail { To = new[] { "cliente@exemplo.com" } },
    },
});

// Consultar (com pedidos e tentativas de pagamento)
var detail = await parcelecart.PaymentLinks.GetAsync(link.Id);
Console.WriteLine(detail.Status); // Pendente, Pago, Cancelado…

// Listar os criados em setembro, mais novos primeiro
var page = await parcelecart.PaymentLinks.ListAsync(new ListPaymentLinksParams
{
    DateType = DateType.Creation,
    StartDate = "2026-09-01",
    EndDate = "2026-09-30",
    StartTime = "00:00:00",
    EndTime = "23:59:59",
    OrderField = PaymentLinkOrderField.CreatedAt,
    OrderOrientation = OrderOrientation.Desc,
    Page = 1,
    Limit = 20,
});
foreach (var edge in page.Edges ?? Array.Empty<PaymentLinkListResponseEdge>())
{
    Console.WriteLine($"{edge.Node?.Id} {edge.Node?.Status}");
}
Console.WriteLine(page.PageInfo?.HasNextPage);

// Comprovante de um link pago
var receipt = await parcelecart.PaymentLinks.GetReceiptPdfAsync(link.Id);
Console.WriteLine(receipt.UrlPdf);

// Cancelar um link pendente
await parcelecart.PaymentLinks.CancelAsync(link.Id);
```

### Cobranças

```csharp
// Pix QR Code: cria o link e devolve o copia e cola
var pix = await parcelecart.Charges.GeneratePixQrCodeAsync(new PixQrCodeRequest
{
    PaymentLink = new PixQrCodeRequestPaymentLink
    {
        ExpirationDate = "2026-12-31",
        ValueLiquid = 5000,
        Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-124" } } },
    },
});
Console.WriteLine(pix.PixQrCode?.Emv);            // código copia e cola
Console.WriteLine(pix.PixQrCode?.Qrcode?.Base64); // imagem do QR Code

// Cartão de crédito: cria o link e cobra numa chamada só
var charge = await parcelecart.Charges.PayWithCreditCardAsync(new CreditCardChargeRequest
{
    Customer = new Customer { Name = "Maria Silva", Email = "maria@exemplo.com", Document = "12345678909" },
    Payment = new CreditCardChargeRequestPayment { Installment = 3 }, // PaymentMethod já vem CreditCard
    CardInfo = new CardInfo { Number = "4761120000000148", HolderName = "MARIA SILVA", Month = 12, Year = 2034, Cvv = "111" },
    PaymentLink = new CreditCardChargeRequestPaymentLink
    {
        ValueBrute = 30000,
        Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-125" } } },
        ExpirationDate = "2026-12-31",
    },
});
if (charge.Status == CreditCardChargeStatus.Pago)
{
    // aprovado
}
else
{
    Console.WriteLine(charge.Message); // motivo, em texto amigável
}

// Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
var bolepix = await parcelecart.Charges.CreateBoletoPixAsync(new BoletoPixRequest
{
    Customer = new Customer { Name = "Maria Silva", Email = "maria@exemplo.com", Document = "12345678909" },
    Payment = new BoletoPixRequestPayment
    {
        DueDate = "2026-12-20",
        ValueLiquid = 25000,
        Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-126" } } },
        ShowPixOnPDF = true,
        ShowDocument = true,
        ShowImagesBase64 = false,
    },
});
Console.WriteLine(bolepix.PaymentLink?.ChargeDocument?.UrlPdf);
```

### Pedidos, vendas, recebíveis e simulador

```csharp
// Associar pedidos a um link (Payments) ou a uma venda (Sales)
await parcelecart.Orders.UpsertAsync(new OrderUpsertRequest
{
    IdTypeAllocated = link.Id,
    TypeAllocated = TypeAllocated.Payments,
    Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123", "PEDIDO-123-B" } } },
});

// Vendas de um período e o detalhe de uma venda
var sales = await parcelecart.Sales.ListAsync(new ListSalesParams
{
    StartDate = "2026-09-01",
    EndDate = "2026-09-30",
    StartTime = "00:00:00",
    EndTime = "23:59:59",
    Status = SaleStatus.Confirmada,
});
var firstSale = sales.Edges?.FirstOrDefault()?.Node;
if (firstSale != null)
{
    var sale = await parcelecart.Sales.GetAsync(firstSale.Id);
}

// Recebíveis: aceita número ou texto (9 vira "09")
var month = await parcelecart.Receivables.GetMonthlyAsync(2026, 9);
var day = await parcelecart.Receivables.GetDailyAsync(2026, 9, 2);

// Simulador: condições para R$ 100,00
var fees = await parcelecart.Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest
{
    Value = 10000,
    TypeOut = TypeOut.Cents,
});
foreach (var condition in fees.CreditCard ?? Array.Empty<FeeSimulationCondition>())
{
    Console.WriteLine($"{condition.Installment}x de {condition.InstallmentAmount}");
}
```

## 6. Modelos

Todo método já sabe o que você envia e o que volta. Ao passar o mouse no
Visual Studio, aparece a descrição de cada campo, a mesma da documentação.
Tudo fica no namespace `ParceleCart.Sdk`.

```csharp
var request = new PaymentLinkRequest
{
    ValueLiquid = 10000,
    ExpirationDate = "2026-12-31",
    Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-1" } } },
};
```

| Na documentação | No C# / VB.NET |
|---|---|
| Campo `valueLiquid` | Propriedade `ValueLiquid` (no JSON continua `valueLiquid`) |
| Campo `fee_tr`, `CREDIT_CARD` | `FeeTr`, `CreditCard` |
| Texto com valores fixos (`PENDENTE`, `PIX_QR_CODE`, `ELO DÉBITO`) | Enum: `PaymentLinkStatus.Pendente`, `LinkMethod.PixQrCode`, `Brand.EloDebito` |
| Número opcional | Tipo anulável: `decimal?`, `int?`, `bool?` |
| Lista | `IList<T>`: aceita `new[] { ... }` no C# e `{...}` no VB.NET |
| Data e hora | `string`, no formato da documentação |
| Objeto dentro de objeto | Classe `<Pai><Campo>`, ex.: `CreditCardChargeRequestPayment` |

O compilador avisa antes de rodar:

```csharp
if (link.Status == PaymentLinkStatus.Aprovado) { }
// ✗ Aprovado não é um status de link

new OrderUpsertRequest { TypeAllocated = TypeAllocated.Link };
// ✗ só Payments ou Sales
```

Detalhes que valem saber:

- **Valor novo da API não quebra o seu sistema.** Se a API passar a devolver um
  status que esta versão do SDK não conhece, ele chega como `Unknown`.
- **Campo obrigatório de enum não informado** (por exemplo, `TypeOut` no
  simulador ou `DateType` na listagem de links) gera `ArgumentException` antes
  da chamada.
- **Campo obrigatório com padrão da API já nasce preenchido**: no Bolepix,
  `ShowPixOnPDF`, `ShowDocument` e `ShowImagesBase64` começam `true`; no cartão,
  `PaymentMethod` começa `CreditCard`.
- Campos que a documentação não garante na resposta podem vir `null`: trate o
  caso de não virem.
- As classes são `partial`: para acrescentar algo seu, crie outro arquivo com
  `partial class` (não edite os arquivos gerados).

Tipos úteis: `PaymentLinkRequest`, `PaymentLink`, `PaymentLinkDetail`,
`ListPaymentLinksParams`, `CreditCardChargeRequest`, `CreditCardChargeResult`,
`PixQrCodeRequest`, `PixQrCodeResult`, `BoletoPixRequest`, `BolepixResult`,
`OrderUpsertRequest`, `ListSalesParams`, `SaleDetail`, `ReceivableDaily`,
`ReceivableMonthlyItem`, `FeeSimulationResult`, `PaymentLinkStatus`,
`SaleStatus`, `CreditCardChargeStatus`.

## 7. Erros

Resposta da API fora de 2xx vira uma exceção com classe própria. Todas herdam
de `ParceleCartException`.

| Classe | Quando | `Status` |
|---|---|---|
| `BadRequestException` | Dados recusados pela API | 400 |
| `AuthenticationException` | Credenciais inválidas | 401 |
| `NotFoundException` | Recurso não existe | 404 |
| `ConnectionException` | Sem resposta: rede, TLS ou tempo esgotado | 0 |
| `ParceleCartException` | Qualquer outro status | o da resposta |

Toda exceção traz `Status`, `Messages` (lista de mensagens da API), `ApiPath` e
`ResponseBody` (corpo bruto da resposta). A mensagem segue o formato
`ParceleCart respondeu 400: <mensagens separadas por "; ">`.

```csharp
try
{
    await parcelecart.PaymentLinks.CreateAsync(request);
}
catch (BadRequestException ex)
{
    Console.Error.WriteLine("Corrija os dados: " + string.Join("; ", ex.Messages));
}
catch (AuthenticationException)
{
    Console.Error.WriteLine("Confira o ClientId e o ClientSecret");
}
catch (ConnectionException)
{
    Console.Error.WriteLine("Sem resposta da ParceleCart; tente de novo mais tarde");
}
catch (ParceleCartException ex)
{
    Console.Error.WriteLine($"{ex.Status} {ex.Message}");
}
```

Em VB.NET:

```vb
Try
    Dim link = ParceleCartApi.PaymentLinks.Create(request)
Catch ex As BadRequestException
    MessageBox.Show("Corrija os dados: " & String.Join("; ", ex.Messages))
Catch ex As ConnectionException
    MessageBox.Show("Sem resposta da ParceleCart. Tente de novo mais tarde.")
Catch ex As ParceleCartException
    MessageBox.Show(ex.Status & " " & ex.Message)
End Try
```

Se o arquivo também importa `System.Security.Authentication`, escreva o nome
completo: `ParceleCart.Sdk.AuthenticationException`.

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `Status` e `Message`. Exceção só quando a API não aceitou o
pedido.

As exceções nunca trazem o token, o `ClientSecret` nem os dados do cartão.

### Não conecta? (TLS 1.2 / .NET Framework antigo)

A API só aceita **TLS 1.2 ou mais novo**. Em Windows ou .NET Framework antigos,
a chamada falha com `ConnectionException` e uma mensagem parecida com:

```text
Não foi possível conectar à ParceleCart: An error occurred while sending the request.
(The request was aborted: Could not create SSL/TLS secure channel.)
```

O que o SDK já faz no .NET Framework, ao criar o cliente, olhando o
`ServicePointManager.SecurityProtocol` do processo:

| Situação | O que o SDK faz |
|---|---|
| `SystemDefault` (padrão de apps compilados para 4.7 ou mais novo) | Nada: quem escolhe é o Windows, que pode usar TLS 1.2 e 1.3 |
| Lista fixa sem TLS 1.2 (app compilado para 4.5 ou 4.6) | **Acrescenta o TLS 1.2**, sem desligar nada que já estivesse ligado |
| Lista que já tem TLS 1.2 | Nada |

No .NET 8 e 10 não precisa: quem escolhe é o sistema.

Com `SystemDefault` num Windows antigo (Windows 7, Server 2008 R2), o Windows
pode não oferecer TLS 1.2. Nesse caso, ou o TI liga o TLS 1.2 no Windows (itens
2 e 3 abaixo), ou a aplicação fixa a lista **antes** de criar o cliente:

```csharp
System.Net.ServicePointManager.SecurityProtocol |= System.Net.SecurityProtocolType.Tls12;
```

Se ainda assim não conectar, confira com o suporte de TI:

1. **.NET Framework 4.6.2 ou mais novo** instalado (o ideal é o 4.8). O sistema
   pode continuar compilado para uma versão anterior.
2. **Windows atualizado.** Windows 7 e Server 2008 R2 precisam das atualizações
   que ligam o TLS 1.2 no Schannel; Windows XP e Server 2003 não têm TLS 1.2.
3. **Registro do .NET** (receita da Microsoft em "Práticas recomendadas do TLS
   com o .NET Framework"): `SchUseStrongCrypto` e `SystemDefaultTlsVersions`
   valendo `1` em `HKLM\SOFTWARE\Microsoft\.NETFramework\v4.0.30319` (e em
   `HKLM\SOFTWARE\WOW6432Node\Microsoft\.NETFramework\v4.0.30319` para
   sistemas 32 bits).
4. **Certificados raiz atualizados** no Windows. Sem eles, a mensagem fala em
   "trust relationship" ou "relação de confiança".
5. **Proxy da empresa**: passe um `HttpClientHandler` com o proxy em
   `HttpMessageHandler` (com `AllowAutoRedirect = false`, como no exemplo da
   seção 4).

Para ver o que o processo está usando:
`Console.WriteLine(System.Net.ServicePointManager.SecurityProtocol)`.

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo, em `decimal`. Por exemplo, `PaymentLink.ValueLiquid` volta **em reais** (`150.75`) |
| Datas | Texto `AAAA-MM-DD` |
| Horas | Texto `HH:mm:ss` |
| Status do link (`PaymentLinkStatus`) | `Pendente`, `Processando`, `Pago`, `Expirado`, `Cancelado`, `Estornada` |
| Status da venda (`SaleStatus`) | `Pendente`, `Confirmada`, `Desfeita`, `Negada`, `Estornada` |
| Status da cobrança no cartão (`CreditCardChargeStatus`) | `Pendente`, `Processando`, `Pago`, `Cancelado`, `Estornado` |
| Valor que o SDK não conhece | `Unknown` |

O JSON usa sempre ponto decimal, mesmo com o Windows em português.

## 9. Segurança

- Credenciais só em variável de ambiente, cofre de segredos ou configuração
  protegida da máquina. Nunca no código nem no repositório.
- O SDK roda **no servidor ou no sistema interno**. A cobrança de cartão recebe
  o número do cartão: não registre o corpo da requisição em log.
- O token fica só em memória, dentro do cliente. `ToString()` do cliente e das
  opções nunca mostra o segredo nem o token.
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

Precisa do .NET 10 SDK (ou mais novo) e, para regenerar os modelos, do Node 18+.

```bash
cd csharp
node scripts/generate-models.mjs          # regenera os modelos a partir de ../openapi/openapi.json
node scripts/generate-models.mjs --check  # só confere se estão em dia (o CI roda este)
dotnet build -c Release
dotnet test                               # testes sem rede (U01–U17): net10.0, e net48 no Windows
dotnet pack src/ParceleCart.Sdk -c Release -o artifacts
```

Cenários contra a API (E01–E18), descritos em
[`../scenarios/README.md`](../scenarios/README.md). Ficam fora do `dotnet test`
padrão; sem as variáveis, aparecem como pulados e nada é chamado:

```bash
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  dotnet test --filter Category=E2E
```

```text
csharp/
├── ParceleCart.Sdk.sln
├── scripts/generate-models.mjs     gera src/ParceleCart.Sdk/Models a partir do contrato
├── src/ParceleCart.Sdk/            o pacote (netstandard2.0, net462, net8.0 e net10.0)
│   ├── Models/                     gerados: não edite à mão
│   ├── Resources/                  PaymentLinks, Charges, Orders, Sales, Receivables, Simulator, Auth
│   └── Internal/                   HTTP, token, JSON, retentativas
└── tests/ParceleCart.Sdk.Tests/    testes sem rede (U) e Scenarios/ (E)
```

- A versão fica só em `<Version>` do `ParceleCart.Sdk.csproj`; o `User-Agent`
  (`parcelecart-sdk-csharp/<versão>`) lê do assembly (há teste).
- Tag de publicação: `csharp-vX.Y.Z`.
- A tag `csharp-vX.Y.Z` (igual à `<Version>`) dispara o workflow
  `../.github/workflows/csharp-release.yml`, que roda os testes e anexa o
  `.nupkg` a uma Release do GitHub. O pacote não vai para o nuget.org.

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
