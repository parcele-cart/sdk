# ParceleCart SDK para Java

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em Java: links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos,
vendas, recebíveis e simulador de taxas.

- Login e renovação do token automáticos.
- Classes para tudo o que você envia e recebe, com as descrições da
  documentação no Javadoc (aparecem no autocompletar da IDE).
- Erros com classe própria (`BadRequestException`, `AuthenticationException`…).
- Uma dependência só (Jackson); HTTP pelo `java.net.http.HttpClient` do JDK.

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

- Java **11 ou mais novo**.
- Credenciais de integrador da ParceleCart: `clientId` e `clientSecret`.
- Uso **só no servidor**. O SDK manda o seu segredo e, na cobrança de cartão,
  os dados do cartão: nunca use em app Android nem em código que roda no
  aparelho do cliente.

## 2. Instalação

**Passo 1.** Baixe da [Release `java-v0.1.0`](https://github.com/parcele-cart/sdk/releases/tag/java-v0.1.0)
o `.jar` e o `.pom` (pelo navegador ou com o `curl`) e instale no seu
repositório Maven local (`~/.m2`):

```bash
curl -LO https://github.com/parcele-cart/sdk/releases/download/java-v0.1.0/parcelecart-sdk-0.1.0.jar
curl -LO https://github.com/parcele-cart/sdk/releases/download/java-v0.1.0/parcelecart-sdk-0.1.0.pom
mvn install:install-file -Dfile=parcelecart-sdk-0.1.0.jar -DpomFile=parcelecart-sdk-0.1.0.pom
```

O `.pom` é o que registra a dependência do Jackson; não instale só o `.jar`.

> O pacote é distribuído pelas [Releases do GitHub](https://github.com/parcele-cart/sdk/releases),
> não pelo Maven Central. Para atualizar, baixe os arquivos da nova versão, rode o
> `install:install-file` de novo e troque a versão na dependência. O pacote
> continua o mesmo: `br.com.parcelecart.sdk`.

**Passo 2.** Declare a dependência.

**Maven** (`pom.xml`):

```xml
<dependency>
  <groupId>br.com.parcelecart</groupId>
  <artifactId>parcelecart-sdk</artifactId>
  <version>0.1.0</version>
</dependency>
```

**Gradle** (Kotlin, `build.gradle.kts`):

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation("br.com.parcelecart:parcelecart-sdk:0.1.0")
}
```

**Gradle** (Groovy, `build.gradle`):

```groovy
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation 'br.com.parcelecart:parcelecart-sdk:0.1.0'
}
```

O Jackson (`jackson-databind`) vem junto, como dependência transitiva.

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bash
PARCELECART_CLIENT_ID=seu-client-id
PARCELECART_CLIENT_SECRET=seu-client-secret
```

**Passo 2.** Crie o cliente uma vez e reaproveite em toda a aplicação:

```java
import br.com.parcelecart.sdk.Environment;
import br.com.parcelecart.sdk.ParceleCart;

public final class Pagamentos {

    public static final ParceleCart PARCELECART = ParceleCart.builder()
            .clientId(System.getenv("PARCELECART_CLIENT_ID"))
            .clientSecret(System.getenv("PARCELECART_CLIENT_SECRET"))
            .environment(Environment.SANDBOX) // troque para Environment.PRODUCTION quando for ao ar
            .build();
}
```

Com Spring, registre como um `@Bean` único. O cliente é seguro para uso por
várias threads.

**Passo 3.** Crie seu primeiro link de pagamento:

