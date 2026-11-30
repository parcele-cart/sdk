program ParceleCartTests;

{ Testes do SDK ParceleCart para Delphi (DUnit, modo texto).

  - U01-U17 e UD01-UD03: sem rede, com transporte falso e ../../fixtures.
  - UW01-UW03: transporte WinHTTP de verdade, so com PARCELECART_TEST_WINHTTP=1.
  - E01-E18: contra a API, so com as variaveis de ambiente (veja VALIDAR.md);
    sem elas, aparecem como "pulado" e nada e chamado.

  Codigo de saida: 0 se tudo passou, 1 se algo falhou.
  Compila do Delphi 7 ao 12 (o Delphi 7 precisa do DUnit no Search Path). }

{$APPTYPE CONSOLE}

uses
  SysUtils,
  TestFramework,
  TextTestRunner,
  ParceleCart.Text in '..\src\ParceleCart.Text.pas',
  ParceleCart.Json in '..\src\ParceleCart.Json.pas',
  ParceleCart.Errors in '..\src\ParceleCart.Errors.pas',
  ParceleCart.Http in '..\src\ParceleCart.Http.pas',
  ParceleCart.WinHttp in '..\src\ParceleCart.WinHttp.pas',
  ParceleCart.Models in '..\src\ParceleCart.Models.pas',
  ParceleCart.Resources in '..\src\ParceleCart.Resources.pas',
  ParceleCart.Client in '..\src\ParceleCart.Client.pas',
  ParceleCartTestSupport in 'ParceleCartTestSupport.pas',
  ParceleCartUnitTests in 'ParceleCartUnitTests.pas',
  ParceleCartScenarioTests in 'ParceleCartScenarioTests.pas',
  ParceleCartWinHttpTests in 'ParceleCartWinHttpTests.pas';

var
  Outcome: TTestResult;

begin
  Outcome := TextTestRunner.RunRegisteredTests;
  try
    if not Outcome.WasSuccessful then
      ExitCode := 1;
  finally
    Outcome.Free;
  end;
end.
