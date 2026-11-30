# Contrato comum dos SDKs

Regras que valem para **todas** as linguagens deste repositório (`node/`,
`java/`, `csharp/`, `python/`, `php/`, `delphi/`). Quando uma regra mudar, muda aqui primeiro e
depois em todas as linguagens, no mesmo PR.

Onde a linguagem tem convenção própria, vale a convenção: `create` vira
`CreateAsync`/`Create` no C# e `CreateLink` no Delphi (`Create` é o construtor), e os métodos ficam em
`snake_case` no Python (`pay_with_credit_card`);
`valueLiquid` vira `ValueLiquid` no C# e `getValueLiquid()` no Java. O nome no
JSON é sempre o da API.

## Fonte

- `openapi/openapi.json` é a fonte da verdade. É uma cópia do `openapi.json` do
  repositório `docs-api-rest` (o que publica o docs.parcelecart.com.br).
- O SDK cobre **só as rotas da documentação pública** (16 operações).
- Rota nova no SDK só depois de entrar na documentação.

## Idioma

| O quê | Idioma |
|---|---|
| Código (classes, métodos, variáveis) | Inglês |
| Comentários, JSDoc, Javadoc | Português (pt-BR) |
| README, exemplos, mensagens de erro do SDK | Português (pt-BR) |

## Nomes e valores

- Campos com **o mesmo nome da API** (`valueLiquid`, `valueBrute`,
  `idPaymentLink`…). O SDK não renomeia nada.
- Valores na **mesma unidade da API**: centavos onde a documentação diz
  centavos.
- Datas e horas como **texto**, no formato da documentação (`AAAA-MM-DD`,
  `HH:mm:ss`).
- Campo desconhecido na resposta é ignorado (a API pode crescer sem quebrar o
  SDK).

## Cliente

| Opção | Obrigatória | Padrão | Observação |
|---|---|---|---|
| `clientId` | sim | | Credencial do integrador |
| `clientSecret` | sim | | Nunca aparece em log, erro ou `toString` |
| `environment` | sim, ou `baseUrl` | | `sandbox` ou `production` |
| `baseUrl` | não | | Substitui o `environment` (testes, homologação interna) |
| `timeout` | não | 30 s | Por requisição |
| `maxRetries` | não | 2 | Só para `GET` (ver Retentativas) |

| Ambiente | URL |
|---|---|
| `sandbox` | `https://api-sandbox.parcelecart.com.br` |
| `production` | `https://api.parcelecart.com.br` |

## Autenticação

- O cliente faz o login sozinho (`POST /v1/auth/login` com `clientId` e
  `clientSecret`) na primeira chamada e guarda o token **em memória**.
- Validade: o `exp` do JWT, quando dá para ler; senão, 240 minutos.
- Faltando menos de 60 s para vencer, faz um login novo antes da chamada.
- Chamada que volta **401**: descarta o token, faz login de novo e repete a
  chamada **uma única vez**.
- Se o próprio login voltar 401, lança erro de autenticação (sem laço).
- Chamadas simultâneas compartilham o mesmo login (um login por vez).
- `auth.login` e `auth.refreshToken` também ficam expostos, para quem quiser
  controlar o token.

## Recursos e métodos

