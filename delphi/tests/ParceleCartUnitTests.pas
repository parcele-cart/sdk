unit ParceleCartUnitTests;

{ Testes sem rede (U01-U17 de scenarios/README.md) com o transporte falso e
  as respostas de ../../fixtures. Mais testes so do Delphi:

    UD01  acentos (cao, C cedilha) em UTF-8 e no JSON
    UD02  separador decimal virgula no Windows nao muda o JSON (150.75)
    UD03  guarda de producao dos cenarios E pelo host da URL
    UD04  NewXxx ja vem com os padroes da API (booleanos e textos obrigatorios)

  DUnit. Compila do Delphi 7 ao 12. ASCII puro de proposito: letras
  acentuadas aparecem como #nnn (#231 = c cedilha, #227 = a til...). }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, Classes, TestFramework,
  ParceleCart.Text, ParceleCart.Json, ParceleCart.Errors, ParceleCart.Http,
  ParceleCart.Models, ParceleCart.Client, ParceleCartTestSupport;

type
  TParceleCartUnitTests = class(TTestCase)
  private
    FTransport: TFakeTransport;
    FTransportRef: IParceleCartTransport;
    FRuntime: TFakeRuntime;
    FRuntimeRef: IParceleCartRuntime;
    FClient: TParceleCartClient;
    function NewClient(AMaxRetries, ATimeoutMs: Integer): TParceleCartClient;
    function Sdk: TParceleCartClient;
    function CardRequest: TCreditCardChargeRequest;
    function LinkRequest: TPaymentLinkRequest;
    procedure CheckNoSecrets(const AText, AWhere: string);
    procedure CheckInvalidOptions(const AOptions: TParceleCartOptions; const AExpected: string);
    procedure CheckProduction(const AEnvironment, AUrl: string; AExpected: Boolean);
  public
    procedure SetUp; override;
    procedure TearDown; override;
  published
    procedure U01_LoginNaPrimeiraChamadaEBearerNoRecurso;
    procedure U01_AuthLoginERefreshSemAuthorization;
    procedure U02_ReaproveitaOToken;
    procedure U03_ChamadasSimultaneasUmLoginSo;
    procedure U03_LoginComFalhaCompartilhadoEntreThreads;
    procedure U04_401NoRecursoNovoLoginEUmaRepeticao;
    procedure U05_401DeNovoDepoisDoNovoLogin;
    procedure U06_401NoProprioLogin;
    procedure U07_RenovaQuandoFaltamMenosDe60s;
    procedure U08_400ViraBadRequestComMensagens;
    procedure U08_MensagemSoltaECorpoQueNaoEJson;
    procedure U08_Resposta2xxQueNaoEJson;
    procedure U09_404ViraNotFound;
    procedure U10_GetRepeteEm503;
    procedure U11_PostNaoRepeteEm503;
    procedure U12_FalhaDeRedeViraConnection;
    procedure U12_TempoEsgotadoViraConnection;
    procedure U13_ParametrosDeConsulta;
    procedure U13_ParametroDeCaminhoCodificado;
    procedure U13_CancelSemCorpoNemContentType;
    procedure U14_RecebiveisComNumero;
    procedure U15_OrdersUpsertEnviaJsonEAceitaCorpoVazio;
    procedure U15_CorpoSoComEspacosContaComoVazio;
    procedure U15_FeePayerOpcionalVaiComoVeio;
    procedure U16_CartaoESegredoNaoAparecemNoErro;
    procedure U16_TokenNaoApareceNoErro;
    procedure U16_NuncaSegueRedirecionamento;
    procedure U16_Login2xxQueNaoEJsonNaoExpoeOCorpo;
    procedure U17_IdVazioRecusadoAntesDaApi;
    procedure U17_IdPontoOuPontoPontoRecusado;
    procedure U17_UrlDoAmbiente;
    procedure U17_OpcoesInvalidas;
    procedure U17_VersaoIgualAoBossJson;
    procedure UD01_AcentosEmUtf8EJson;
    procedure UD01_Utf8ComByteInvalidoNaoApagaOCorpo;
    procedure UD02_SeparadorDecimalVirgula;
    procedure UD03_GuardaDeProducaoPeloHost;
    procedure UD04_NewXxxPreencheOsPadroesDaApi;
  end;

implementation

const
  { Mesmos textos de fixtures/error-400.json. }
  Error400First = 'valueLiquid deve ser maior que zero';
  Error400Second = 'expirationDate deve estar no formato AAAA-MM-DD';

type
  TCancelThread = class(TThread)
  private
    FClient: TParceleCartClient;
    FId: string;
    FError: string;
  protected
    procedure Execute; override;
  public
    constructor Create(AClient: TParceleCartClient; const AId: string);
    property Error: string read FError;
  end;

constructor TCancelThread.Create(AClient: TParceleCartClient; const AId: string);
begin
  FClient := AClient;
  FId := AId;
  FError := '';
  inherited Create(False);
end;

procedure TCancelThread.Execute;
begin
  try
    FClient.PaymentLinks.Cancel(FId);
  except
    on E: Exception do
      FError := E.ClassName + ': ' + E.Message;
  end;
end;

function BodyField(const ABody, AName: string): string;
var
  Json: TParceleCartJson;
begin
  Json := JsonParse(ABody);
  try
    Result := JsonGetString(Json, AName);
  finally
    Json.Free;
  end;
end;

function BytesToHex(const ABytes: TParceleCartBytes): string;
var
  I: Integer;
begin
  Result := '';
  for I := 0 to High(ABytes) do
    Result := Result + IntToHex(ABytes[I], 2);
end;

procedure SetGlobalDecimalSeparator(AValue: Char);
begin
{$IF CompilerVersion >= 22.0}
  FormatSettings.DecimalSeparator := AValue;
{$ELSE}
  DecimalSeparator := AValue;
{$IFEND}
end;

function GetGlobalDecimalSeparator: Char;
begin
{$IF CompilerVersion >= 22.0}
  Result := FormatSettings.DecimalSeparator;
{$ELSE}
  Result := DecimalSeparator;
{$IFEND}
end;

{ TParceleCartUnitTests }

procedure TParceleCartUnitTests.SetUp;
begin
  FTransport := TFakeTransport.Create;
  FTransportRef := FTransport;
  { Relogio parado em 30/11/2026 (UTC); os tokens das fixtures vencem em 2100. }
  FRuntime := TFakeRuntime.Create(EncodeDate(2026, 11, 30));
  FRuntimeRef := FRuntime;
  FClient := nil;
end;

procedure TParceleCartUnitTests.TearDown;
begin
  FClient.Free;
  FClient := nil;
  FTransport := nil;
  FTransportRef := nil;
  FRuntime := nil;
  FRuntimeRef := nil;
end;

function TParceleCartUnitTests.NewClient(AMaxRetries, ATimeoutMs: Integer): TParceleCartClient;
var
  Options: TParceleCartOptions;
begin
  Options := NewParceleCartOptions;
  Options.ClientId := TestClientId;
  Options.ClientSecret := TestClientSecret;
  Options.BaseUrl := TestBaseUrl;
  Options.MaxRetries := AMaxRetries;
  Options.TimeoutMs := ATimeoutMs;
  Options.Transport := FTransportRef;
  Options.Runtime := FRuntimeRef;
  FClient.Free;
  FClient := nil;
  FClient := TParceleCartClient.Create(Options);
  Result := FClient;
end;

function TParceleCartUnitTests.Sdk: TParceleCartClient;
begin
  if FClient = nil then
    NewClient(ParceleCartDefaultMaxRetries, ParceleCartDefaultTimeoutMs);
  Result := FClient;
end;

function TParceleCartUnitTests.CardRequest: TCreditCardChargeRequest;
begin
  Result := NewCreditCardChargeRequest;
  Result.customer.name := 'Cliente Teste';
  Result.customer.email := 'cliente@exemplo.com';
  Result.customer.document := '00000000000';
  Result.payment.paymentMethod := CreditCardChargeRequestPaymentPaymentMethod_CREDIT_CARD;
  Result.payment.installment := 1;
  Result.cardInfo.number := TestCardNumber;
  Result.cardInfo.holderName := 'CLIENTE TESTE';
  Result.cardInfo.month := 12;
  Result.cardInfo.year := 2030;
  Result.cardInfo.cvv := TestCardCvv;
  Result.paymentLink.valueBrute := 10000;
  Result.paymentLink.expirationDate := '2026-12-31';
  SetLength(Result.paymentLink.orders, 1);
  Result.paymentLink.orders[0].orderIds := ParceleCartStrings(['PEDIDO-1']);
end;

function TParceleCartUnitTests.LinkRequest: TPaymentLinkRequest;
begin
  Result := NewPaymentLinkRequest;
  Result.valueLiquid := 15075;
  Result.expirationDate := '2026-12-31';
  SetLength(Result.orders, 1);
  Result.orders[0].orderIds := ParceleCartStrings(['PEDIDO-123']);
end;

procedure TParceleCartUnitTests.CheckNoSecrets(const AText, AWhere: string);
begin
  Check(Pos(TestCardNumber, AText) = 0, AWhere + ': numero do cartao apareceu');
  Check(Pos(TestCardCvv, AText) = 0, AWhere + ': CVV apareceu');
  Check(Pos(TestClientSecret, AText) = 0, AWhere + ': clientSecret apareceu');
  Check(Pos(FixtureToken('auth-login'), AText) = 0, AWhere + ': token apareceu');
end;

procedure TParceleCartUnitTests.CheckInvalidOptions(const AOptions: TParceleCartOptions; const AExpected: string);
var
  Created: TParceleCartClient;
begin
  Created := nil;
  try
    try
      Created := TParceleCartClient.Create(AOptions);
      Fail('esperava EParceleCartArgument com "' + AExpected + '"');
    except
      on E: EParceleCartArgument do
        Check(Pos(AExpected, E.Message) > 0, 'mensagem "' + E.Message + '" nao contem "' + AExpected + '"');
    end;
  finally
    Created.Free;
  end;
  CheckEquals(0, FTransport.CallCount, 'nao pode chamar a API');
end;

procedure TParceleCartUnitTests.CheckProduction(const AEnvironment, AUrl: string; AExpected: Boolean);
begin
  CheckEquals(AExpected, IsProductionTarget(AEnvironment, AUrl),
    'ambiente "' + AEnvironment + '", URL "' + AUrl + '"');
end;

{ Autenticacao }

procedure TParceleCartUnitTests.U01_LoginNaPrimeiraChamadaEBearerNoRecurso;
var
  Link: TPaymentLink;
  Login, Resource: TRecordedCall;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-create');

  Link := Sdk.PaymentLinks.CreateLink(LinkRequest);

  Check(Pos('/link/', Link.paymentUrl) > 0, 'paymentUrl');
  CheckEquals(PaymentLinkStatus_PENDENTE, Link.status);
  Check(Link.HasValueLiquid, 'HasValueLiquid');
  Check(Link.valueLiquid = 150.75, 'valueLiquid = 150.75');
  CheckEquals(2, FTransport.CallCount);

  Login := FTransport.Call(0);
  CheckEquals('POST', Login.Method);
  CheckEquals('/v1/auth/login', Login.Path);
  CheckEquals(TestClientId, BodyField(Login.Body, 'clientId'));
  CheckEquals(TestClientSecret, BodyField(Login.Body, 'clientSecret'));
  CheckEquals('', ParceleCartFindHeader(Login.Headers, 'Authorization'));

  Resource := FTransport.Call(1);
  CheckEquals('POST', Resource.Method);
  CheckEquals('/v1/payment-link', Resource.Path);
  CheckEquals('Bearer ' + FixtureToken('auth-login'), ParceleCartFindHeader(Resource.Headers, 'Authorization'));
  CheckEquals('parcelecart-sdk-delphi/' + ParceleCartSdkVersion, ParceleCartFindHeader(Resource.Headers, 'User-Agent'));
  CheckEquals('application/json', ParceleCartFindHeader(Resource.Headers, 'Accept'));
  CheckEquals('application/json', ParceleCartFindHeader(Resource.Headers, 'Content-Type'));
  CheckEquals('{"valueLiquid":15075,"expirationDate":"2026-12-31","orders":[{"orderIds":["PEDIDO-123"]}]}',
    Resource.Body);
end;

procedure TParceleCartUnitTests.U01_AuthLoginERefreshSemAuthorization;
var
  LoginReq: TAuthLoginRequest;
  LoginResp: TAuthLoginResponse;
  RefreshReq: TRefreshTokenRequest;
  RefreshResp: TRefreshTokenResponse;
  I: Integer;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '{"newToken":"' + FixtureToken('auth-login-renewed') +
    '","message":"ok","isValidRequest":true}');

  LoginReq := NewAuthLoginRequest;
  LoginReq.clientId := 'x';
  LoginReq.clientSecret := 'y';
  LoginResp := Sdk.Auth.Login(LoginReq);
  CheckEquals(FixtureToken('auth-login'), LoginResp.token);

  RefreshReq := NewRefreshTokenRequest;
  RefreshReq.token := LoginResp.token;
  RefreshResp := Sdk.Auth.RefreshToken(RefreshReq);
  CheckEquals(FixtureToken('auth-login-renewed'), RefreshResp.newToken);
  Check(RefreshResp.HasIsValidRequest and RefreshResp.isValidRequest, 'isValidRequest');

  CheckEquals(2, FTransport.CallCount);
  CheckEquals('/v1/auth/refresh-token', FTransport.Call(1).Path);
  for I := 0 to FTransport.CallCount - 1 do
    CheckEquals('', ParceleCartFindHeader(FTransport.Call(I).Headers, 'Authorization'), 'chamada ' + IntToStr(I));
