program CriarLink;

{ Exemplo: login e criacao de um link de pagamento (como node/examples/criar-link.mjs).

  Rodar no Prompt de Comando:
    set PARCELECART_CLIENT_ID=...
    set PARCELECART_CLIENT_SECRET=...
    CriarLink.exe

  Usa o sandbox; para outro endereco, defina PARCELECART_BASE_URL.
  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$APPTYPE CONSOLE}

uses
  SysUtils,
  Windows,
  ParceleCart.Text in '..\src\ParceleCart.Text.pas',
  ParceleCart.Json in '..\src\ParceleCart.Json.pas',
  ParceleCart.Errors in '..\src\ParceleCart.Errors.pas',
  ParceleCart.Http in '..\src\ParceleCart.Http.pas',
  ParceleCart.WinHttp in '..\src\ParceleCart.WinHttp.pas',
  ParceleCart.Models in '..\src\ParceleCart.Models.pas',
  ParceleCart.Resources in '..\src\ParceleCart.Resources.pas',
  ParceleCart.Client in '..\src\ParceleCart.Client.pas';

function EnvVar(const AName: string): string;
var
  Size: DWORD;
begin
  Result := '';
  Size := Windows.GetEnvironmentVariable(PChar(AName), nil, 0);
  if Size = 0 then
    Exit;
  SetLength(Result, Size);
  Size := Windows.GetEnvironmentVariable(PChar(AName), PChar(Result), Size);
  SetLength(Result, Size);
end;

var
  Options: TParceleCartOptions;
  Api: TParceleCartClient;
  LoginReq: TAuthLoginRequest;
  LoginResp: TAuthLoginResponse;
  Req: TPaymentLinkRequest;
  Link: TPaymentLink;

begin
  Options := ParceleCartOptions(EnvVar('PARCELECART_CLIENT_ID'), EnvVar('PARCELECART_CLIENT_SECRET'), peSandbox);
  if EnvVar('PARCELECART_BASE_URL') <> '' then
    Options.BaseUrl := EnvVar('PARCELECART_BASE_URL');

  try
    Api := TParceleCartClient.Create(Options);
    try
      { 1. Login: opcional. O SDK ja faz sozinho na primeira chamada; aqui so para mostrar. }
      LoginReq := NewAuthLoginRequest;
      LoginReq.clientId := Options.ClientId;
      LoginReq.clientSecret := Options.ClientSecret;
      LoginResp := Api.Auth.Login(LoginReq);
      WriteLn('1. Login ok. Token comeca com: ', Copy(LoginResp.token, 1, 12), '...');

      { 2. Criar o link de pagamento (cobranca). }
      Req := NewPaymentLinkRequest;
      Req.valueLiquid := 15075; { R$ 150,75, em centavos }
      Req.expirationDate := '2026-12-31';
      SetLength(Req.orders, 1);
      Req.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123']);
      Req.orders[0].description := 'Exemplo do SDK';
      Req.availableLinkMethods := ParceleCartStrings([LinkMethod_PIX_QR_CODE, LinkMethod_CARD]);

      Link := Api.PaymentLinks.CreateLink(Req);

      WriteLn('2. Link criado:');
      WriteLn('   id:         ', Link.id);
      WriteLn('   status:     ', Link.status);
      WriteLn('   valor (R$): ', ParceleCartCurrencyToText(Link.valueLiquid));
      WriteLn('   vence em:   ', Link.expirationDate);
      WriteLn('   pagar em:   ', Link.paymentUrl);
    finally
      Api.Free;
    end;
  except
    on E: EParceleCartAuthentication do
    begin
      WriteLn('Credenciais recusadas: ', ParceleCartJoin(E.Messages, '; '));
      ExitCode := 1;
    end;
    on E: EParceleCartBadRequest do
    begin
      WriteLn('Dados recusados: ', ParceleCartJoin(E.Messages, '; '));
      ExitCode := 1;
    end;
    on E: EParceleCartArgument do
    begin
      WriteLn('Configura'#231#227'o: ', E.Message);
      ExitCode := 1;
    end;
    on E: Exception do
    begin
      WriteLn(E.ClassName, ': ', E.Message);
      ExitCode := 1;
    end;
  end;
end.
