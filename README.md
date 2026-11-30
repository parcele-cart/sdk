# SDKs da ParceleCart

Bibliotecas oficiais para integrar com a [API da ParceleCart](https://docs.parcelecart.com.br):
links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos, vendas,
recebíveis e simulador de taxas.

Escolha a sua linguagem:

| Linguagem | Guia | Pacote | Situação |
|---|---|---|---|
| **Node.js** (TypeScript) | [node/README.md](node/README.md) | `@parcelecart/sdk` ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |
| **Java** | [java/README.md](java/README.md) | `br.com.parcelecart:parcelecart-sdk` ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |
| **C# / VB.NET** (.NET Framework 4.6.1+ e .NET 8+) | [csharp/README.md](csharp/README.md) | `ParceleCart.Sdk` ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |
| **Python** (3.9 ou mais novo) | [python/README.md](python/README.md) | `parcelecart` ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |
| **PHP** (7.4 ou mais novo) | [php/README.md](php/README.md) | `parcelecart/sdk` ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |
| **Delphi** (Delphi 7 ou mais novo) | [delphi/README.md](delphi/README.md) | Boss ou `.zip` das units ([Releases do GitHub](https://github.com/parcele-cart/sdk/releases)) | Em desenvolvimento |

Cada guia tem instalação, primeiros passos, um exemplo por recurso, erros e
segurança.

---

## Em 1 minuto

Criar um link de pagamento de R$ 150,75 e mostrar o endereço para o cliente pagar.

**Node.js**

```ts
import { ParceleCart } from '@parcelecart/sdk';

const parcelecart = new ParceleCart({
  clientId: process.env.PARCELECART_CLIENT_ID!,
  clientSecret: process.env.PARCELECART_CLIENT_SECRET!,
  environment: 'sandbox',
});

const link = await parcelecart.paymentLinks.create({
  valueLiquid: 15075, // R$ 150,75 em centavos
  expirationDate: '2026-12-31',
  orders: [{ orderIds: ['PEDIDO-123'] }],
});

console.log(link.paymentUrl);
```

<details>
<summary><b>Java</b></summary>

```java
ParceleCart parcelecart = ParceleCart.builder()
        .clientId(System.getenv("PARCELECART_CLIENT_ID"))
        .clientSecret(System.getenv("PARCELECART_CLIENT_SECRET"))
        .environment(Environment.SANDBOX)
        .build();

PaymentLink link = parcelecart.paymentLinks().create(new PaymentLinkRequest()
        .valueLiquid(new BigDecimal("15075")) // R$ 150,75 em centavos
        .expirationDate("2026-12-31")
        .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123")))));

System.out.println(link.getPaymentUrl());
```

</details>

<details>
<summary><b>C#</b></summary>

```csharp
var parcelecart = new ParceleCartClient(new ParceleCartOptions
{
    ClientId = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_ID"),
    ClientSecret = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_SECRET"),
    Environment = ParceleCartEnvironment.Sandbox,
});

var link = await parcelecart.PaymentLinks.CreateAsync(new PaymentLinkRequest
{
    ValueLiquid = 15075, // R$ 150,75 em centavos
    ExpirationDate = "2026-12-31",
    Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" } } },
});

Console.WriteLine(link.PaymentUrl);
```

</details>

<details>
<summary><b>Python</b></summary>

```python
import os
from parcelecart import ParceleCart

parcelecart = ParceleCart(
    client_id=os.environ["PARCELECART_CLIENT_ID"],
    client_secret=os.environ["PARCELECART_CLIENT_SECRET"],
    environment="sandbox",
)

link = parcelecart.payment_links.create({
    "valueLiquid": 15075,  # R$ 150,75 em centavos
    "expirationDate": "2026-12-31",
    "orders": [{"orderIds": ["PEDIDO-123"]}],
})

print(link["paymentUrl"])
```

</details>

<details>
<summary><b>PHP</b></summary>

```php
$parcelecart = new ParceleCart\Sdk\ParceleCart([
    'clientId' => (string) getenv('PARCELECART_CLIENT_ID'),
    'clientSecret' => (string) getenv('PARCELECART_CLIENT_SECRET'),
    'environment' => 'sandbox',
]);

$link = $parcelecart->paymentLinks()->create([
    'valueLiquid' => 15075, // R$ 150,75 em centavos
    'expirationDate' => '2026-12-31',
    'orders' => [['orderIds' => ['PEDIDO-123']]],
]);

echo $link->paymentUrl;
```

</details>

<details>
<summary><b>Delphi</b></summary>

```pascal
Api := TParceleCartClient.Create(ParceleCartOptions(
  GetEnvironmentVariable('PARCELECART_CLIENT_ID'),
  GetEnvironmentVariable('PARCELECART_CLIENT_SECRET'),
  peSandbox));

Req := NewPaymentLinkRequest;
Req.valueLiquid := 15075; // R$ 150,75 em centavos
Req.expirationDate := '2026-12-31';
SetLength(Req.orders, 1);
Req.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123']);

Link := Api.PaymentLinks.CreateLink(Req);
ShowMessage(Link.paymentUrl);
```

</details>

Os imports completos e o passo a passo estão no guia de cada linguagem.

---

## O que é igual em todas as linguagens

| Assunto | Como funciona |
|---|---|
| **Credenciais** | `clientId` e `clientSecret` de integrador, sempre por variável de ambiente ou cofre de segredos |
| **Token** | Você não passa o token. O SDK faz o login na primeira chamada, manda `Authorization: Bearer <token>` em todas as outras e renova sozinho |
| **Ambientes** | `sandbox` (`api-sandbox.parcelecart.com.br`) para testar; `production` (`api.parcelecart.com.br`) para valer |
| **Nomes dos campos** | Os mesmos da documentação da API |
| **Valores** | Envio em **centavos** (`10000` = R$ 100,00). Na resposta, como a documentação diz em cada campo |
| **Datas** | Texto `AAAA-MM-DD`; horas `HH:mm:ss` |
| **Erros** | Exceção com classe própria: dados recusados (400), credenciais (401), não encontrado (404), sem resposta (rede ou tempo) |
| **Cartão recusado** | Não é exceção: volta no `status` e na `message` da cobrança |
| **Repetição automática** | Só para consultas. Criação e cobrança nunca são repetidas, para não cobrar duas vezes |

## Recursos

| Recurso | O que faz |
|---|---|
| `paymentLinks` | Criar, listar, consultar, cancelar e baixar o comprovante de links de pagamento |
| `charges` | Cobrar no cartão, gerar Pix QR Code e gerar Bolepix |
| `orders` | Associar pedidos a um link ou a uma venda |
| `sales` | Listar e consultar vendas |
| `receivables` | Recebíveis do dia e do mês |
| `simulator` | Simular as condições de pagamento de um valor |
| `auth` | Login e renovação manuais (opcional) |

## Segurança

- Use o SDK **só no servidor**. A cobrança de cartão recebe o número do cartão
  e o cliente leva o seu segredo.
- Nunca coloque credenciais no código nem em log.
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## Para quem mantém este repositório

```
sdk/
├── openapi/       contrato da API (cópia do docs.parcelecart.com.br), fonte dos tipos
├── fixtures/      respostas de exemplo usadas nos testes de todas as linguagens
├── scenarios/     catálogo de cenários de teste (mesmos IDs em todas as linguagens)
├── node/          SDK Node.js
├── java/          SDK Java
├── csharp/        SDK C# / VB.NET
├── python/        SDK Python
├── php/           SDK PHP
└── delphi/        SDK Delphi
```

| Documento | Para quê |
|---|---|
| [CONTRIBUTING.md](CONTRIBUTING.md) | Regras comuns: nomes, autenticação, erros, retentativas, testes e versões. Toda mudança de comportamento começa por lá |
| [scenarios/README.md](scenarios/README.md) | Como validar: testes sem rede (U01–U18) e cenários contra a API (E01–E18), com o registro das execuções |
| [openapi/README.md](openapi/README.md) | De onde vem o contrato e como atualizar |

Versões independentes por linguagem, com tags `node-vX.Y.Z`, `java-vX.Y.Z`, `csharp-vX.Y.Z`, `python-vX.Y.Z`, `php-vX.Y.Z` e `delphi-vX.Y.Z`.

## Licença

[MIT](LICENSE)