end;

procedure TParceleCartUnitTests.U02_ReaproveitaOToken;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-cancel');
  FTransport.RespondFixture(200, 'payment-link-cancel');

  Sdk.PaymentLinks.Cancel('a');
  Sdk.PaymentLinks.Cancel('b');

  CheckEquals(1, FTransport.CountPath('/v1/auth/login'));
  CheckEquals(3, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U03_ChamadasSimultaneasUmLoginSo;
var
  First, Second: TCancelThread;
begin
  { O login demora 200 ms: a segunda thread chega enquanto a primeira ainda
    esta no login e precisa esperar e reaproveitar o mesmo token. }
  FTransport.RespondSlow(200, LoadFixture('auth-login'), 200);
  FTransport.RespondFixture(200, 'payment-link-cancel');
  FTransport.RespondFixture(200, 'payment-link-cancel');
  Sdk;

  First := TCancelThread.Create(FClient, 'a');
  Second := TCancelThread.Create(FClient, 'b');
  try
    First.WaitFor;
    Second.WaitFor;
    CheckEquals('', First.Error, 'thread 1');
    CheckEquals('', Second.Error, 'thread 2');
  finally
    First.Free;
    Second.Free;
  end;

  CheckEquals(1, FTransport.CountPath('/v1/auth/login'));
  CheckEquals(3, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U04_401NoRecursoNovoLoginEUmaRepeticao;
var
  Charge: TCreditCardChargeResult;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(401, 'error-401');
  FTransport.RespondFixture(200, 'auth-login-renewed');
  FTransport.RespondFixture(200, 'credit-card-pay');

  Charge := Sdk.Charges.PayWithCreditCard(CardRequest);

  CheckEquals(CreditCardChargeResultStatus_PAGO, Charge.status);
  CheckEquals(4, FTransport.CallCount);
  CheckEquals('/v1/auth/login', FTransport.Call(0).Path);
  CheckEquals('/v1/payment/credit-card/pay', FTransport.Call(1).Path);
  CheckEquals('/v1/auth/login', FTransport.Call(2).Path);
  CheckEquals('/v1/payment/credit-card/pay', FTransport.Call(3).Path);
  CheckEquals('Bearer ' + FixtureToken('auth-login-renewed'),
    ParceleCartFindHeader(FTransport.Call(3).Headers, 'Authorization'));
end;

procedure TParceleCartUnitTests.U05_401DeNovoDepoisDoNovoLogin;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(401, 'error-401');
  FTransport.RespondFixture(200, 'auth-login-renewed');
  FTransport.RespondFixture(401, 'error-401');
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCartAuthentication');
  except
    on E: EParceleCartAuthentication do
      CheckEquals(401, E.Status);
  end;
  CheckEquals(4, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U06_401NoProprioLogin;
begin
  FTransport.RespondFixture(401, 'error-401');
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCartAuthentication');
  except
    on E: EParceleCartAuthentication do
    begin
      CheckEquals(401, E.Status);
      CheckEquals(1, Length(E.Messages));
      CheckEquals('Credenciais inv'#225'lidas', E.Messages[0]);
    end;
  end;
  CheckEquals(1, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U07_RenovaQuandoFaltamMenosDe60s;
begin
  { Os tokens das fixtures vencem em 4102444800 (01/01/2100 UTC). O relogio
    fica 30 s antes disso: o token ja nasce "perto de vencer". }
  FRuntime.Current := UnixToUtc(4102444800) - (30 / 86400);
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-cancel');
  FTransport.RespondFixture(200, 'auth-login-renewed');
  FTransport.RespondFixture(200, 'payment-link-cancel');

  Sdk.PaymentLinks.Cancel('a');
  Sdk.PaymentLinks.Cancel('b');

  CheckEquals(2, FTransport.CountPath('/v1/auth/login'));
  CheckEquals('Bearer ' + FixtureToken('auth-login-renewed'),
    ParceleCartFindHeader(FTransport.Call(3).Headers, 'Authorization'));
end;

{ Erros }

procedure TParceleCartUnitTests.U08_400ViraBadRequestComMensagens;
var
  Req: TPaymentLinkRequest;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(400, 'error-400');
  Req := NewPaymentLinkRequest;
  Req.valueLiquid := 0;
  Req.expirationDate := 'x';
  try
    Sdk.PaymentLinks.CreateLink(Req);
    Fail('esperava EParceleCartBadRequest');
  except
    on E: EParceleCartBadRequest do
    begin
      Check(E is EParceleCart, 'herda de EParceleCart');
      CheckEquals(400, E.Status);
      CheckEquals(2, Length(E.Messages));
      CheckEquals(Error400First, E.Messages[0]);
      CheckEquals(Error400Second, E.Messages[1]);
      CheckEquals('/v1/payment-link', E.ApiPath);
      CheckEquals('ParceleCart respondeu 400: ' + Error400First + '; ' + Error400Second, E.Message);
    end;
  end;
end;

procedure TParceleCartUnitTests.U08_MensagemSoltaECorpoQueNaoEJson;
var
  Req: TOrderUpsertRequest;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(500, '{"message":"Erro interno"}');
  FTransport.Respond(500, '<html>Bad Gateway</html>');
  NewClient(0, ParceleCartDefaultTimeoutMs);
  Req := NewOrderUpsertRequest;
  Req.idTypeAllocated := 'x';
  Req.typeAllocated := TypeAllocated_PAYMENTS;

  try
    FClient.Orders.Upsert(Req);
    Fail('esperava EParceleCart (1)');
  except
    on E: EParceleCart do
    begin
      Check(E.ClassType = EParceleCart, 'classe base: ' + E.ClassName);
      CheckEquals(500, E.Status);
      CheckEquals(1, Length(E.Messages));
      CheckEquals('Erro interno', E.Messages[0]);
    end;
  end;

  try
    FClient.Orders.Upsert(Req);
    Fail('esperava EParceleCart (2)');
  except
    on E: EParceleCart do
    begin
      CheckEquals(500, E.Status);
      CheckEquals(1, Length(E.Messages));
      CheckEquals('<html>Bad Gateway</html>', E.Messages[0]);
    end;
  end;
end;

procedure TParceleCartUnitTests.U08_Resposta2xxQueNaoEJson;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, 'ok');
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCart');
  except
    on E: EParceleCart do
    begin
      CheckEquals(200, E.Status);
      Check(Pos('corpo que n'#227'o '#233' JSON', E.Message) > 0, E.Message);
      CheckEquals('', E.ResponseBody, 'o corpo 2xx que nao e JSON nao vai no erro');
    end;
  end;
end;

procedure TParceleCartUnitTests.U09_404ViraNotFound;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(404, 'error-404');
  try
    Sdk.PaymentLinks.Get('inexistente');
    Fail('esperava EParceleCartNotFound');
  except
    on E: EParceleCartNotFound do
      CheckEquals(404, E.Status);
  end;
end;

{ Retentativas }

procedure TParceleCartUnitTests.U10_GetRepeteEm503;
var
  Days: TReceivableMonthly;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(503, '{"message":"indispon'#237'vel"}');
  FTransport.RespondFixture(200, 'receivable-monthly');
  NewClient(1, ParceleCartDefaultTimeoutMs);

  Days := FClient.Receivables.GetMonthly(2026, 12);

  CheckEquals(2, Length(Days));
  CheckEquals('2026-12-01', Days[0].day);
  CheckEquals('R$ 1.250,00', Days[0].value);
  CheckEquals(3, FTransport.CallCount);
  CheckEquals(1, FRuntime.Waits, 'esperou antes de repetir');
end;

procedure TParceleCartUnitTests.U11_PostNaoRepeteEm503;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(503, '{"message":"indispon'#237'vel"}');
  NewClient(2, ParceleCartDefaultTimeoutMs);
  try
    FClient.Charges.PayWithCreditCard(CardRequest);
    Fail('esperava EParceleCart');
  except
    on E: EParceleCart do
      CheckEquals(503, E.Status);
  end;
  CheckEquals(2, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U12_FalhaDeRedeViraConnection;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.FailNetwork;
  FTransport.FailNetwork;
  NewClient(1, ParceleCartDefaultTimeoutMs);
  try
    FClient.Sales.Get('venda-1');
    Fail('esperava EParceleCartConnection');
  except
    on E: EParceleCartConnection do
    begin
      CheckEquals(0, E.Status);
      CheckEquals('N'#227'o foi poss'#237'vel conectar '#224' ParceleCart: falha de rede simulada', E.Message);
    end;
  end;
  CheckEquals(3, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U12_TempoEsgotadoViraConnection;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.FailTimeout;
  NewClient(0, 50);
  try
    FClient.Sales.Get('venda-1');
    Fail('esperava EParceleCartConnection');
  except
    on E: EParceleCartConnection do
    begin
      CheckEquals(0, E.Status);
      CheckEquals('Sem resposta da ParceleCart em 0.05 s', E.Message);
    end;
  end;
end;

{ Montagem das requisicoes }

procedure TParceleCartUnitTests.U13_ParametrosDeConsulta;
var
  Params: TListPaymentLinksParams;
  Page: TPaymentLinkListResponse;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-list');
  Params := NewListPaymentLinksParams;
  Params.dateType := DateType_CREATION;
  Params.startDate := '2026-09-01';
  Params.endDate := '2026-09-30';
  Params.startTime := '00:00:00';
  Params.endTime := '23:59:59';
  Params.HasPage := True;
  Params.page := 2;
  Params.status := '';

  Page := Sdk.PaymentLinks.List(Params);

  CheckEquals(1, Length(Page.edges));
  CheckEquals(PaymentLinkStatus_PENDENTE, Page.edges[0].node.status);
  Check(Page.pageInfo.HasHasNextPage and not Page.pageInfo.hasNextPage, 'hasNextPage = false');
  CheckEquals(TestBaseUrl + '/v1/payment-link/list?page=2&dateType=CREATION&startDate=2026-09-01' +
    '&endDate=2026-09-30&startTime=00%3A00%3A00&endTime=23%3A59%3A59', FTransport.Call(1).Url);
end;

procedure TParceleCartUnitTests.U13_ParametroDeCaminhoCodificado;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '{}');
  Sdk.PaymentLinks.Get('a/b c');
  CheckEquals(TestBaseUrl + '/v1/payment-link/a%2Fb%20c', FTransport.Call(1).Url);
end;

procedure TParceleCartUnitTests.U13_CancelSemCorpoNemContentType;
var
  Response: TMessageResponse;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-cancel');
  Response := Sdk.PaymentLinks.Cancel('link-1');
  Check(Pos('cancelado', Response.message) > 0, Response.message);
  CheckEquals('POST', FTransport.Call(1).Method);
  CheckEquals('/v1/payment-link/cancel/link-1', FTransport.Call(1).Path);
  Check(not FTransport.Call(1).HasBody, 'sem corpo');
  CheckEquals('', ParceleCartFindHeader(FTransport.Call(1).Headers, 'Content-Type'));
end;

procedure TParceleCartUnitTests.U14_RecebiveisComNumero;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '{}');
  FTransport.Respond(200, '[]');
  Sdk.Receivables.GetDaily(2026, 9, 2);
  Sdk.Receivables.GetMonthly('2026', '11');
  CheckEquals(TestBaseUrl + '/v1/receivable/date/2026/09/02', FTransport.Call(1).Url);
  CheckEquals(TestBaseUrl + '/v1/receivable/2026/11', FTransport.Call(2).Url);
end;

procedure TParceleCartUnitTests.U15_OrdersUpsertEnviaJsonEAceitaCorpoVazio;
var
  Req: TOrderUpsertRequest;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '');
  Req := NewOrderUpsertRequest;
  Req.idTypeAllocated := 'link-1';
  Req.typeAllocated := TypeAllocated_PAYMENTS;
  SetLength(Req.orders, 1);
  Req.orders[0].orderIds := ParceleCartStrings(['PEDIDO-1']);
  Req.orders[0].description := 'Pedido de teste';

  Sdk.Orders.Upsert(Req);

  CheckEquals('{"idTypeAllocated":"link-1","typeAllocated":"PAYMENTS",' +
    '"orders":[{"orderIds":["PEDIDO-1"],"description":"Pedido de teste"}]}', FTransport.Call(1).Body);
  CheckEquals('application/json', ParceleCartFindHeader(FTransport.Call(1).Headers, 'Content-Type'));
end;

procedure TParceleCartUnitTests.U15_FeePayerOpcionalVaiComoVeio;
var
  Card: TCreditCardChargeRequest;
  Charge: TCreditCardChargeResult;
  Simulation: TFeeSimulationRequest;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(201, '{"idPaymentLink":"link-1","status":"PAGO","feePayer":"ESTABLISHMENT"}');
  FTransport.RespondFixture(201, 'credit-card-pay');
  FTransport.Respond(200, '{}');
  FTransport.Respond(200, '{}');
  Card := CardRequest;
  Card.payment.feePayer := CreditCardChargeRequestPaymentFeePayer_ESTABLISHMENT;
  Simulation := NewFeeSimulationRequest;
  Simulation.HasValue := True;
  Simulation.value := 10000;
  Simulation.typeOut := TypeOut_CENTS;
  Simulation.feePayer := FeeSimulationRequestFeePayer_CUSTOMER;

  Charge := Sdk.Charges.PayWithCreditCard(Card);
  Sdk.Charges.PayWithCreditCard(CardRequest);
  Sdk.Simulator.ConsultPaymentFees(Simulation);
  Simulation.feePayer := '';
  Sdk.Simulator.ConsultPaymentFees(Simulation);

  CheckEquals(CreditCardChargeResultFeePayer_ESTABLISHMENT, Charge.feePayer);
  Check(Pos('"payment":{"paymentMethod":"CREDIT_CARD","installment":1,"feePayer":"ESTABLISHMENT"}',
    FTransport.Call(1).Body) > 0, 'feePayer deveria ir no pagamento');
  Check(Pos('feePayer', FTransport.Call(2).Body) = 0, 'sem feePayer, o campo fica de fora');
  CheckEquals('{"value":10000,"typeOut":"CENTS","feePayer":"CUSTOMER"}', FTransport.Call(3).Body);
  CheckEquals('{"value":10000,"typeOut":"CENTS"}', FTransport.Call(4).Body);
end;

procedure TParceleCartUnitTests.U16_CartaoESegredoNaoAparecemNoErro;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(400, 'error-400');
  FTransport.FailNetwork;
  try
    Sdk.Charges.PayWithCreditCard(CardRequest);
    Fail('esperava EParceleCartBadRequest');
  except
    on E: EParceleCart do
    begin
      CheckNoSecrets(E.Message, 'Message');
      CheckNoSecrets(E.ResponseBody, 'ResponseBody');
      CheckNoSecrets(E.ApiPath, 'ApiPath');
      CheckNoSecrets(ParceleCartJoin(E.Messages, '; '), 'Messages');
    end;
  end;
  try
    Sdk.Charges.PayWithCreditCard(CardRequest);
    Fail('esperava EParceleCartConnection');
  except
    on E: EParceleCartConnection do
      CheckNoSecrets(E.Message, 'Message de conexao');
  end;
end;

procedure TParceleCartUnitTests.U16_TokenNaoApareceNoErro;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(401, 'error-401');
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(401, 'error-401');
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCartAuthentication');
  except
    on E: EParceleCartAuthentication do
    begin
      CheckNoSecrets(E.Message, 'Message');
      CheckNoSecrets(E.ResponseBody, 'ResponseBody');
    end;
  end;
end;

{ Configuracao }

procedure TParceleCartUnitTests.U17_IdVazioRecusadoAntesDaApi;
begin
  try
    Sdk.Sales.Get('  ');
    Fail('esperava EParceleCartArgument');
  except
    on E: EParceleCartArgument do
      CheckEquals('Informe o id da venda.', E.Message);
  end;
  CheckEquals(0, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U17_UrlDoAmbiente;
var
  Options: TParceleCartOptions;
  Created: TParceleCartClient;
begin
  Options := ParceleCartOptions('a', 'b', peSandbox);
  Options.Transport := FTransportRef;
  Created := TParceleCartClient.Create(Options);
  try
    CheckEquals('https://api-sandbox.parcelecart.com.br', Created.BaseUrl);
  finally
    Created.Free;
  end;

  Options := ParceleCartOptions('a', 'b', peProduction);
  Options.Transport := FTransportRef;
  Created := TParceleCartClient.Create(Options);
  try
    CheckEquals('https://api.parcelecart.com.br', Created.BaseUrl);
  finally
    Created.Free;
  end;

  Options := ParceleCartOptions('a', 'b', peNotSet);
  Options.BaseUrl := 'https://homolog.exemplo.local/api/';
  Options.Transport := FTransportRef;
  Created := TParceleCartClient.Create(Options);
  try
    CheckEquals('https://homolog.exemplo.local/api', Created.BaseUrl);
  finally
    Created.Free;
  end;
  CheckEquals(0, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U17_OpcoesInvalidas;
var
  Options: TParceleCartOptions;
  Invalid: Integer;
begin
  Options := ParceleCartOptions('', 'b', peSandbox);
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'Informe o ClientId.');

  Options := ParceleCartOptions('a', ' ', peSandbox);
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'Informe o ClientSecret.');

  Options := ParceleCartOptions('a', 'b', peNotSet);
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'Informe o Environment: peSandbox ou peProduction.');

  Invalid := 7;
  Options := ParceleCartOptions('a', 'b', peSandbox);
  Options.Environment := TParceleCartEnvironment(Invalid);
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'Environment inv'#225'lido');

  Options := ParceleCartOptions('a', 'b', peNotSet);
  Options.BaseUrl := 'api.teste';
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'BaseUrl');

  Options := ParceleCartOptions('a', 'b', peSandbox);
  Options.TimeoutMs := 0;
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'TimeoutMs');

  Options := ParceleCartOptions('a', 'b', peSandbox);
  Options.MaxRetries := -1;
  Options.Transport := FTransportRef;
  CheckInvalidOptions(Options, 'MaxRetries');
end;

procedure TParceleCartUnitTests.U17_VersaoIgualAoBossJson;
var
  BossFile: string;
  Json: TParceleCartJson;
begin
  { boss.json fica na raiz do sdk, ao lado da pasta fixtures. }
  BossFile := ExtractFilePath(ExcludeTrailingPathDelimiter(FixturesDir)) + 'boss.json';
  Check(FileExists(BossFile), 'nao achei ' + BossFile);
  Json := JsonParse(ReadFileUtf8(BossFile));
  try
    CheckEquals(ParceleCartSdkVersion, JsonGetString(Json, 'version'));
    CheckEquals('delphi/src/', JsonGetString(Json, 'mainsrc'));
  finally
    Json.Free;
  end;
end;

{ Especificos do Delphi }

procedure TParceleCartUnitTests.UD01_AcentosEmUtf8EJson;
const
  Acao = 'a'#231#227'o '#199;
  PersonName = 'Jo'#227'o Concei'#231#227'o';
var
  Bytes: TParceleCartBytes;
  Customer, Parsed: TCustomer;
  JsonText: string;
  Json: TParceleCartJson;
  Response: TMessageResponse;
begin
  { "acao C": a, c cedilha, a til, o, espaco, C cedilha maiusculo. }
  Bytes := ParceleCartStringToUtf8(Acao);
  CheckEquals('61C3A7C3A36F20C387', BytesToHex(Bytes), 'bytes UTF-8');
  CheckEquals(Acao, ParceleCartUtf8ToString(Bytes), 'ida e volta UTF-8');

  { No JSON enviado, tudo fora do ASCII vira \uXXXX. }
  Customer := NewCustomer;
  Customer.name := PersonName;
  JsonText := JsonToTextAndFree(CustomerToJson(Customer));
  CheckEquals('{"name":"Jo\u00e3o Concei\u00e7\u00e3o"}', JsonText);

  { E volta igual, tanto do escape quanto do texto cru. }
  Json := JsonParse(JsonText);
  try
    Parsed := JsonToCustomer(Json);
  finally
    Json.Free;
  end;
  CheckEquals(PersonName, Parsed.name, 'escape \u');
  Json := JsonParse('{"name":"' + PersonName + '"}');
  try
    Parsed := JsonToCustomer(Json);
  finally
    Json.Free;
  end;
  CheckEquals(PersonName, Parsed.name, 'texto cru');

  { Resposta da API com acento (o transporte ja entrega texto). }
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '{"message":"Cobran'#231'a cancelada: ' + Acao + '"}');
  Response := Sdk.PaymentLinks.Cancel('x');
  CheckEquals('Cobran'#231'a cancelada: ' + Acao, Response.message);
end;

procedure TParceleCartUnitTests.UD02_SeparadorDecimalVirgula;
var
  Saved: Char;
  Value: Currency;
  Link: TPaymentLink;
  Req: TPaymentLinkRequest;
  Json: TParceleCartJson;
  JsonText: string;
begin
  Saved := GetGlobalDecimalSeparator;
  SetGlobalDecimalSeparator(',');
  try
    CheckEquals('150.75', ParceleCartCurrencyToText(150.75));
    Check(ParceleCartTextToCurrency('150.75', Value), 'le 150.75');
    Check(Value = 150.75, 'valor lido = 150.75');
    Check(not ParceleCartTextToCurrency('150,75', Value), 'virgula nao e decimal no JSON');

    Json := JsonParse(LoadFixture('payment-link-create'));
    try
      Link := JsonToPaymentLink(Json);
    finally
      Json.Free;
    end;
    Check(Link.HasValueLiquid and (Link.valueLiquid = 150.75), 'fixture valueLiquid = 150.75');

    Req := NewPaymentLinkRequest;
    Req.valueLiquid := 150.75;
    JsonText := JsonToTextAndFree(PaymentLinkRequestToJson(Req));
    CheckEquals('{"valueLiquid":150.75}', JsonText);
  finally
    SetGlobalDecimalSeparator(Saved);
  end;
end;

{ Transporte seguro (CONTRIBUTING.md) }

procedure TParceleCartUnitTests.U03_LoginComFalhaCompartilhadoEntreThreads;
var
  First, Second: TCancelThread;
begin
  { Um unico passo cadastrado e demorado: se a segunda thread fizesse o proprio
    login, o transporte falso responderia "chamada inesperada" (erro de
    conexao) e o teste falharia. }
  FTransport.RespondSlow(401, LoadFixture('error-401'), 500);
  Sdk;
  First := TCancelThread.Create(FClient, 'a');
  Second := TCancelThread.Create(FClient, 'b');
  try
    First.WaitFor;
    Second.WaitFor;
    Check(Pos('EParceleCartAuthentication', First.Error) = 1, 'thread 1: ' + First.Error);
    Check(Pos('EParceleCartAuthentication', Second.Error) = 1, 'thread 2: ' + Second.Error);
    Check(Pos('Credenciais inv'#225'lidas', First.Error) > 0, 'mesma mensagem (1): ' + First.Error);
    Check(Pos('Credenciais inv'#225'lidas', Second.Error) > 0, 'mesma mensagem (2): ' + Second.Error);
  finally
    First.Free;
    Second.Free;
  end;
  CheckEquals(1, FTransport.CallCount, 'um login so para as duas threads');

  { A falha nao fica "grudada": a proxima chamada tenta um login novo. }
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.RespondFixture(200, 'payment-link-cancel');
  Sdk.PaymentLinks.Cancel('c');
  CheckEquals(3, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U15_CorpoSoComEspacosContaComoVazio;
var
  Req: TOrderUpsertRequest;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(200, '  '#13#10#9' ');
  Req := NewOrderUpsertRequest;
  Req.idTypeAllocated := 'x';
  Req.typeAllocated := TypeAllocated_PAYMENTS;
  Sdk.Orders.Upsert(Req);
  CheckEquals(2, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U16_NuncaSegueRedirecionamento;
begin
  FTransport.RespondFixture(200, 'auth-login');
  FTransport.Respond(307, '');
  FTransport.Respond(302, '');
  try
    Sdk.Charges.PayWithCreditCard(CardRequest);
    Fail('esperava EParceleCart (307)');
  except
    on E: EParceleCart do
    begin
      Check(E.ClassType = EParceleCart, 'classe base: ' + E.ClassName);
      CheckEquals(307, E.Status);
      CheckNoSecrets(E.Message, 'Message');
    end;
  end;
  CheckEquals(2, FTransport.CallCount, 'o POST nao foi reenviado');

  { GET com 3xx tambem nao e repetido nem seguido. }
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCart (302)');
  except
    on E: EParceleCart do
      CheckEquals(302, E.Status);
  end;
  CheckEquals(3, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U16_Login2xxQueNaoEJsonNaoExpoeOCorpo;
begin
  { Login que responde 200 com texto: o corpo pode ter o token e nao vai no erro. }
  FTransport.Respond(200, 'token=' + FixtureToken('auth-login'));
  try
    Sdk.Sales.Get('venda-1');
    Fail('esperava EParceleCart');
  except
    on E: EParceleCart do
    begin
      CheckEquals(200, E.Status);
      CheckEquals('', E.ResponseBody);
      CheckNoSecrets(E.Message, 'Message');
    end;
  end;
  CheckEquals(1, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.U17_IdPontoOuPontoPontoRecusado;
begin
  try
    Sdk.PaymentLinks.Cancel('..');
    Fail('esperava EParceleCartArgument (..)');
  except
    on E: EParceleCartArgument do
      CheckEquals('Informe o id do link de pagamento.', E.Message);
  end;
  try
    Sdk.PaymentLinks.Get(' . ');
    Fail('esperava EParceleCartArgument (.)');
  except
    on E: EParceleCartArgument do
      CheckEquals('Informe o id do link de pagamento.', E.Message);
  end;
  CheckEquals(0, FTransport.CallCount);
end;

procedure TParceleCartUnitTests.UD01_Utf8ComByteInvalidoNaoApagaOCorpo;
var
  Bytes: TParceleCartBytes;
  Decoded: string;
  Json: TParceleCartJson;
  Response: TMessageResponse;
begin
  { "a", um byte que nao e UTF-8 valido ($FF), "b". }
  SetLength(Bytes, 3);
  Bytes[0] := Ord('a');
  Bytes[1] := $FF;
  Bytes[2] := Ord('b');
  Decoded := ParceleCartUtf8ToString(Bytes);
  { Windows Vista ou mais novo troca o byte pelo caractere de substituicao
    (3 letras); o XP descarta (2 letras). Nunca vira texto vazio. }
  Check((Length(Decoded) = 2) or (Length(Decoded) = 3), 'tamanho: ' + IntToStr(Length(Decoded)));
  CheckEquals('a', Copy(Decoded, 1, 1));
  CheckEquals('b', Copy(Decoded, Length(Decoded), 1));

  { Corpo JSON com um byte ruim continua legivel. }
  Bytes := ParceleCartStringToUtf8('{"message":"Link cancelado X"}');
  Bytes[Length(Bytes) - 3] := $FF;
  Json := JsonParse(ParceleCartUtf8ToString(Bytes));
  try
    Response := JsonToMessageResponse(Json);
  finally
    Json.Free;
  end;
  CheckEquals('Link cancelado ', Copy(Response.message, 1, 15));
end;

procedure TParceleCartUnitTests.UD03_GuardaDeProducaoPeloHost;
begin
  { Producao: pelo host, em qualquer grafia. }
  CheckProduction('', 'https://api.parcelecart.com.br', True);
  CheckProduction('', 'https://api.parcelecart.com.br/', True);
  CheckProduction('', 'https://api.parcelecart.com.br:443', True);
  CheckProduction('', 'https://API.ParceleCart.com.br/v1', True);
  CheckProduction('', 'https://api.parcelecart.com.br./', True);
  CheckProduction('', 'https://usuario:senha@api.parcelecart.com.br', True);
  CheckProduction('production', '', True);
  CheckProduction('production', 'https://api-sandbox.parcelecart.com.br', True);
  { Sem host legivel: na duvida, conta como producao (e recusa). }
  CheckProduction('', 'api.parcelecart.com.br', True);
  CheckProduction('', 'https://', True);
  { Nao e producao. }
  CheckProduction('', 'https://api.parcelecart.com.br.evil.test', False);
  CheckProduction('', 'https://evil.test/api.parcelecart.com.br', False);
  CheckProduction('', 'https://evil.test?u=//api.parcelecart.com.br', False);
  CheckProduction('', 'https://api-sandbox.parcelecart.com.br', False);
  CheckProduction('', 'http://127.0.0.1:3000', False);
  CheckProduction('sandbox', '', False);
  CheckProduction('', '', False);
end;

procedure TParceleCartUnitTests.UD04_NewXxxPreencheOsPadroesDaApi;
var
  Bolepix: TBoletoPixRequest;
  Card: TCreditCardChargeRequest;
  Json: TParceleCartJson;
  Parsed: TBoletoPixRequest;
begin
  { Bolepix: os tres booleanos obrigatorios tem padrao true no contrato. Sem
    isso, quem esquecesse showPixOnPDF geraria um boleto sem Pix. }
  Bolepix := NewBoletoPixRequest;
  Check(Bolepix.payment.showPixOnPDF, 'showPixOnPDF');
  Check(Bolepix.payment.showDocument, 'showDocument');
  Check(Bolepix.payment.showImagesBase64, 'showImagesBase64');
  CheckEquals('{"payment":{"valueLiquid":0,"showPixOnPDF":true,"showDocument":true,"showImagesBase64":true}}',
    JsonToTextAndFree(BoletoPixRequestToJson(Bolepix)));

  { Cartao: paymentMethod vem CREDIT_CARD; o padrao numerico (installment = 18)
    NAO e aplicado: parcelas sao decisao de quem cobra. }
  Card := NewCreditCardChargeRequest;
  CheckEquals('CREDIT_CARD', Card.payment.paymentMethod);
  CheckEquals(0, Card.payment.installment, 'installment nao recebe o padrao 18');
  CheckEquals('{"payment":{"paymentMethod":"CREDIT_CARD","installment":0},' +
    '"cardInfo":{"month":0,"year":0},"paymentLink":{"valueBrute":0}}',
    JsonToTextAndFree(CreditCardChargeRequestToJson(Card)));

  { Na leitura vale so o que veio: sem os padroes, inclusive em objeto
    aninhado que nao veio. }
  Json := JsonParse('{"payment":{}}');
  try
    Parsed := JsonToBoletoPixRequest(Json);
  finally
    Json.Free;
  end;
  Check(not Parsed.payment.showPixOnPDF, 'leitura: payment vazio');
  Json := JsonParse('{}');
  try
    Parsed := JsonToBoletoPixRequest(Json);
  finally
    Json.Free;
  end;
  Check(not Parsed.payment.showPixOnPDF, 'leitura: sem payment');
end;

initialization
  RegisterTest(TParceleCartUnitTests.Suite);
end.