```java
import br.com.parcelecart.sdk.model.OrderInput;
import br.com.parcelecart.sdk.model.PaymentLink;
import br.com.parcelecart.sdk.model.PaymentLinkRequest;
import java.math.BigDecimal;
import java.util.List;

PaymentLink link = Pagamentos.PARCELECART.paymentLinks().create(new PaymentLinkRequest()
        .valueLiquid(new BigDecimal("15075")) // R$ 150,75 em centavos
        .expirationDate("2026-12-31")
        .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123")))));

System.out.println(link.getPaymentUrl()); // envie esta URL para o seu cliente pagar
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
Por isso, crie o cliente **uma vez** e use em toda a aplicação. Várias
threads chamando ao mesmo tempo compartilham um único login.

Se quiser controlar o token por conta própria, `parcelecart.auth().login(...)`
e `parcelecart.auth().refreshToken(...)` também estão disponíveis.
`auth().login()` sem argumentos força um login novo com as credenciais do
cliente e passa a usar o token devolvido.

## 4. Configuração

| Opção | Obrigatória | Padrão | O que faz |
|---|---|---|---|
| `clientId(String)` | sim | | Credencial do integrador |
| `clientSecret(String)` | sim | | Segredo do integrador |
| `environment(Environment)` | sim* | | `Environment.SANDBOX` ou `Environment.PRODUCTION` |
| `baseUrl(String)` | não | | Outro endereço da API (*substitui o `environment`) |
| `timeout(Duration)` | não | `Duration.ofSeconds(30)` | Tempo máximo de cada chamada, até o fim do corpo da resposta |
| `maxRetries(int)` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 |

| Ambiente | Endereço |
|---|---|
| `Environment.SANDBOX` | `https://api-sandbox.parcelecart.com.br` |
| `Environment.PRODUCTION` | `https://api.parcelecart.com.br` |

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes.

Opção faltando ou inválida dá erro no `build()` (ou no próprio método do
builder), antes de qualquer chamada à API: `IllegalStateException` para o que
falta e `IllegalArgumentException` para valor inválido, com mensagem em
português (por exemplo, `Informe o clientSecret.`).

## 5. Exemplos por recurso

