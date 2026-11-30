# ParceleCart SDK para Python

Biblioteca oficial para usar a [API da ParceleCart](https://docs.parcelecart.com.br)
em Python: links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos,
vendas, recebíveis e simulador de taxas.

- Login e renovação do token automáticos.
- Tipos completos do que você envia e do que recebe (`TypedDict`), com as
  descrições da documentação aparecendo no editor.
- Erros com classe própria (`BadRequestError`, `AuthenticationError`…).
- Sem dependências: usa só a biblioteca padrão do Python (`urllib`, `json`).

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

- Python **3.9 ou mais novo**.
- Credenciais de integrador da ParceleCart: `client_id` e `client_secret`.
- Uso **só no servidor**. O SDK manda o seu segredo e, na cobrança de cartão,
  os dados do cartão: nunca use em app de desktop ou celular distribuído ao
  cliente.

## 2. Instalação

```bash
pip install https://github.com/parcele-cart/sdk/releases/download/python-v0.1.0/parcelecart-0.1.0-py3-none-any.whl
# ou
poetry add https://github.com/parcele-cart/sdk/releases/download/python-v0.1.0/parcelecart-0.1.0-py3-none-any.whl
# ou
uv add https://github.com/parcele-cart/sdk/releases/download/python-v0.1.0/parcelecart-0.1.0-py3-none-any.whl
```

No `requirements.txt`:

```text
parcelecart @ https://github.com/parcele-cart/sdk/releases/download/python-v0.1.0/parcelecart-0.1.0-py3-none-any.whl
```

> O pacote é distribuído pelas [Releases do GitHub](https://github.com/parcele-cart/sdk/releases),
> não pelo PyPI. Para atualizar, troque a versão no link (nas duas posições) e rode
> o comando de novo. O `import` continua o mesmo: `from parcelecart import ParceleCart`.

Não instala nenhuma outra biblioteca.

## 3. Primeiros passos

**Passo 1.** Guarde as credenciais em variáveis de ambiente (nunca no código):

```bash
PARCELECART_CLIENT_ID=seu-client-id
PARCELECART_CLIENT_SECRET=seu-client-secret
```

**Passo 2.** Crie o cliente uma vez e reaproveite em toda a aplicação:

```python
import os
from parcelecart import ParceleCart

parcelecart = ParceleCart(
    client_id=os.environ["PARCELECART_CLIENT_ID"],
    client_secret=os.environ["PARCELECART_CLIENT_SECRET"],
    environment="sandbox",  # troque para "production" quando for ao ar
)
```

**Passo 3.** Crie seu primeiro link de pagamento:

```python
link = parcelecart.payment_links.create({
    "valueLiquid": 15075,  # R$ 150,75 em centavos
    "expirationDate": "2026-12-31",
    "orders": [{"orderIds": ["PEDIDO-123"]}],
})

print(link["paymentUrl"])  # envie esta URL para o seu cliente pagar
```

Pronto. O login aconteceu sozinho na primeira chamada, e o token é renovado
quando precisa.

O envio e a resposta são dicionários com **as mesmas chaves da API**
(`valueLiquid`, `paymentUrl`…). Os métodos ficam em `snake_case`
(`payment_links.create`, `charges.pay_with_credit_card`).

### Onde vai o token?

Você **não passa o token** em nenhum método. O cliente cuida disso:

1. Na primeira chamada, faz `POST /v1/auth/login` com o seu `client_id` e
   `client_secret` e guarda o token em memória.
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
Por isso, crie o cliente **uma vez** e use em toda a aplicação. Ele pode ser
usado por várias threads ao mesmo tempo: se várias chamadas precisarem de
login juntas, só uma faz o login e as outras esperam o token novo.

Se quiser controlar o token por conta própria, `parcelecart.auth.login(...)` e
`parcelecart.auth.refresh_token(...)` também estão disponíveis.

## 4. Configuração

Todas as opções são passadas por nome.

| Opção | Obrigatória | Padrão | O que faz |
|---|---|---|---|
| `client_id` | sim | | Credencial do integrador |
| `client_secret` | sim | | Segredo do integrador |
| `environment` | sim* | | `"sandbox"` ou `"production"` |
| `base_url` | não | | Outro endereço da API (*substitui o `environment`) |
| `timeout` | não | `30.0` | Tempo máximo de cada chamada, em **segundos** (conectar, enviar e receber a resposta inteira) |
| `max_retries` | não | `2` | Quantas vezes repetir uma **consulta** (`GET`) em falha de rede, 429, 502, 503 ou 504 |
| `transport` | não | `UrllibTransport()` | Outro transporte HTTP (por exemplo, em testes) |

| Ambiente | Endereço |
|---|---|
| `sandbox` | `https://api-sandbox.parcelecart.com.br` |
| `production` | `https://api.parcelecart.com.br` |

Criação e cobrança (`POST`) **nunca** são repetidas automaticamente, para não
cobrar duas vezes.

Opção faltando ou inválida gera `ValueError` (ou `TypeError`, se o tipo
estiver errado) na hora de criar o cliente, antes de qualquer chamada.

O transporte padrão usa `urllib` da biblioteca padrão, confere o certificado
TLS, respeita as variáveis de proxy do sistema (`HTTPS_PROXY`…), não segue
redirecionamentos e aplica o `timeout` à chamada inteira (um servidor lento
que manda a resposta aos poucos não segura a chamada além do prazo). Para usar outro, passe qualquer objeto com o método
`send(request: HttpRequest) -> HttpResponse` (veja `parcelecart.Transport`).

## 5. Exemplos por recurso

| Recurso | Métodos |
|---|---|
| `payment_links` | [`create`](#links-de-pagamento), [`list`](#links-de-pagamento), [`get`](#links-de-pagamento), [`get_receipt_pdf`](#links-de-pagamento), [`cancel`](#links-de-pagamento) |
| `charges` | [`generate_pix_qr_code`](#cobranças), [`pay_with_credit_card`](#cobranças), [`create_boleto_pix`](#cobranças) |
| `orders` | [`upsert`](#pedidos-vendas-recebíveis-e-simulador) |
| `sales` | [`list`](#pedidos-vendas-recebíveis-e-simulador), [`get`](#pedidos-vendas-recebíveis-e-simulador) |
| `receivables` | [`get_daily`](#pedidos-vendas-recebíveis-e-simulador), [`get_monthly`](#pedidos-vendas-recebíveis-e-simulador) |
| `simulator` | [`consult_payment_fees`](#pedidos-vendas-recebíveis-e-simulador) |
| `auth` | `login`, `refresh_token` (opcional: o cliente já cuida do token) |

### Links de pagamento

```python
# Criar, liberando só Pix e cartão no checkout
link = parcelecart.payment_links.create({
    "valueLiquid": 10000,  # R$ 100,00
    "expirationDate": "2026-12-31",
    "orders": [{"orderIds": ["PEDIDO-123"], "description": "Assinatura de dezembro"}],
    "availableLinkMethods": ["PIX_QR_CODE", "CARD"],
    "urlRedirect": "https://sualoja.com.br/obrigado",
    "notifications": {"email": {"to": ["cliente@exemplo.com"]}},
})

# Consultar (com pedidos e tentativas de pagamento)
detail = parcelecart.payment_links.get(link["id"])
print(detail.get("status"))  # 'PENDENTE', 'PAGO', 'CANCELADO'…

# Listar os criados em setembro, mais novos primeiro
page = parcelecart.payment_links.list({
    "dateType": "CREATION",
    "startDate": "2026-09-01",
    "endDate": "2026-09-30",
    "startTime": "00:00:00",
    "endTime": "23:59:59",
    "orderField": "createdAt",
    "orderOrientation": "DESC",
    "page": 1,
    "limit": 20,
})
for edge in page.get("edges", []):
    node = edge.get("node", {})
    print(node.get("id"), node.get("status"))
print(page.get("pageInfo", {}).get("hasNextPage"))

# Comprovante de um link pago
receipt = parcelecart.payment_links.get_receipt_pdf(link["id"])
print(receipt.get("urlPdf"))

# Cancelar um link pendente
parcelecart.payment_links.cancel(link["id"])
```

Filtros opcionais com valor `None` (ou texto vazio) ficam fora da URL.

### Cobranças

```python
# Pix QR Code: cria o link e devolve o copia e cola
pix = parcelecart.charges.generate_pix_qr_code({
    "paymentLink": {"expirationDate": "2026-12-31", "valueLiquid": 5000, "orders": [{"orderIds": ["PEDIDO-124"]}]},
})
print(pix.get("pixQrCode", {}).get("emv"))  # código copia e cola
print(pix.get("pixQrCode", {}).get("qrcode", {}).get("base64"))  # imagem do QR Code

# Cartão de crédito: cria o link e cobra numa chamada só
charge = parcelecart.charges.pay_with_credit_card({
    "customer": {"name": "Maria Silva", "email": "maria@exemplo.com", "document": "12345678909"},
    "payment": {"paymentMethod": "CREDIT_CARD", "installment": 3},
    "cardInfo": {"number": "4761120000000148", "holderName": "MARIA SILVA", "month": 12, "year": 2034, "cvv": "111"},
    "paymentLink": {"valueBrute": 30000, "orders": [{"orderIds": ["PEDIDO-125"]}], "expirationDate": "2026-12-31"},
})
if charge.get("status") == "PAGO":
    ...  # aprovado
else:
    print(charge.get("message"))  # motivo, em texto amigável

# Bolepix (boleto com Pix no PDF), mínimo de R$ 5,00
bolepix = parcelecart.charges.create_boleto_pix({
    "customer": {"name": "Maria Silva", "email": "maria@exemplo.com", "document": "12345678909"},
    "payment": {
        "dueDate": "2026-12-20",
        "valueLiquid": 25000,
        "orders": [{"orderIds": ["PEDIDO-126"]}],
        "showPixOnPDF": True,
        "showDocument": True,
        "showImagesBase64": False,
    },
})
print(bolepix.get("paymentLink", {}).get("chargeDocument", {}).get("urlPdf"))
```

### Pedidos, vendas, recebíveis e simulador

```python
# Associar pedidos a um link (PAYMENTS) ou a uma venda (SALES)
parcelecart.orders.upsert({
    "idTypeAllocated": link["id"],
    "typeAllocated": "PAYMENTS",
    "orders": [{"orderIds": ["PEDIDO-123", "PEDIDO-123-B"]}],
})

# Vendas de um período e o detalhe de uma venda
sales = parcelecart.sales.list({
    "startDate": "2026-09-01",
    "endDate": "2026-09-30",
    "startTime": "00:00:00",
    "endTime": "23:59:59",
    "status": "CONFIRMADA",
})
edges = sales.get("edges", [])
if edges:
    sale = parcelecart.sales.get(edges[0]["node"]["id"])

# Recebíveis: aceita número ou texto (9 vira "09")
month = parcelecart.receivables.get_monthly(2026, 9)
day = parcelecart.receivables.get_daily(2026, 9, 2)

# Simulador: condições para R$ 100,00
fees = parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})
print([f"{c.get('installment')}x de {c.get('installment_amount')}" for c in fees.get("CREDIT_CARD", [])])
```

## 6. Tipos

Todo método já sabe o que você envia e o que volta: os tipos são `TypedDict`
gerados do contrato da API, com as chaves exatamente como na API. No VS Code
(Pylance), no PyCharm e em outros editores, o autocompletar sugere as chaves
do dicionário e mostra a descrição de cada campo, a mesma da documentação.

```python
from parcelecart import PaymentLinkRequest, PaymentLink, PaymentLinkStatus

request: PaymentLinkRequest = {
    "valueLiquid": 10000,
    "expirationDate": "2026-12-31",
    "orders": [{"orderIds": ["PEDIDO-1"]}],
}
```

Com um verificador de tipos (`mypy` ou `pyright`), o erro aparece antes de
rodar:

```python
parcelecart.payment_links.create({"valueLiquid": 100, "expirationDate": "2026-12-31"})
# ✗ Missing key "orders" for TypedDict "PaymentLinkRequest"

if link.get("status") == "APROVADO": ...
# ✗ 'APROVADO' não é um status de link (com mypy --strict)

parcelecart.orders.upsert({"idTypeAllocated": "x", "typeAllocated": "LINK"})
# ✗ só "PAYMENTS" ou "SALES"
```

```bash
pip install mypy
mypy --strict seu_codigo.py
```

Os tipos seguem a documentação. Na resposta, campos que a documentação não
garante são opcionais: prefira `resposta.get("campo")` e trate o caso de não
virem. Campos que podem vir `null` aparecem como `Optional[...]`.

Os tipos são só para o editor e o verificador: em tempo de execução, envio e
resposta são `dict` comuns, e o SDK não confere os valores antes de enviar
(quem valida é a API, com `BadRequestError`).

Tipos úteis: `PaymentLinkRequest`, `PaymentLink`, `PaymentLinkDetail`,
`ListPaymentLinksParams`, `CreditCardChargeRequest`, `CreditCardChargeResult`,
`PixQrCodeRequest`, `PixQrCodeResult`, `BoletoPixRequest`, `BolepixResult`,
`OrderUpsertRequest`, `ListSalesParams`, `SaleDetail`, `ReceivableDaily`,
`ReceivableMonthly`, `FeeSimulationResult`, `PaymentLinkStatus`, `SaleStatus`.
Todos podem ser importados de `parcelecart` ou de `parcelecart.types`.

## 7. Erros

Resposta da API fora de 2xx vira uma exceção com classe própria. Todas herdam
de `ParceleCartError`.

| Classe | Quando | `status` |
|---|---|---|
| `BadRequestError` | Dados recusados pela API | 400 |
| `AuthenticationError` | Credenciais inválidas | 401 |
| `NotFoundError` | Recurso não existe | 404 |
| `ParceleCartConnectionError` | Sem resposta: rede ou tempo esgotado | 0 |
| `ParceleCartError` | Qualquer outro status | o da resposta |

```python
from parcelecart import (
    AuthenticationError,
    BadRequestError,
    ParceleCartConnectionError,
    ParceleCartError,
)

try:
    parcelecart.payment_links.create(request)
except BadRequestError as error:
    print("Corrija os dados:", error.messages)  # lista de mensagens da API
except AuthenticationError:
    print("Confira o client_id e o client_secret")
except ParceleCartConnectionError:
    print("Sem resposta da ParceleCart; tente de novo mais tarde")
except ParceleCartError as error:
    print(error.status, error)
```

Todo erro traz `status`, `messages` (lista), `path` (rota informada pela API)
e `body` (corpo da resposta). A mensagem segue o formato
`ParceleCart respondeu 400: <mensagens separadas por "; ">`.

**Cartão recusado não é exceção.** A cobrança volta normalmente, com o
resultado em `status` e `message`. Erro só quando a API não aceitou o pedido.

Os erros nunca trazem o token, o `client_secret` nem os dados do cartão.

## 8. Valores, datas e status

| Assunto | Regra |
|---|---|
| Valores no envio | Em **centavos** (`10000` = R$ 100,00) |
| Valores na resposta | Como a documentação diz em cada campo. Por exemplo, `PaymentLink["valueLiquid"]` volta **em reais** |
| Datas | Texto `AAAA-MM-DD` |
| Horas | Texto `HH:mm:ss` |
| Status do link | `PENDENTE`, `PROCESSANDO`, `PAGO`, `EXPIRADO`, `CANCELADO`, `ESTORNADA` |
| Status da venda | `PENDENTE`, `CONFIRMADA`, `DESFEITA`, `NEGADA`, `ESTORNADA` |

## 9. Segurança

- Credenciais só em variável de ambiente ou cofre de segredos.
- O SDK roda **só no servidor**. A cobrança de cartão recebe o número do
  cartão: não registre o corpo da requisição em log.
- O token fica só em memória, dentro do cliente. O `repr` do cliente não
  mostra o segredo nem o token.
- O transporte padrão confere o certificado TLS e não segue redirecionamentos,
  para o token não ir para outro endereço.
- Encontrou uma falha de segurança? Fale com o suporte da ParceleCart em vez de
  abrir uma issue pública.

---

## 10. Para quem mantém o SDK

```bash
python3 -m venv .venv
.venv/bin/pip install -r requirements-dev.txt

.venv/bin/python scripts/generate_types.py           # regenera src/parcelecart/types.py a partir de ../openapi/openapi.json
.venv/bin/python scripts/generate_types.py --check   # só confere (é o que a CI roda)
.venv/bin/mypy                                       # tipos do código e o teste de tipos (tests/typing_check.py)
.venv/bin/pytest                                     # testes sem rede (U01–U18)
.venv/bin/python -m build                            # gera dist/*.tar.gz e dist/*.whl
```

O gerador não tem dependências. Cada `# type: ignore[...]` em
`tests/typing_check.py` prova que o mypy recusa um envio errado; com
`--warn-unused-ignores`, se a tipagem ficar frouxa, a conferência quebra.

Cenários contra a API (E01–E18), descritos em
[`../scenarios/README.md`](../scenarios/README.md):

```bash
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  .venv/bin/pytest -m e2e
```

Sem as variáveis, os cenários aparecem como pulados e nada é chamado.

As regras comuns às linguagens estão em [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
