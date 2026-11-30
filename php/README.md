# ParceleCart SDK para PHP

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em PHP: links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos,
vendas, recebíveis e simulador de taxas.

- Login e renovação do token automáticos.
- Modelos tipados do que você envia e do que recebe, com as descrições da
  documentação no PHPDoc (o editor mostra; o PHPStan confere).
- Erros com classe própria (`BadRequestException`, `AuthenticationException`…).
- PHP 7.4 a 8.4, sem dependências: só as extensões `curl` e `json`.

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

- PHP **7.4 ou mais novo** (testado do 7.4 ao 8.4).
- Extensões `curl` e `json` (vêm ligadas na maioria das hospedagens).
- Credenciais de integrador da ParceleCart: `clientId` e `clientSecret`.
- Uso **só no servidor**. O SDK manda o seu segredo e, na cobrança de cartão,
  os dados do cartão: nunca exponha essas chamadas no navegador.

## 2. Instalação

**Com Composer.** Acrescente o bloco `repositories` ao `composer.json` do seu
projeto:

```json
{
    "repositories": [
        {
            "type": "package",
            "package": {
                "name": "parcelecart/sdk",
                "version": "0.1.0",
                "dist": {
                    "url": "https://github.com/parcele-cart/sdk/releases/download/php-v0.1.0/parcelecart-sdk-php-0.1.0.zip",
                    "type": "zip"
                },
                "require": {
                    "php": ">=7.4",
                    "ext-curl": "*",
                    "ext-json": "*"
                },
                "autoload": {
                    "psr-4": {
                        "ParceleCart\\Sdk\\": "src/"
                    }
                }
            }
        }
    ]
}
```

E instale:

```bash
composer require parcelecart/sdk:0.1.0
```

```php
require __DIR__ . '/vendor/autoload.php';
```

