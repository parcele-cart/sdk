# Contrato da API

`openapi.json` é uma cópia do arquivo do repositório `docs-api-rest`, que publica o
docs.parcelecart.com.br. Todas as linguagens geram os tipos a partir dele.

| Campo | Valor |
|---|---|
| Origem | `parcele-cart/docs-api-rest`, arquivo `openapi.json` |
| Commit de origem | `d23cbcf` (15/09/2026); idêntico ao `parcele-cart/api-docs` `f9f36f1`. Mais o campo opcional `feePayer` (cartão de crédito e simulador), da task 28 (09/12/2026), ainda sem commit no `docs-api-rest`: troque pelo commit quando entrar na `main` |

Para atualizar: copie o arquivo novo do `docs-api-rest`, troque o commit acima,
regenere os tipos de cada linguagem e rode os testes de todas no mesmo PR.
