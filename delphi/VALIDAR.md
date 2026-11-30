# Como validar o SDK Delphi

Este roteiro é para quem **nunca viu o projeto**. O SDK foi escrito sem
compilador Delphi; a sua tarefa é compilar, rodar os testes e devolver o
resultado. Leva cerca de 30 minutos por versão do Delphi.

O mais útil para nós: **compilar em duas versões**, a mais antiga que você
tiver (Delphi 7, 2007, 2009, XE...) e uma recente (10.x, 11 ou 12).

---

## 1. O que você precisa

| Item | Onde conseguir | Observação |
|---|---|---|
| Windows | | 10 ou 11 de preferência. Windows 7 só com a atualização KB3140245 (TLS 1.2) |
| Delphi | o seu | Qualquer um do **Delphi 7 ao 12** (Community Edition serve) |
| DUnit | já vem no RAD Studio 2005 ou mais novo, em `$(BDS)\source\DUnit\src` | **Delphi 7:** baixe o DUnit 9.x em <https://sourceforge.net/projects/dunit/> e descompacte, por exemplo, em `C:\DUnit` |
| Código do SDK | pasta `sdk` do repositório (clone ou `.zip`) | Não precisa de Node, Java nem nada além do Delphi |
| Credenciais do **sandbox** | com quem pediu a validação | Só para a etapa 5. Nunca use as de produção |

Não precisa instalar nenhuma DLL.

## 2. Abrir o projeto de testes

1. Abra o Delphi.
2. *File > Open Project* e escolha `sdk\delphi\tests\ParceleCartTests.dpr`.
   - Delphi 2007 ou mais novo pode avisar que vai criar um `.dproj`: aceite.
     Não precisa mandar esse arquivo de volta.
3. Diga ao Delphi onde está o DUnit:
   - **Delphi 2009 ou mais novo:** *Project > Options > Delphi Compiler >
     Search path*, acrescente `$(BDS)\source\DUnit\src`.
   - **Delphi 2007:** *Project > Options > Directories/Conditionals > Search
     path*, acrescente `$(BDS)\source\DUnit\src`.
   - **Delphi 7:** *Project > Options > Directories/Conditionals > Search
     path*, acrescente a pasta `src` do DUnit (ex.: `C:\DUnit\src`).
4. **Só no XE2 ou mais novo:** em *Project > Options > Delphi Compiler >
   Unit scope names*, confira se a lista tem `System;Winapi;System.Win`. Se não
   tiver, acrescente (o SDK escreve `SysUtils`, `Windows`, `ComObj`, sem prefixo,
   para compilar também no Delphi 7).
5. Plataforma: **Win32** (se der tempo, repita em **Win64** nas versões que têm).

As units do SDK entram pelo próprio `.dpr` (`in '..\src\...'`); não precisa
mexer no Library Path para os testes.

## 3. Compilar

*Project > Build ParceleCartTests* (ou Shift+F9).

**Deu erro de compilação?** É exatamente isso que queremos saber. Para cada
erro:

1. Na janela *Messages*, clique com o botão direito > *Copy* (ou selecione e
   Ctrl+C).
2. Cole no relatório **a mensagem inteira**, com arquivo, linha e texto. Ex.:
   `[Error] ParceleCart.Json.pas(312): Undeclared identifier: 'Foo'`.
3. Se o erro for numa linha que dá para corrigir na hora e você quiser tentar,
   anote **o que mudou**; mas mande o erro original mesmo assim.

Avisos (*warnings* e *hints*) também ajudam: copie os que aparecerem nas units
`ParceleCart.*`.

## 4. Rodar os testes sem rede (U)

Os testes são de console. Rode pelo Prompt de Comando para ver e salvar a
saída:

```bat
cd caminho\para\sdk\delphi\tests
ParceleCartTests.exe > resultado-unitarios.txt 2>&1
type resultado-unitarios.txt
```