| Recurso | Método | Rota | Envia | Recebe |
|---|---|---|---|---|
| `auth` | `login` | `POST /v1/auth/login` | `AuthLoginRequest` | `AuthLoginResponse` |
| `auth` | `refreshToken` | `POST /v1/auth/refresh-token` | `RefreshTokenRequest` | `RefreshTokenResponse` |
| `paymentLinks` | `create` | `POST /v1/payment-link` | `PaymentLinkRequest` | `PaymentLink` |
| `paymentLinks` | `list` | `GET /v1/payment-link/list` | parâmetros de consulta | `PaymentLinkListResponse` |
| `paymentLinks` | `get` | `GET /v1/payment-link/{idLinkPayment}` | id | `PaymentLinkDetail` |
| `paymentLinks` | `getReceiptPdf` | `GET /v1/payment-link/receipt-pdf/{idPaymentLink}` | id | `ReceiptPdf` |
| `paymentLinks` | `cancel` | `POST /v1/payment-link/cancel/{id}` | id | `MessageResponse` |
| `charges` | `createBoletoPix` | `POST /v1/payment-link/add-payment-boleto-pix` | `BoletoPixRequest` | `BolepixResult` |
| `charges` | `generatePixQrCode` | `POST /v1/payment/pix-qrcode/generate` | `PixQrCodeRequest` | `PixQrCodeResult` |
| `charges` | `payWithCreditCard` | `POST /v1/payment/credit-card/pay` | `CreditCardChargeRequest` | `CreditCardChargeResult` |
| `orders` | `upsert` | `POST /v1/order` | `OrderUpsertRequest` | nada (corpo vazio) |
| `sales` | `list` | `GET /v1/sale/list` | parâmetros de consulta | `SaleListResponse` |
| `sales` | `get` | `GET /v1/sale/{id}` | id | `SaleDetail` |
| `receivables` | `getDaily` | `GET /v1/receivable/date/{year}/{month}/{day}` | ano, mês, dia | `ReceivableDaily` |
| `receivables` | `getMonthly` | `GET /v1/receivable/{year}/{month}` | ano, mês | `ReceivableMonthly` (lista) |
| `simulator` | `consultPaymentFees` | `POST /v1/simulator/consult-payment-fees` | `FeeSimulationRequest` | `FeeSimulationResult` |

- Parâmetros de consulta: os mesmos nomes da documentação; vazio não vai na URL.
- Parâmetros de caminho: sempre codificados para URL.

## Erros

- Resposta 2xx: devolve o corpo. Resultado de negócio no corpo (status da
  cobrança, `errors` do Pix) **é devolvido, não lançado**.
- Resposta fora de 2xx: lança erro.

| Situação | Node | Java | C# | Python | PHP | Delphi |
|---|---|---|---|---|---|---|
| Base de todos | `ParceleCartError` | `ParceleCartException` | `ParceleCartException` | `ParceleCartError` | `ParceleCartException` | `EParceleCart` |
| 400 | `BadRequestError` | `BadRequestException` | `BadRequestException` | `BadRequestError` | `BadRequestException` | `EParceleCartBadRequest` |
| 401 | `AuthenticationError` | `AuthenticationException` | `AuthenticationException` | `AuthenticationError` | `AuthenticationException` | `EParceleCartAuthentication` |
| 404 | `NotFoundError` | `NotFoundException` | `NotFoundException` | `NotFoundError` | `NotFoundException` | `EParceleCartNotFound` |
| Rede ou tempo esgotado | `ConnectionError` | `ConnectionException` | `ConnectionException` | `ParceleCartConnectionError` | `ConnectionException` | `EParceleCartConnection` |

- Todo erro traz: `status` (HTTP; 0 quando não houve resposta), `messages`
  (lista do `ApiError.message`; aceita texto solto), `path` e o corpo bruto.
- Mensagem: `ParceleCart respondeu 400: <mensagens separadas por "; ">`.
- **Nunca** colocar o corpo da requisição (dados de cartão), o token ou o
  `clientSecret` em erro, log ou `toString`.

## Transporte seguro

Regras que saíram da revisão independente (30/11/2026) e valem para todas as
linguagens:

- **Nunca seguir redirecionamento.** Um 3xx vira erro com o status dele. Seguir
  reenviaria o corpo (dados do cartão, `clientSecret`) para outro endereço.
- **O `timeout` vale para a chamada inteira**, inclusive a leitura do corpo,
  não só até chegarem os cabeçalhos.
- **Login com falha também é compartilhado:** chamadas simultâneas esperando o
  mesmo login recebem o mesmo erro, sem um login por chamada.