| Recurso | Métodos |
|---|---|
| `paymentLinks()` | [`create`](#links-de-pagamento), [`list`](#links-de-pagamento), [`get`](#links-de-pagamento), [`getReceiptPdf`](#links-de-pagamento), [`cancel`](#links-de-pagamento) |
| `charges()` | [`generatePixQrCode`](#cobranças), [`payWithCreditCard`](#cobranças), [`createBoletoPix`](#cobranças) |
| `orders()` | [`upsert`](#pedidos-vendas-recebíveis-e-simulador) |
| `sales()` | [`list`](#pedidos-vendas-recebíveis-e-simulador), [`get`](#pedidos-vendas-recebíveis-e-simulador) |
| `receivables()` | [`getDaily`](#pedidos-vendas-recebíveis-e-simulador), [`getMonthly`](#pedidos-vendas-recebíveis-e-simulador) |
| `simulator()` | [`consultPaymentFees`](#pedidos-vendas-recebíveis-e-simulador) |
| `auth()` | `login`, `refreshToken` (opcional: o cliente já cuida do token) |

Os exemplos usam `parcelecart` como o cliente do passo 2 e estes imports:

```java
import br.com.parcelecart.sdk.*;
import br.com.parcelecart.sdk.model.*;
import java.math.BigDecimal;
import java.util.List;
```

### Links de pagamento

```java
// Criar, liberando só Pix e cartão no checkout
PaymentLink link = parcelecart.paymentLinks().create(new PaymentLinkRequest()
        .valueLiquid(new BigDecimal("10000")) // R$ 100,00
        .expirationDate("2026-12-31")
        .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123")).description("Assinatura de dezembro")))
        .availableLinkMethods(List.of(LinkMethod.PIX_QR_CODE, LinkMethod.CARD))
        .urlRedirect("https://sualoja.com.br/obrigado")
        .notifications(new EmailNotification()
                .email(new EmailNotificationEmail().to(List.of("cliente@exemplo.com")))));

// Consultar (com pedidos e tentativas de pagamento)
PaymentLinkDetail detail = parcelecart.paymentLinks().get(link.getId());
System.out.println(detail.getStatus()); // PENDENTE, PAGO, CANCELADO…

// Listar os criados em setembro, mais novos primeiro
PaymentLinkListResponse page = parcelecart.paymentLinks().list(PaymentLinkListParams.builder()
        .dateType(DateType.CREATION)
        .startDate("2026-09-01")
        .endDate("2026-09-30")
        .startTime("00:00:00")
        .endTime("23:59:59")
        .orderField(PaymentLinkListParams.OrderField.CREATED_AT)
        .orderOrientation(OrderOrientation.DESC)
        .page(1)
        .limit(20)
        .build());
for (PaymentLinkListResponseEdge edge : page.getEdges()) {
    System.out.println(edge.getNode().getId() + " " + edge.getNode().getStatus());
}
System.out.println(page.getPageInfo().getHasNextPage());

// Comprovante de um link pago
ReceiptPdf receipt = parcelecart.paymentLinks().getReceiptPdf(link.getId());
System.out.println(receipt.getUrlPdf());

// Cancelar um link pendente
parcelecart.paymentLinks().cancel(link.getId());
```

### Cobranças

```java
// Pix QR Code: cria o link e devolve o copia e cola
PixQrCodeResult pix = parcelecart.charges().generatePixQrCode(new PixQrCodeRequest()
        .paymentLink(new PixQrCodeRequestPaymentLink()
                .expirationDate("2026-12-31")
                .valueLiquid(5000)
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-124"))))));
System.out.println(pix.getPixQrCode().getEmv()); // código copia e cola
System.out.println(pix.getPixQrCode().getQrcode().getBase64()); // imagem do QR Code

// Cartão de crédito: cria o link e cobra numa chamada só
CreditCardChargeResult charge = parcelecart.charges().payWithCreditCard(new CreditCardChargeRequest()
        .customer(new Customer().name("Maria Silva").email("maria@exemplo.com").document("12345678909"))
        .payment(new CreditCardChargeRequestPayment().installment(3)) // paymentMethod já vem CREDIT_CARD
        .cardInfo(new CardInfo().number("4761120000000148").holderName("MARIA SILVA").month(12).year(2034).cvv("111"))
        .paymentLink(new CreditCardChargeRequestPaymentLink()
                .valueBrute(30000)
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-125"))))
                .expirationDate("2026-12-31")));
if (charge.getStatus() == CreditCardChargeResult.Status.PAGO) {
    // aprovado
} else {
    System.out.println(charge.getMessage()); // motivo, em texto amigável
}

// Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
BolepixResult bolepix = parcelecart.charges().createBoletoPix(new BoletoPixRequest()
        .customer(new Customer().name("Maria Silva").email("maria@exemplo.com").document("12345678909"))
        .payment(new BoletoPixRequestPayment()
                .dueDate("2026-12-20")
                .valueLiquid(25000)
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-126"))))
                .showImagesBase64(false))); // showPixOnPDF e showDocument já vêm true
System.out.println(bolepix.getPaymentLink().getChargeDocument().getUrlPdf());
```

### Pedidos, vendas, recebíveis e simulador

```java
// Associar pedidos a um link (PAYMENTS) ou a uma venda (SALES)
parcelecart.orders().upsert(new OrderUpsertRequest()
        .idTypeAllocated(link.getId())
        .typeAllocated(TypeAllocated.PAYMENTS)
        .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123", "PEDIDO-123-B")))));

// Vendas de um período e o detalhe de uma venda
SaleListResponse sales = parcelecart.sales().list(SaleListParams.builder()
        .startDate("2026-09-01")
        .endDate("2026-09-30")
        .startTime("00:00:00")
        .endTime("23:59:59")
        .status(SaleStatus.CONFIRMADA)
        .build());
SaleDetail sale = parcelecart.sales().get(sales.getEdges().get(0).getNode().getId());

// Recebíveis: aceita número ou texto (9 vira "09")
List<ReceivableMonthlyItem> month = parcelecart.receivables().getMonthly(2026, 9);
ReceivableDaily day = parcelecart.receivables().getDaily(2026, 9, 2);

// Simulador: condições para R$ 100,00
FeeSimulationResult fees = parcelecart.simulator().consultPaymentFees(
        new FeeSimulationRequest().value(10000).typeOut(TypeOut.CENTS));
for (FeeSimulationCondition condition : fees.getCREDIT_CARD()) {
    System.out.println(condition.getInstallment() + "x de " + condition.getInstallment_amount());
}
```

## 6. Modelos

Cada método recebe e devolve classes do pacote `br.com.parcelecart.sdk.model`,
geradas a partir do contrato da API (`openapi/openapi.json`). O Javadoc de
cada getter e setter traz a descrição da documentação e diz o que é
obrigatório.

- **Nomes iguais aos da API.** O SDK não renomeia nada: `getValueLiquid()`,
  `getIdPaymentLink()`, e também `getFee_tr()`, `getInstallment_amount()` e
  `getCREDIT_CARD()`, porque é assim que a API chama esses campos.
- **Montagem encadeada.** Todo campo tem `getX()`, `setX(...)` e um setter que
  devolve o próprio objeto (`new Customer().name("...").email("...")`).
- **Objetos dentro de objetos** viram classes com o nome do pai mais o do
  campo: `CreditCardChargeRequest.payment` é `CreditCardChargeRequestPayment`;
  itens de lista usam o singular (`PaymentLinkListResponse.edges` →
  `PaymentLinkListResponseEdge`).
- **Enums** guardam o texto exato da API (`Brand.ELO_DEBITO.getValue()` é
  `"ELO DÉBITO"`). Valor novo que esta versão do SDK ainda não conhece chega
  como `UNKNOWN`, em vez de quebrar a leitura da resposta. `UNKNOWN` não pode
  ser enviado: o SDK recusa (`IllegalArgumentException`) antes de chamar a API.
  Enum que só existe dentro de um campo fica dentro da classe:
  `CreditCardChargeResult.Status`.
- **Padrões da documentação já preenchidos** em campos sim/não e enums:
  `BoletoPixRequestPayment` começa com `showPixOnPDF`, `showDocument` e
  `showImagesBase64` em `true`, e `CreditCardChargeRequestPayment` com
  `paymentMethod` = `CREDIT_CARD`. Números nunca vêm preenchidos: informe
  sempre `installment` (a API usaria 18 parcelas). Para deixar a API decidir,
  passe `null`.
- **Filtros obrigatórios das listagens** são conferidos no `build()`:
  `PaymentLinkListParams` exige `dateType`, `startDate`, `endDate`,
  `startTime` e `endTime`; `SaleListParams` exige os quatro do período. Faltou
  algum? `IllegalArgumentException` (por exemplo, `Informe o dateType (...)`)
  antes de chamar a API.
- **`Order`** é um `OrderInput` com `id` (herança).
- **`getMonthly`** devolve `List<ReceivableMonthlyItem>`, um item por dia.
- Campo ausente na resposta vem `null`; campo novo que a API passar a mandar é
  ignorado.

O compilador avisa antes de rodar:

```java
new OrderUpsertRequest().typeAllocated("LINK");
// ✗ não compila: typeAllocated recebe TypeAllocated (PAYMENTS ou SALES)

if (link.getStatus() == PaymentLinkStatus.APROVADO) { }
// ✗ não compila: APROVADO não é um status de link
```

Campos obrigatórios não são conferidos na compilação: se faltar algum, a API
responde 400 (`BadRequestException`) dizendo o quê.

Classes úteis: `PaymentLinkRequest`, `PaymentLink`, `PaymentLinkDetail`,
`PaymentLinkListParams`, `CreditCardChargeRequest`, `CreditCardChargeResult`,
`PixQrCodeRequest`, `PixQrCodeResult`, `BoletoPixRequest`, `BolepixResult`,
`OrderUpsertRequest`, `SaleListParams`, `SaleDetail`, `ReceivableDaily`,
`ReceivableMonthlyItem`, `FeeSimulationResult`, `PaymentLinkStatus`,
`SaleStatus`.

Os modelos têm anotações do Jackson, então também funcionam com o seu próprio
`ObjectMapper`.

## 7. Erros

Resposta da API fora de 2xx vira uma exceção com classe própria (pacote
`br.com.parcelecart.sdk.exception`). Todas herdam de `ParceleCartException`,
que é unchecked (`RuntimeException`).

| Classe | Quando | `getStatus()` |
|---|---|---|
| `BadRequestException` | Dados recusados pela API | 400 |
| `AuthenticationException` | Credenciais inválidas | 401 |
| `NotFoundException` | Recurso não existe | 404 |
| `ConnectionException` | Sem resposta: rede ou tempo esgotado | 0 |
| `ParceleCartException` | Qualquer outro status | o da resposta |

Toda exceção traz `getStatus()`, `getMessages()` (a lista de mensagens da
API), `getPath()` (a rota informada pela API, quando houver) e `getBody()` (o
corpo da resposta). A mensagem segue o formato
`ParceleCart respondeu 400: <mensagens separadas por "; ">`.

```java
import br.com.parcelecart.sdk.exception.AuthenticationException;
import br.com.parcelecart.sdk.exception.BadRequestException;
import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.exception.ParceleCartException;

try {
    parcelecart.paymentLinks().create(request);
} catch (BadRequestException e) {
    System.err.println("Corrija os dados: " + e.getMessages()); // lista de mensagens da API
} catch (AuthenticationException e) {
    System.err.println("Confira o clientId e o clientSecret");
} catch (ConnectionException e) {
    System.err.println("Sem resposta da ParceleCart; tente de novo mais tarde");
} catch (ParceleCartException e) {
    System.err.println(e.getStatus() + " " + e.getMessage());
}
```

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `getStatus()` e `getMessage()`. Exceção só quando a API não
aceitou o pedido.

Os erros nunca trazem o token, o `clientSecret` nem os dados do cartão. Se a
API ecoar um número de cartão na mensagem, ele aparece mascarado
(`****1111`).

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo. Por exemplo, `PaymentLink.getValueLiquid()` volta **em reais** |
| Tipos dos valores | `BigDecimal` onde a documentação diz `number`; `Integer` onde diz `integer` |
| Datas | Texto `AAAA-MM-DD` (`String`) |
| Horas | Texto `HH:mm:ss` (`String`) |
| Status do link | `PENDENTE`, `PROCESSANDO`, `PAGO`, `EXPIRADO`, `CANCELADO`, `ESTORNADA` |
| Status da venda | `PENDENTE`, `CONFIRMADA`, `DESFEITA`, `NEGADA`, `ESTORNADA` |

## 9. Segurança

- Credenciais só em variável de ambiente ou cofre de segredos.
- O SDK roda **só no servidor**. A cobrança de cartão (`payWithCreditCard`)
  recebe o número do cartão: chame só do seu backend e não registre o corpo
  da requisição em log.
- O token fica só em memória, dentro do cliente.
- O `toString()` do cliente e dos modelos não mostra segredo, token nem dados
  do cartão (aparecem como `***`).
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

Precisa de JDK 11 ou mais novo. O Maven vem pelo wrapper (`./mvnw`); não é
preciso instalar.

```bash
./mvnw verify                               # compila, confere o Javadoc e roda os testes sem rede (U01–U17)
./mvnw install                              # instala no repositório Maven local (~/.m2)
node scripts/generate-models.mjs            # regenera os modelos a partir de ../openapi/openapi.json
node scripts/generate-models.mjs --check    # só confere se os modelos estão em dia (roda no CI)
```

Os modelos gerados ficam versionados em
`src/main/java/br/com/parcelecart/sdk/model/`, para o build não depender do
Node. Não edite esses arquivos à mão: mude o gerador ou o `openapi.json`.

Cenários contra a API (E01–E18), descritos em
[`../scenarios/README.md`](../scenarios/README.md):

```bash
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  ./mvnw -Pe2e verify
```

Sem as variáveis, os cenários aparecem como pulados e nada é chamado.

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