> O bloco `repositories` é obrigatório: o pacote é distribuído pelas
> [Releases do GitHub](https://github.com/parcele-cart/sdk/releases), não pelo
> Packagist. Sem ele, o Composer procura `parcelecart/sdk` no Packagist. Para
> atualizar, troque a versão no bloco (em `version` e nas duas posições do
> link) e rode `composer require parcelecart/sdk:<nova versão>`. O namespace
> continua o mesmo: `ParceleCart\Sdk`.

**Sem Composer** (hospedagem sem terminal): baixe o
[`parcelecart-sdk-php-0.1.0.zip`](https://github.com/parcele-cart/sdk/releases/download/php-v0.1.0/parcelecart-sdk-php-0.1.0.zip),
descompacte numa pasta `parcelecart-sdk` dentro do seu projeto e use o autoload
que vem com ele.

```php
require __DIR__ . '/parcelecart-sdk/autoload.php';
```

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bash
PARCELECART_CLIENT_ID=seu-client-id
PARCELECART_CLIENT_SECRET=seu-client-secret
```

**Passo 2.** Crie o cliente:

```php
use ParceleCart\Sdk\ParceleCart;

$parcelecart = new ParceleCart([
    'clientId' => (string) getenv('PARCELECART_CLIENT_ID'),
    'clientSecret' => (string) getenv('PARCELECART_CLIENT_SECRET'),
    'environment' => 'sandbox', // troque para 'production' quando for ao ar
]);
```

**Passo 3.** Crie seu primeiro link de pagamento:

```php
$link = $parcelecart->paymentLinks()->create([
    'valueLiquid' => 15075, // R$ 150,75 em centavos
    'expirationDate' => '2026-12-31',
    'orders' => [['orderIds' => ['PEDIDO-123']]],
]);

echo $link->paymentUrl; // envie esta URL para o seu cliente pagar
```

Pronto. O login aconteceu sozinho na primeira chamada, e o token é renovado
quando precisa.

### Onde vai o token?

Você **não passa o token** em nenhum método. O cliente cuida disso:

1. Na primeira chamada, faz `POST /v1/auth/login` com o seu `clientId` e
   `clientSecret` e guarda o token (em memória, por padrão).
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

Na segunda chamada com o mesmo cliente, o login não se repete: o mesmo token
é reaproveitado. Por isso, crie o cliente **uma vez** por requisição (ou por
processo, num worker) e use em todo o código.

Se quiser controlar o token por conta própria, `$parcelecart->auth()->login(...)`
e `$parcelecart->auth()->refreshToken(...)` também estão disponíveis.

### PHP-FPM: reaproveitar o token entre requisições

No PHP-FPM (Apache, Nginx, hospedagem comum) cada requisição web começa do
zero: o cliente é criado de novo e o token em memória se perde. Resultado: um
login por página. Funciona, mas é lento e gasta chamadas.

Para reaproveitar o token entre requisições, guarde-o num arquivo com o
`FileTokenStore`:

```php
use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Token\FileTokenStore;

$parcelecart = new ParceleCart([
    'clientId' => (string) getenv('PARCELECART_CLIENT_ID'),
    'clientSecret' => (string) getenv('PARCELECART_CLIENT_SECRET'),
    'environment' => 'production',
    'tokenStore' => new FileTokenStore('/var/lib/minha-loja/parcelecart-token.json'),
]);
```

Cuidados com o arquivo:

- Ele guarda o **token** (não o `clientSecret`). Quem ler o arquivo pode chamar
  a API em seu nome até o token vencer (até 240 minutos).
- Use uma pasta **fora da pasta pública do site**. O SDK recusa um caminho
  dentro do `DOCUMENT_ROOT`.
- O arquivo nasce com permissão `0600` (só o usuário do PHP lê), sem passar
  nem por um instante pela permissão padrão. Em hospedagem compartilhada,
  confira também a permissão da pasta.
- Vários processos ao mesmo tempo: quando o token vence, **um** faz o login e
  os outros esperam e reaproveitam o token novo (trava no arquivo
  `<caminho>.lock`, criado ao lado). Se esse login falhar, quem estava
  esperando recebe o mesmo erro, sem fazer outro login.

Já usa Redis, APCu ou um cache PSR-16? Implemente a `TokenStoreInterface`
(três métodos) em cima dele. Para ter também o login único entre processos,
implemente a `SharedTokenStoreInterface` (com uma trava do seu cache); sem
ela, cada processo faz o próprio login quando o token vence.

```php
use ParceleCart\Sdk\Token\AccessToken;
use ParceleCart\Sdk\Token\TokenStoreInterface;
use Psr\SimpleCache\CacheInterface;

final class CacheTokenStore implements TokenStoreInterface
{
    private CacheInterface $cache;

    public function __construct(CacheInterface $cache)
    {
        $this->cache = $cache;
    }

    public function get(string $key): ?AccessToken
    {
        $token = $this->cache->get($key);
        return $token instanceof AccessToken ? $token : null;
    }

    public function set(string $key, AccessToken $token): void
    {
        $this->cache->set($key, $token, max(1, $token->getExpiresAt() - time()));
    }

    public function delete(string $key): void
    {
        $this->cache->delete($key);
    }
}
```

A chave já vem pronta (só letras, números e `_`) e muda com o endereço da API e
o `clientId`.

## 4. Configuração

| Opção | Obrigatória | Padrão | O que faz |
|---|---|---|---|
| `clientId` | sim | | Credencial do integrador |
| `clientSecret` | sim | | Segredo do integrador |
| `environment` | sim* | | `'sandbox'` ou `'production'` (ou `Environment::SANDBOX`/`PRODUCTION`) |
| `baseUrl` | não | | Outro endereço da API (*substitui o `environment`) |
| `timeout` | não | `30` | Tempo máximo de cada chamada, em **segundos** (aceita fração: `2.5`) |
| `maxRetries` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 |
| `transport` | não | `CurlTransport` | Outro cliente HTTP (implemente `TransportInterface`; por exemplo, um adaptador PSR-18) |
| `tokenStore` | não | `InMemoryTokenStore` | Onde guardar o token (veja [PHP-FPM](#php-fpm-reaproveitar-o-token-entre-requisições)) |

| Ambiente | Endereço |
|---|---|
| `sandbox` | `https://api-sandbox.parcelecart.com.br` |
| `production` | `https://api.parcelecart.com.br` |

Opção faltando, inválida ou com nome errado (`clientSecrete`) lança
`InvalidArgumentException` na hora de criar o cliente, antes de qualquer
chamada.

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes.

O `CurlTransport` sempre verifica o certificado TLS. Se a sua hospedagem não
tem a cadeia de certificados configurada no PHP, aponte o arquivo:

```php
use ParceleCart\Sdk\Http\CurlTransport;

$parcelecart = new ParceleCart([
    // ...
    'transport' => new CurlTransport(['caBundle' => '/caminho/cacert.pem', 'connectTimeout' => 5]),
]);
```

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

Todo método que envia dados aceita **array** (como abaixo) ou o **objeto** do
modelo (veja [Tipos](#6-tipos)). A resposta é sempre um objeto.

### Links de pagamento

```php
use ParceleCart\Sdk\Model\DateType;
use ParceleCart\Sdk\Model\LinkMethod;

// Criar, liberando só Pix e cartão no checkout
$link = $parcelecart->paymentLinks()->create([
    'valueLiquid' => 10000, // R$ 100,00
    'expirationDate' => '2026-12-31',
    'orders' => [['orderIds' => ['PEDIDO-123'], 'description' => 'Assinatura de dezembro']],
    'availableLinkMethods' => [LinkMethod::PIX_QR_CODE, LinkMethod::CARD],
    'urlRedirect' => 'https://sualoja.com.br/obrigado',
    'notifications' => ['email' => ['to' => ['cliente@exemplo.com']]],
]);

// Consultar (com pedidos e tentativas de pagamento)
$detail = $parcelecart->paymentLinks()->get($link->id);
echo $detail->status; // 'PENDENTE', 'PAGO', 'CANCELADO'…

// Listar os criados em setembro, mais novos primeiro
$page = $parcelecart->paymentLinks()->list([
    'dateType' => DateType::CREATION,
    'startDate' => '2026-09-01',
    'endDate' => '2026-09-30',
    'startTime' => '00:00:00',
    'endTime' => '23:59:59',
    'orderField' => 'createdAt',
    'orderOrientation' => 'DESC',
    'page' => 1,
    'limit' => 20,
]);
foreach ($page->edges ?? [] as $edge) {
    echo $edge->node->id, ' ', $edge->node->status, PHP_EOL;
}
var_dump($page->pageInfo->hasNextPage);

// Comprovante de um link pago
$receipt = $parcelecart->paymentLinks()->getReceiptPdf($link->id);
echo $receipt->urlPdf;

// Cancelar um link pendente
$parcelecart->paymentLinks()->cancel($link->id);
```

### Cobranças

```php
use ParceleCart\Sdk\Model\CreditCardChargeResultStatus;

// Pix QR Code: cria o link e devolve o copia e cola
$pix = $parcelecart->charges()->generatePixQrCode([
    'paymentLink' => ['expirationDate' => '2026-12-31', 'valueLiquid' => 5000, 'orders' => [['orderIds' => ['PEDIDO-124']]]],
]);
echo $pix->pixQrCode->emv;             // código copia e cola
echo $pix->pixQrCode->qrcode->base64;  // imagem do QR Code

// Cartão de crédito: cria o link e cobra numa chamada só
$charge = $parcelecart->charges()->payWithCreditCard([
    'customer' => ['name' => 'Maria Silva', 'email' => 'maria@exemplo.com', 'document' => '12345678909'],
    'payment' => ['paymentMethod' => 'CREDIT_CARD', 'installment' => 3],
    'cardInfo' => ['number' => '4761120000000148', 'holderName' => 'MARIA SILVA', 'month' => 12, 'year' => 2034, 'cvv' => '111'],
    'paymentLink' => ['valueBrute' => 30000, 'orders' => [['orderIds' => ['PEDIDO-125']]], 'expirationDate' => '2026-12-31'],
]);
if ($charge->status === CreditCardChargeResultStatus::PAGO) {
    // aprovado
} else {
    echo $charge->message; // motivo, em texto amigável
}

// Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
$bolepix = $parcelecart->charges()->createBoletoPix([
    'customer' => ['name' => 'Maria Silva', 'email' => 'maria@exemplo.com', 'document' => '12345678909'],
    'payment' => [
        'dueDate' => '2026-12-20',
        'valueLiquid' => 25000,
        'orders' => [['orderIds' => ['PEDIDO-126']]],
        'showPixOnPDF' => true,
        'showDocument' => true,
        'showImagesBase64' => false,
    ],
]);
echo $bolepix->paymentLink->chargeDocument->urlPdf;
```

### Pedidos, vendas, recebíveis e simulador

```php
use ParceleCart\Sdk\Model\SaleStatus;
use ParceleCart\Sdk\Model\TypeAllocated;

// Associar pedidos a um link (PAYMENTS) ou a uma venda (SALES)
$parcelecart->orders()->upsert([
    'idTypeAllocated' => $link->id,
    'typeAllocated' => TypeAllocated::PAYMENTS,
    'orders' => [['orderIds' => ['PEDIDO-123', 'PEDIDO-123-B']]],
]);

// Vendas de um período e o detalhe de uma venda
$sales = $parcelecart->sales()->list([
    'startDate' => '2026-09-01',
    'endDate' => '2026-09-30',
    'startTime' => '00:00:00',
    'endTime' => '23:59:59',
    'status' => SaleStatus::CONFIRMADA,
]);
$sale = $parcelecart->sales()->get($sales->edges[0]->node->id);

// Recebíveis: aceita número ou texto (9 vira "09")
$month = $parcelecart->receivables()->getMonthly(2026, 9);  // lista: um item por dia
$day = $parcelecart->receivables()->getDaily(2026, 9, 2);

// Simulador: condições para R$ 100,00
$fees = $parcelecart->simulator()->consultPaymentFees(['value' => 10000, 'typeOut' => 'CENTS']);
foreach ($fees->CREDIT_CARD ?? [] as $condition) {
    echo "{$condition->installment}x de {$condition->installment_amount}", PHP_EOL;
}
```

## 6. Tipos

Cada estrutura da documentação vira uma classe em `ParceleCart\Sdk\Model`,
gerada a partir do contrato da API:

- Propriedades públicas com o **mesmo nome** dos campos da API
  (`valueLiquid`, `fee_tr`, `CREDIT_CARD`), tipadas e com a descrição da
  documentação no PHPDoc.
- Respostas sempre chegam como objeto: `$link->status`, `$detail->orders[0]->orderIds`.
- Listas de valores fixos viram classes de constantes: `PaymentLinkStatus::PAGO`,
  `LinkMethod::CARD`, `TypeAllocated::SALES`.

Para enviar, use array (mais curto) ou objeto (o editor completa os campos):

```php
use ParceleCart\Sdk\Model\OrderInput;
use ParceleCart\Sdk\Model\PaymentLinkRequest;

$order = new OrderInput();
$order->orderIds = ['PEDIDO-1'];

$request = new PaymentLinkRequest();
$request->valueLiquid = 10000;
$request->expirationDate = '2026-12-31';
$request->orders = [$order];

$link = $parcelecart->paymentLinks()->create($request);
```

Com [PHPStan](https://phpstan.org), os erros aparecem antes de
rodar:

```php
$parcelecart->paymentLinks()->create(['valueLiquid' => 100, 'expirationDate' => '2026-12-31']);
// ✗ falta 'orders'

if ($link->status === 'APROVADO') {}
// ✗ 'APROVADO' não é um status de link

$parcelecart->orders()->upsert(['idTypeAllocated' => 'x', 'typeAllocated' => 'LINK']);
// ✗ só 'PAYMENTS' ou 'SALES'

$request->desconto = 10;
// ✗ campo que não existe
```

Na forma em array, o PHPStan não aponta uma chave **a mais** (com um nome
errado, por exemplo); no objeto, aponta. A API recusa o que não conhece.

Os tipos seguem a documentação. Na resposta, todo campo pode vir `null` (a
documentação não garante a presença): trate o caso de não virem. Campo novo
que a API passe a devolver é ignorado, e valor novo numa lista fixa (um
status novo, por exemplo) chega como texto, sem erro.

Tipos úteis: `PaymentLinkRequest`, `PaymentLink`, `PaymentLinkDetail`,
`ListPaymentLinksParams`, `CreditCardChargeRequest`, `CreditCardChargeResult`,
`PixQrCodeRequest`, `PixQrCodeResult`, `BoletoPixRequest`, `BolepixResult`,
`OrderUpsertRequest`, `ListSalesParams`, `SaleDetail`, `ReceivableDaily`,
`ReceivableMonthlyItem`, `FeeSimulationResult`, `PaymentLinkStatus`, `SaleStatus`.

Todo modelo tem `fromArray()` e `toArray()` (este omite os campos nulos) e
vira JSON com `json_encode()`.

## 7. Erros

Resposta da API fora de 2xx vira uma exceção com classe própria. Todas herdam
de `ParceleCartException` (namespace `ParceleCart\Sdk\Exception`).

| Classe | Quando | `getStatus()` |
|---|---|---|
| `BadRequestException` | Dados recusados pela API | 400 |
| `AuthenticationException` | Credenciais inválidas | 401 |
| `NotFoundException` | Recurso não existe | 404 |
| `ConnectionException` | Sem resposta: rede ou tempo esgotado | 0 |
| `ParceleCartException` | Qualquer outro status | o da resposta |

```php
use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Exception\ParceleCartException;

try {
    $parcelecart->paymentLinks()->create($request);
} catch (BadRequestException $error) {
    echo 'Corrija os dados: ', implode('; ', $error->getMessages()); // lista de mensagens da API
} catch (AuthenticationException $error) {
    echo 'Confira o clientId e o clientSecret';
} catch (ConnectionException $error) {
    echo 'Sem resposta da ParceleCart; tente de novo mais tarde';
} catch (ParceleCartException $error) {
    echo $error->getStatus(), ' ', $error->getMessage();
}
```

Além de `getStatus()` e `getMessages()`, toda exceção tem `getPath()` (a rota
informada pela API) e `getBody()` (o corpo da resposta de erro).

Também viram `ParceleCartException`: redirecionamento (3xx), que o SDK nunca
segue (seguir reenviaria o corpo, com o cartão ou o segredo, para outro
endereço), e resposta 2xx que não é JSON (sem o corpo na exceção). Id `.` ou
`..` é recusado com `InvalidArgumentException` antes da chamada.

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `status` e `message`. Exceção só quando a API não aceitou o pedido.

As exceções nunca trazem o token, o `clientSecret` nem os dados do cartão
(nem na pilha de chamadas que aparece em `var_dump()` ou `print_r()`).

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo. Por exemplo, `PaymentLink::$valueLiquid` volta **em reais** (`150.75`) |
| Datas | Texto `AAAA-MM-DD` |
| Horas | Texto `HH:mm:ss` |
| Status do link | `PENDENTE`, `PROCESSANDO`, `PAGO`, `EXPIRADO`, `CANCELADO`, `ESTORNADA` |
| Status da venda | `PENDENTE`, `CONFIRMADA`, `DESFEITA`, `NEGADA`, `ESTORNADA` |

## 9. Segurança

- Credenciais só em variável de ambiente ou cofre de segredos.
- O SDK roda **só no servidor**. A cobrança de cartão recebe o número do
  cartão: não registre o corpo da requisição em log.
- O token fica em memória, dentro do cliente, a não ser que você escolha um
  `tokenStore` (veja os cuidados em
  [PHP-FPM](#php-fpm-reaproveitar-o-token-entre-requisições)).
- `var_dump()` e `print_r()` do cliente, das exceções e dos modelos de cartão
  e login escondem segredo, token e dados do cartão. O cliente não pode ser
  serializado (não guarde em sessão nem em cache).
- Em produção, deixe `zend.exception_ignore_args = On` no `php.ini` (padrão do
  `php.ini-production`): a pilha das exceções do seu código não guarda os
  argumentos das funções.
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

```bash
composer install
php scripts/generate-models.php          # regenera src/Model a partir de ../openapi/openapi.json
php scripts/generate-models.php --check  # confere se src/Model está em dia (a CI roda)
php scripts/lint.php                     # php -l em tudo e recusa recursos do PHP 8
vendor/bin/phpunit                       # testes sem rede (U01–U18)
vendor/bin/phpstan analyse               # nível máximo, como PHP 7.4; inclui o teste de tipos
```

- O teste de tipos (U18) é `tests/types-check.php`: cada uso errado vem
  precedido de `// @phpstan-ignore-next-line`. Se a tipagem ficar frouxa, a
  linha deixa de dar erro e o PHPStan quebra (`reportUnmatchedIgnoredErrors`).
- Os modelos são gerados por `scripts/generate-models.php` (sem dependências) e
  ficam versionados. Não edite `src/Model` à mão.
- O `composer.lock` não é versionado (é uma biblioteca); a CI testa do PHP 7.4
  ao 8.4 (`../.github/workflows/php.yml`).
- A versão fica em `ParceleCart::VERSION` (vai no `User-Agent`). O
  `composer.json` não tem `version`: a release confere a tag `php-vX.Y.Z` com
  `ParceleCart::VERSION`.

Cenários contra a API (E01–E18), descritos em
[`../scenarios/README.md`](../scenarios/README.md):

```bash
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  vendor/bin/phpunit --group e2e
```

Sem as variáveis, os cenários aparecem como pulados e nada é chamado.

### Publicação

A tag `php-vX.Y.Z` (igual a `ParceleCart::VERSION`) dispara o workflow
`../.github/workflows/php-release.yml`, que roda os testes e anexa o
`parcelecart-sdk-php-X.Y.Z.zip` a uma Release do GitHub. O pacote não vai para o
Packagist: quem instala declara o repositório do tipo `package` (seção 2).

O `.zip` é gerado com `git archive` da pasta `php/`, com o `composer.json` na
raiz e o `LICENSE`. O `.gitattributes` tira `tests/`, `scripts/` e as
configurações de desenvolvimento.

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