O `.exe` pode ter ficado em outra pasta (Delphi novo costuma usar
`tests\Win32\Debug\`). Rode de dentro da pasta do repositório: o teste procura
a pasta `sdk\fixtures` subindo a partir do `.exe`. Se não achar, defina antes:
`set PARCELECART_FIXTURES_DIR=C:\caminho\para\sdk\fixtures`.

**O que esperar:** um ponto por teste e, no fim, algo como `OK: 58 tests`.
Sem credenciais, os cenários E01 a E18 (e os UW01 a UW03) também aparecem como OK, mas cada um
escreve uma linha `[E01] pulado: ...` (nada é chamado na internet). Falha
aparece como `F` (falhou) ou `E` (erro), com o nome do teste no fim da saída;
o nome começa pelo ID (ex.: `U08_400ViraBadRequestComMensagens`).

Os testes sem rede:

| ID | O que confere |
|---|---|
| U01 | Login na primeira chamada; `Authorization: Bearer` no recurso; login e refresh sem `Authorization` |
| U02 | Segunda chamada reaproveita o token |
| U03 | Duas threads ao mesmo tempo: um login só, também quando o login falha (as duas recebem o mesmo erro) |
| U04 | 401 no recurso: novo login e uma repetição |
| U05 | 401 de novo: `EParceleCartAuthentication`, sem laço |
| U06 | 401 no próprio login: `EParceleCartAuthentication`, mensagem com acento |
| U07 | Token a menos de 60 s de vencer: login novo |
| U08 | 400 vira `EParceleCartBadRequest`; mensagem solta; corpo que não é JSON |
| U09 | 404 vira `EParceleCartNotFound` |
| U10 | `GET` com 503 é repetido |
| U11 | `POST` com 503 não é repetido |
| U12 | Rede fora e tempo esgotado viram `EParceleCartConnection` (Status 0) |
| U13 | Parâmetros de consulta e de caminho; cancelar sem corpo |
| U14 | `GetDaily(2026, 9, 2)` vira `/v1/receivable/date/2026/09/02` |
| U15 | `Orders.Upsert` envia o JSON certo e aceita resposta vazia (ou só com espaços) |
| U16 | Cartão, CVV, segredo e token não aparecem nos erros; 3xx vira erro e não é seguido nem repetido |
| U17 | Opções inválidas, id vazio, `.` ou `..`, URL dos ambientes, versão igual ao `boss.json` |
| UD01 | Acentos ("ação", "Ç", "João Conceição") em UTF-8 e no JSON; um byte UTF-8 inválido não apaga a resposta |
| UD02 | Windows com vírgula decimal: o JSON continua com `150.75` |
| UD03 | A guarda dos cenários reconhece produção pelo host (`:443`, maiúsculas, ponto final) e não confunde `api.parcelecart.com.br.evil.test` |
| UD04 | `NewBoletoPixRequest` já vem com `showPixOnPDF`/`showDocument`/`showImagesBase64` = True e `NewCreditCardChargeRequest` com `paymentMethod` = `CREDIT_CARD`; `installment` não recebe o padrão 18 |

> **UD01 no Delphi 7/2007:** o teste supõe o Windows em português ou inglês
> (página de código 1252). Em outro idioma do Windows, anote o idioma se ele
> falhar.

## 4b. Rodar os testes do transporte WinHTTP (UW)

Conferem, com o WinHTTP de verdade, o que o transporte falso não simula. Usam a
internet (o site público httpbin.org), **sem** credenciais da ParceleCart:

```bat
set PARCELECART_TEST_WINHTTP=1
ParceleCartTests.exe > resultado-winhttp.txt 2>&1
type resultado-winhttp.txt
```

| ID | O que confere |
|---|---|
| UW01 | Um `POST` que recebe 307 volta como 307: o SDK **não segue** redirecionamento (nem reenvia o corpo) |
| UW02 | Resposta que chega 1 byte por segundo durante 8 s: com limite de 2 s, dá tempo esgotado em menos de 6 s (o limite vale para a chamada inteira) |
| UW03 | O servidor recebe o `User-Agent` `parcelecart-sdk-delphi/0.1.0` |

Se o httpbin.org estiver fora do ar (erros 502/503 ou conexão recusada), anote
na observação e, se puder, rode um httpbin local
(`docker run -p 8080:80 kennethreitz/httpbin`) com
`set PARCELECART_TEST_HTTPBIN=http://localhost:8080`.

## 5. Rodar os cenários contra o sandbox (E)

Só com credenciais do **sandbox**. Os cenários criam links de R$ 1,00 com
pedidos `SDK-E2E-DELPHI-<data e hora>` e **cancelam tudo no fim**. Produção é
recusada pelo próprio teste.

```bat
set PARCELECART_CLIENT_ID=...
set PARCELECART_CLIENT_SECRET=...
set PARCELECART_ENVIRONMENT=sandbox
ParceleCartTests.exe > resultado-cenarios.txt 2>&1
type resultado-cenarios.txt
```

Opcionais (só se quem pediu a validação mandar os dados de teste):

```bat
rem E16 e E17: cobrança no cartão de teste do sandbox
set PARCELECART_E2E_CARD=1
set PARCELECART_E2E_CARD_NUMBER=...
set PARCELECART_E2E_CARD_HOLDER=...
set PARCELECART_E2E_CARD_MONTH=...
set PARCELECART_E2E_CARD_YEAR=...
set PARCELECART_E2E_CARD_CVV=...
set PARCELECART_E2E_DOCUMENT=...
rem E18: Bolepix
set PARCELECART_E2E_BOLEPIX=1
```

Sem esses opcionais, E16, E17 e E18 aparecem como `pulado` (é o esperado).
E13 também é pulado se não houver vendas nos últimos 7 dias.

**Antes de mandar o arquivo de saída, confira que ele não tem token, segredo,
CPF ou número de cartão.** O SDK não escreve nada disso, mas confira.

Para limpar as variáveis depois: feche o Prompt de Comando.

## 6. Rodar o exemplo

1. *File > Open Project* > `sdk\delphi\samples\CriarLink.dpr`, *Build*.
   (No XE2 ou mais novo, confira os *Unit scope names* como na etapa 2.)
2. No Prompt de Comando, com as variáveis do sandbox da etapa 5:

```bat
CriarLink.exe
```

Esperado:

```text
1. Login ok. Token comeca com: eyJhbGciOiJI...
2. Link criado:
   id:         ...
   status:     PENDENTE
   valor (R$): 150.75
   vence em:   2026-12-31
   pagar em:   https://...
```

O exemplo cria um link de verdade no sandbox. Copie o `id` no relatório (ou
cancele o link pelo portal); não precisa mandar a URL.

## 7. O que mandar de volta

1. **Versões:** Delphi (*Help > About*, ex.: "Delphi 7 Build 8.1",
   "RAD Studio 12.2 Athens") e Windows (tecla Windows + R > `winver`, ex.:
   "Windows 11 23H2"). Diga se compilou em Win32, Win64 ou nos dois.
2. **Erros de compilação**, copiados inteiros (etapa 3), por versão do Delphi.
3. Os arquivos `resultado-unitarios.txt`, `resultado-winhttp.txt` e `resultado-cenarios.txt`.
4. A tabela abaixo preenchida: ✅ passou · ❌ falhou · ⏭ pulado ·
   🚫 não compilou. Uma coluna por versão do Delphi testada.

| ID | Delphi antigo: ______ | Delphi novo: ______ | Observação |
|---|---|---|---|
| Compilou `ParceleCartTests.dpr` | | | |
| Compilou `CriarLink.dpr` | | | |
| U01 | | | |
| U02 | | | |
| U03 | | | |
| U04 | | | |
| U05 | | | |
| U06 | | | |
| U07 | | | |
| U08 | | | |
| U09 | | | |
| U10 | | | |
| U11 | | | |
| U12 | | | |
| U13 | | | |
| U14 | | | |
| U15 | | | |
| U16 | | | |
| U17 | | | |
| UD01 | | | |
| UD02 | | | |
| UD03 | | | |
| UD04 | | | |
| UW01 | | | |
| UW02 | | | |
| UW03 | | | |
| E01 | | | |
| E02 | | | |
| E03 | | | |
| E04 | | | |
| E05 | | | |
| E06 | | | |
| E07 | | | |
| E08 | | | |
| E09 | | | |
| E10 | | | |
| E11 | | | |
| E12 | | | |
| E13 | | | |
| E14 | | | |
| E15 | | | |
| E16 | | | |
| E17 | | | |
| E18 | | | |
| Exemplo `CriarLink.exe` | | | |

Falhou? Anote o ID, a mensagem do erro e o horário. **Sem** token, segredo,
CPF ou cartão.

## 8. Problemas comuns

| Sintoma | O que fazer |
|---|---|
| `File not found: 'TestFramework.dcu'` | Falta o DUnit no *Search path* (etapa 2, item 3) |
| `File not found: 'SysUtils.dcu'` (XE2+) | Falta `System;Winapi;System.Win` em *Unit scope names* (etapa 2, item 4) |
| `Illegal character in input file` (Delphi 7) | Algum editor salvou o `.pas` em UTF-8. Baixe o arquivo de novo; as fontes são ASCII puro |
| `Pasta fixtures nao encontrada` | Rode o `.exe` de dentro da pasta do repositório ou defina `PARCELECART_FIXTURES_DIR` |
| `EParceleCartConnection` com erro 12175 ou "segurança" | Windows sem TLS 1.2 no WinHTTP: instale a KB3140245 (Windows 7) |
| `EParceleCartConnection` com "Class not registered" / "Invalid class string" | Windows sem o WinHTTP 5.1 (muito antigo). Anote a versão do Windows |
| `EParceleCartConnection` com "não foi possível estabelecer conexão" | Proxy ou firewall. Veja `netsh winhttp show proxy` |
| Janela do console abre e fecha | Rode pelo Prompt de Comando, não pelo F9 do IDE |
| Erro em `TextTestRunner.RunRegisteredTests` | DUnit muito antigo. Anote a versão do DUnit; troque o fim do `.dpr` por `TextTestRunner.RunRegisteredTests;` e tente de novo |
