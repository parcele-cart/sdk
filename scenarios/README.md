# Cenários de teste

Como validar que os SDKs funcionam. São dois níveis, com os **mesmos IDs em
todas as linguagens** (Node, Java, C#, Python, PHP e Delphi), para comparar lado a lado.

| Nível | Onde roda | Precisa de credencial? | Quando |
|---|---|---|---|
| **Sem rede** (U) | Testes unitários, com respostas de `fixtures/` | Não | Todo PR (CI) |
| **Contra a API** (E) | Sandbox ou release-v2, chamadas reais | Sim | Antes de cada versão e depois de mudar a API |

---

## 1. Sem rede (U)

Seguem a seção "Testes" do [`CONTRIBUTING.md`](../CONTRIBUTING.md).

| ID | Cenário | Esperado |
|---|---|---|
| U01 | Primeira chamada | Faz login e manda `Authorization: Bearer` |
| U02 | Segunda chamada | Reaproveita o token (um login só) |
| U03 | Chamadas simultâneas | Um login só |
| U04 | 401 no recurso | Novo login e uma única repetição |
| U05 | 401 de novo depois do novo login | `AuthenticationError`, sem laço |
| U06 | 401 no próprio login | `AuthenticationError`, sem laço |
| U07 | Token perto de vencer (menos de 60 s) | Login novo antes da chamada |
| U08 | 400 | `BadRequestError` com as mensagens da API |
| U09 | 404 | `NotFoundError` |
| U10 | `GET` com 503 | Repete |
| U11 | `POST` com 503 | Não repete |
| U12 | Rede fora ou tempo esgotado | `ConnectionError`, `status` 0 |
| U13 | Parâmetros de consulta e de caminho | Mesmos nomes da documentação; vazios ficam de fora; caminho codificado |
| U14 | Recebíveis com número | `getDaily(2026, 9, 2)` → `/v1/receivable/date/2026/09/02` |
| U15 | `orders.upsert` | Envia o JSON e aceita corpo vazio |
| U16 | Erro na cobrança de cartão | Número do cartão, CVV e `clientSecret` não aparecem no erro |
| U17 | Opções inválidas | Erro claro antes de chamar a API |
| U18 | Tipagem (Node, Python e PHP) | Envio errado não passa na checagem de tipos (`node/test/types.check.ts`, `python/tests/typing_check.py` com mypy, `php/tests/types-check.php` com PHPStan) |
| UD01 | Acentuação (só Delphi) | "ção" e "Ç" sobrevivem ao envio e à leitura em UTF-8, do Delphi 7 ao 12 |
| UD02 | Vírgula decimal (só Delphi) | Com o Windows em português (vírgula), o valor continua `150.75` no JSON |
| UD03 | Guarda de produção pelo host (só Delphi) | `:443`, maiúsculas, ponto final e usuário na URL são reconhecidos como produção; `.evil.test` não |
| UD04 | Padrões da API (só Delphi) | `NewBoletoPixRequest` e `NewCreditCardChargeRequest` já vêm com os valores padrão da documentação |
| UW01–UW03 | WinHTTP real (só Delphi, opcional) | Com `PARCELECART_TEST_WINHTTP=1`, contra um httpbin: 307 não é seguido, resposta lenta respeita o tempo limite, `User-Agent` do SDK chega ao servidor |

---

## 2. Contra a API (E)

### Segurança da execução

- **Produção é recusada**, a não ser com `PARCELECART_E2E_ALLOW_PRODUCTION=1`.
  Mesmo assim, em produção só rodam os cenários marcados como "Produção: sim"
  (nada que gere cobrança no banco ou no cartão).
- Cartão (E16) e Bolepix (E18) só rodam se ligados de propósito, e **nunca em
  produção**.
- Todo pedido criado leva o prefixo `SDK-E2E-<linguagem>-<data e hora>`, para
  achar no banco.
- Todo link criado é **cancelado no fim**, mesmo se um cenário falhar.
- Credenciais só por variável de ambiente. Nunca no código, no relatório ou no
  chat.

### Variáveis

| Variável | Obrigatória | Exemplo |
|---|---|---|
| `PARCELECART_CLIENT_ID` | sim | |
| `PARCELECART_CLIENT_SECRET` | sim | |
| `PARCELECART_ENVIRONMENT` | uma das duas | `sandbox` |
| `PARCELECART_BASE_URL` | uma das duas | URL da release-v2 |
| `PARCELECART_E2E_ALLOW_PRODUCTION` | não | `1` |
| `PARCELECART_E2E_CARD` | não | `1` liga o E16 e o E17 |
| `PARCELECART_E2E_CARD_NUMBER`, `_HOLDER`, `_MONTH`, `_YEAR`, `_CVV` | com E16 | cartão de teste do ambiente |
| `PARCELECART_E2E_BOLEPIX` | não | `1` liga o E18 |
| `PARCELECART_E2E_DOCUMENT` | com E16 ou E18 | CPF de teste do pagador |

### Catálogo

| ID | Cenário | Passos | Esperado | Produção |
|---|---|---|---|---|
| E01 | Login válido | `auth.login` com as credenciais | Token JWT não vazio | sim |
| E02 | Login inválido | Cliente com segredo errado chama `sales.list` | `AuthenticationError`, status 401 | sim |
| E03 | Simulador de taxas | `simulator.consultPaymentFees` com R$ 100,00 em centavos | Lista de crédito com ao menos 1 parcela; débito e Pix presentes | sim |
| E04 | Criar link | `paymentLinks.create` de R$ 1,00, vence amanhã, Pix e cartão | `id`, `paymentUrl` e status `PENDENTE` | sim |
| E05 | Consultar link | `paymentLinks.get` do E04 | Mesmo `id`, status `PENDENTE`, pedido do E04 | sim |
| E06 | Listar links | `paymentLinks.list` por criação, hoje, mais novos primeiro | O link do E04 aparece | sim |
| E07 | Associar pedido | `orders.upsert` no link do E04, depois `get` | O pedido novo aparece no link | sim |
| E08 | Cancelar link | `paymentLinks.cancel` do E04, depois `get` | Mensagem de sucesso; status `CANCELADO` | sim |
| E09 | Link inexistente | `paymentLinks.get` com um UUID que não existe | `NotFoundError`, status 404 | sim |
| E10 | Dados inválidos | `paymentLinks.create` sem `orders` e com data inválida | `BadRequestError` com ao menos 1 mensagem | sim |
| E11 | Pix QR Code | `charges.generatePixQrCode` de R$ 1,00 | `idPaymentLink` e código copia e cola; o link é cancelado no fim | não |
| E12 | Listar vendas | `sales.list` dos últimos 7 dias | Resposta com `pageInfo` (pode vir sem vendas) | sim |
| E13 | Consultar venda | `sales.get` da primeira venda do E12 | Mesmo `id` (pulado se o E12 vier vazio) | sim |
| E14 | Recebíveis do mês | `receivables.getMonthly` do mês atual | Lista (um item por dia) | sim |
| E15 | Recebíveis do dia | `receivables.getDaily` de hoje | Objeto com cartão e Pix | sim |
| E16 | Cobrança no cartão | `charges.payWithCreditCard` de R$ 1,00 com o cartão de teste | `idPaymentLink` e status da cobrança | nunca |
| E17 | Comprovante | `paymentLinks.getReceiptPdf` do E16, se pago | `urlPdf` preenchida | nunca |
| E18 | Bolepix | `charges.createBoletoPix` de R$ 5,00 | Link e boleto gerados; o link é cancelado no fim | nunca |

"Hoje" e "amanhã" usam o fuso de São Paulo.

### Como rodar

```bash
# Node
cd node
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  npm run test:e2e

# Java
cd java
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  ./mvnw -Pe2e verify

# C#
cd csharp
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  dotnet test --filter Category=E2E

# Python
cd python
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  .venv/bin/pytest -m e2e

# PHP
cd php
PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \
  vendor/bin/phpunit --group e2e
```

Delphi: siga [`delphi/VALIDAR.md`](../delphi/VALIDAR.md) (precisa de Delphi
licenciado no Windows).

Sem as variáveis, os cenários E aparecem como pulados e nada é chamado.

---

## 3. Registro das execuções

Preencher a cada rodada. ✅ passou · ❌ falhou · ⏭ pulado.

| Data | Ambiente | Linguagem | Versão do SDK | E01–E10 | E11–E15 | E16–E18 | Quem | Observação |
|---|---|---|---|---|---|---|---|---|
| | | Node | 0.1.0 | | | | | |
| | | Java | 0.1.0 | | | | | |
| | | C# | 0.1.0 | | | | | |
| | | Python | 0.1.0 | | | | | |
| | | PHP | 0.1.0 | | | | | |
| | | Delphi | 0.1.0 | | | | | |

Falhou? Anote o ID, a mensagem do erro e o horário. **Sem** token, segredo,
CPF ou cartão.