- **Id `.` ou `..` é recusado** antes da chamada (mudaria a rota).
- **Resposta 2xx que não é JSON** vira erro **sem** o corpo (no login, ele
  poderia trazer o token). Corpo vazio ou só com espaços conta como vazio.
- **Cenários E:** produção é reconhecida pelo **host** da URL (minúsculas, sem
  porta, sem ponto final), não por comparação de texto.

## Retentativas

- Só `GET`: em erro de rede, 429, 502, 503 e 504. Espera 0,5 s e depois 1 s
  (com variação aleatória).
- `POST` **nunca** é repetido (exceto o único reenvio depois do 401), para não
  cobrar duas vezes.

## Cabeçalhos

| Cabeçalho | Valor |
|---|---|
| `Authorization` | `Bearer <token>` |
| `Content-Type` | `application/json` (quando há corpo) |
| `Accept` | `application/json` |
| `User-Agent` | `parcelecart-sdk-<linguagem>/<versão>` (`node`, `java`, `csharp`, `python`, `php`, `delphi`) |

## Testes

Sem rede: servidor ou transporte HTTP falsos, com as respostas de `fixtures/`.
Os IDs e o detalhe de cada cenário estão em
[`scenarios/README.md`](scenarios/README.md). Cada linguagem cobre pelo menos:

1. Login na primeira chamada e `Authorization: Bearer` no recurso.
2. Token reaproveitado na segunda chamada.
3. 401 no recurso: novo login e uma única repetição.
4. 401 no login: erro de autenticação, sem laço.
5. 400: erro com as mensagens da API.
6. `GET` repetido em 503; `POST` não repetido em 503.
7. Parâmetros de consulta e de caminho montados certo.
8. `orders.upsert` com corpo vazio.
9. Número do cartão nunca aparece na mensagem de erro.

## Versões e publicação

| Linguagem | Pacote | Tag |
|---|---|---|
| Node | `@parcelecart/sdk` (.tgz anexado à Release do GitHub pelo workflow `node-release.yml`; não vai para o npm) | `node-vX.Y.Z` |
| Java | `br.com.parcelecart:parcelecart-sdk`, pacote `br.com.parcelecart.sdk` (.jar e .pom anexados à Release do GitHub pelo workflow `java-release.yml`; não vai para o Maven Central) | `java-vX.Y.Z` |
| C# / VB.NET | `ParceleCart.Sdk`, `netstandard2.0`, `net462`, `net8.0` e `net10.0` (.nupkg anexado à Release do GitHub pelo workflow `csharp-release.yml`; não vai para o nuget.org) | `csharp-vX.Y.Z` |
| Python | `parcelecart`, Python 3.9+ (.whl e .tar.gz anexados à Release do GitHub pelo workflow `python-release.yml`; não vai para o PyPI) | `python-vX.Y.Z` |
| PHP | `parcelecart/sdk`, PHP 7.4+ (.zip anexado à Release do GitHub pelo workflow `php-release.yml`, instalado pelo Composer com repositório do tipo `package`; não vai para o Packagist) | `php-vX.Y.Z` |
| Delphi | Boss (`boss.json` na raiz, sem versão fixa) ou .zip das units anexado à Release do GitHub pelo workflow `delphi-release.yml` | `delphi-vX.Y.Z` |

- Versões independentes, SemVer.
- Nenhuma linguagem vai para registro público (npm, Maven Central, NuGet, PyPI,
  Packagist): a tag `<linguagem>-vX.Y.Z` dispara o workflow
  `<linguagem>-release.yml`, que confere a versão da tag com o manifesto, roda
  os testes e anexa os arquivos a uma Release do GitHub.
- **Todo o código fica neste repositório**, cada linguagem na sua pasta. Não
  existe outro repositório para editar.
- O Boss (Delphi) espera o `boss.json` na raiz e tags sem prefixo: com
  `delphi-vX.Y.Z`, o `boss install` não fixa versão (não validado).
- O Delphi não compila em CI gratuita: cada versão é validada por alguém com
  Delphi licenciado, seguindo `delphi/VALIDAR.md`.
