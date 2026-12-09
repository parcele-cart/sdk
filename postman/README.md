# Collection Postman: testes da API REST

Esta pasta traz a collection **SATURNO REST API - Tests**, vinda do repositório `parcele-cart/saturno-collection`. Ela roda pelo terminal com o [Newman](https://github.com/postmanlabs/newman), o executor de linha de comando do Postman.

A collection cobre, com cenários de sucesso e de falha:

- Autenticação: login, renovação do token e uma chamada sem token (lista vendas sem o header `Authorization` e espera recusa de 400 a 403, nunca 2xx).
- Simulador de taxas.
- Links de pagamento: criação, listagem e detalhes.
- Pedidos.
- Recebíveis do dia e do mês.
- Vendas: listagem e detalhes.
- Cobranças avulsas: Bolepix, cartão de crédito, Pix QR Code, comprovante em PDF e cancelamento.

Na pasta de cobranças avulsas, o Pix QR Code gera um link (`PIX_PAYMENT_LINK_ID`) que o "Cancelar cobrança" cancela no fim. O "Comprovante em PDF" usa o link pago no cartão de crédito (`CARD_PAYMENT_LINK_ID`).

A pasta não traz tokens nem segredos. As credenciais e os dados de cliente e cartão são passados na hora de rodar (variáveis de ambiente ou argumentos) ou ficam num arquivo local fora do git. Os testes rodam por padrão no SANDBOX.

## Pré-requisitos

- Node.js. Qualquer versão LTS atual atende ao Newman 6.
- Newman 6, instalado globalmente ou pelas dependências desta pasta:

```bash
npm install -g newman@6
# ou, dentro de postman/
cd postman
npm install
```

## Ambiente: só o SANDBOX

**Só `CLIENT_ID` e `CLIENT_SECRET` são obrigatórios.** Os dados de cliente e cartão são gerados automaticamente (dados fictícios) por um script da collection, as datas (vencimentos e recebíveis) são relativas a hoje, e os IDs (token, link de pagamento, venda) saem do próprio fluxo: um teste cria e o seguinte usa. Qualquer valor gerado pode ser sobrescrito passando a variável.

Por padrão, os testes rodam **somente no SANDBOX**. A pasta traz um único modelo, `sandbox.postman_environment.example.json`, com a URL do SANDBOX e o resto vazio. Não há scripts para develop nem para production.

As variáveis podem vir de três lugares, nesta ordem de prioridade:

1. argumentos do `run.sh` (só `--client-id` e `--client-secret`);
2. variáveis de ambiente do terminal;
3. um arquivo local `sandbox.postman_environment.json`, cópia do modelo sem o `.example`, que está no `.gitignore` e **não deve ser versionado**.

| Variável | Obrigatória | Descrição | Onde obter |
|---|---|---|---|
| `BASE_URL` | não | URL base da API, sem barra no final. | Definida pelo `--api` (veja "V1 ou V2"). Informar `BASE_URL` sobrescreve. |
| `CLIENT_ID` | sim | Client ID da integração, usado em `POST /v1/auth/login`. | Credenciais de API do estabelecimento de teste no SANDBOX. Peça ao time. |
| `CLIENT_SECRET` | sim | Client secret da mesma integração. | Mesma origem do `CLIENT_ID`. |
| `TOKEN` | não | Token de acesso. | Deixe vazio: o teste de login preenche durante a execução. |
| `ID_PAYMENT_LINK` | não | ID de um link de pagamento. | Deixe vazio: o teste de criação de link preenche. |
| `ID_SALE` | não | ID de uma venda. | Deixe vazio: o teste de listagem de vendas preenche. |
| `PIX_PAYMENT_LINK_ID` | não | ID do link gerado pelo Pix QR Code. | Deixe vazio: o teste do Pix QR Code preenche; o "Cancelar cobrança" usa. |
| `CARD_PAYMENT_LINK_ID` | não | ID do link pago no cartão de crédito. | Deixe vazio: o teste de cartão preenche; o "Comprovante em PDF" usa. |
| `ID_LOG` | não | Não é usada pela collection. Veio do repositório original. | Deixe vazio. |
| `CUSTOMER_NAME` | não | Nome do pagador. | Gerado (nome fictício). |
| `CUSTOMER_EMAIL` | não | E-mail do pagador. | Gerado (`qa.<horário>@example.com`, domínio de teste). |
| `CUSTOMER_DOCUMENT` | não | CPF ou CNPJ do pagador, só números. | Gerado (CPF válido fictício). |
| `CUSTOMER_IP` | não | IP do pagador. | Gerado (IP aleatório). |
| `CUSTOMER_ADDRESS_STREET` | não | Logradouro. | Fixo: Praça da Sé. |
| `CUSTOMER_ADDRESS_NUMBER` | não | Número. | Gerado. |
| `CUSTOMER_ADDRESS_COMPLEMENT` | não | Complemento. | Fixo: Teste. |
| `CUSTOMER_ADDRESS_NEIGHBORHOOD` | não | Bairro. | Fixo: Sé. |
| `CUSTOMER_ADDRESS_CITY` | não | Cidade. | Fixo: São Paulo. |
| `CUSTOMER_ADDRESS_STATE` | não | UF com 2 letras maiúsculas. | Fixo: SP. |
| `CUSTOMER_ADDRESS_POSTAL_CODE` | não | CEP, só números. | Fixo: 01001000 (CEP existente, o banco confere). |
| `CARD_NUMBER` | não | Número do cartão. | Padrão: o cartão de teste do exemplo da docs (`4548812049400004`). Passe outro para testar outro cartão. |
| `CARD_CVV` | não | CVV do cartão. | Padrão: `123`, do exemplo da docs. |

## Como rodar pelo terminal

```bash
cd postman
npm install

# V1 (padrão)
CLIENT_ID="<client id>" CLIENT_SECRET="<client secret>" npm run postman:v1

# V2
CLIENT_ID="<client id>" CLIENT_SECRET="<client secret>" npm run postman:v2

# o mesmo, chamando o script direto
./run.sh --api v1 --client-id "<client id>" --client-secret "<client secret>"

# sem passar credenciais: o script pergunta (o secret não aparece na tela)
./run.sh --api v1
```

- `npm test` é o mesmo que `npm run postman:v1`.
- O script junta as variáveis num arquivo de ambiente temporário, apagado no fim, e roda `newman run collection.json` com ele. Assim, o secret não aparece na lista de processos.
- Com `--client-id` e `--client-secret`, o secret fica no histórico do terminal. Prefira as variáveis de ambiente ou a pergunta interativa.
- Outros argumentos vão direto para o newman: `./run.sh --api v1 --folder "Autenticação"` roda só uma pasta da collection.

Atenção: as cobranças avulsas (Bolepix, cartão e Pix QR Code) criam cobranças de verdade no SANDBOX. Se o adquirente recusar o cartão de teste, falham só o teste de cartão e o sucesso do "Comprovante em PDF", que depende dele.

## V1 ou V2: teste de paridade

Todas as rotas da collection usam `{{BASE_URL}}/v1/...`. O parâmetro `--api` escolhe a API:

| `--api` | URL | Resultado |
|---|---|---|
| `v1` (padrão) | `https://api-sandbox.parcelecart.com.br` | `newman/v1.json` |
| `v2` | `https://saturno-api-release-v2-446535718475.us-central1.run.app` (ambiente da release/v2; `V2_BASE_URL` sobrescreve) | `newman/v2.json` |

Rode as duas e compare `newman/v1.json` com `newman/v2.json`. A pasta `newman/` está no `.gitignore`. Se a V2 usar outras credenciais, passe as da V2 na segunda execução.

## Editar a collection

A fonte da verdade é o `collection.json` deste repositório, não o workspace do Postman.

1. Para usar no Postman, importe o `collection.json` daqui.
2. Se alterar algo pelo Postman, exporte (formato v2.1) e substitua o `collection.json` nesta pasta.
3. Antes de commitar, apague de `info` os campos `_exporter_id` e `_collection_link`, que o Postman recria a cada exportação. Mantenha `_postman_id` (evita collection duplicada ao importar de novo) e `schema`.

O pagamento com cartão usa 1 parcela: o cartão de teste padrão (`CARD_NUMBER`) só é aprovado à vista no simulador da V2.

O teste do cartão confere no corpo, e não só pelo 201, que a transação foi aprovada: aprovado é `status` `PENDENTE`; `DECLINED` ou mensagem de negada reprovam.
