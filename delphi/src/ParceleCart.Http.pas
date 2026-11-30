unit ParceleCart.Http;

{ Nucleo HTTP do SDK ParceleCart.

  - IParceleCartTransport: quem de fato envia a requisicao. O padrao e
    TParceleCartWinHttpTransport (unit ParceleCart.WinHttp); os testes usam
    um transporte falso. Para usar outro cliente HTTP (Indy, Synapse,
    THTTPClient...), implemente esta interface.
  - IParceleCartRuntime: relogio (UTC) e espera entre tentativas. Trocado
    nos testes.
  - TParceleCartRequester: login automatico, token em memoria, renovacao
    antes de vencer, um novo login e UMA repeticao quando a API responde 401,
    repeticao de GET em falha de rede, 429, 502, 503 e 504, e traducao das
    respostas fora de 2xx em excecoes (ParceleCart.Errors).
  - Login com falha tambem e compartilhado: quem estava esperando o mesmo
    login recebe o mesmo erro, sem um login por chamada.
  - 3xx e erro como qualquer status fora de 2xx (o transporte nao segue
    redirecionamento). Resposta 2xx que nao e JSON vira erro SEM o corpo.
  - Id '.' ou '..' em parametro de caminho e recusado antes da chamada.

  POST nunca e repetido (exceto o unico reenvio depois do 401), para nao
  cobrar duas vezes.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, SyncObjs, ParceleCart.Text, ParceleCart.Json, ParceleCart.Errors;

const
  /// <summary>Versao do SDK, enviada no User-Agent. Igual ao "version" do boss.json (ha teste).</summary>
  ParceleCartSdkVersion = '0.1.0';
  ParceleCartUserAgent = 'parcelecart-sdk-delphi/' + ParceleCartSdkVersion;
  ParceleCartSandboxUrl = 'https://api-sandbox.parcelecart.com.br';
  ParceleCartProductionUrl = 'https://api.parcelecart.com.br';
  ParceleCartDefaultTimeoutMs = 30000;
  ParceleCartDefaultMaxRetries = 2;

type
  /// <summary>Metodo HTTP.</summary>
  TParceleCartHttpMethod = (hmGet, hmPost);

  /// <summary>Um cabecalho HTTP.</summary>
  TParceleCartHttpHeader = record
    Name: string;
    Value: string;
  end;

  TParceleCartHttpHeaders = array of TParceleCartHttpHeader;

  /// <summary>Requisicao pronta para o transporte.</summary>
  TParceleCartHttpRequest = record
    Method: TParceleCartHttpMethod;
    /// <summary>URL completa, ja com a consulta codificada.</summary>
    Url: string;
    Headers: TParceleCartHttpHeaders;
    /// <summary>False: nao envia corpo nem Content-Type.</summary>
    HasBody: Boolean;
    /// <summary>JSON (ASCII puro). O transporte envia em UTF-8.</summary>
    Body: string;
    TimeoutMs: Integer;
  end;

  /// <summary>Resposta do transporte. Body ja convertido de UTF-8.</summary>
  TParceleCartHttpResponse = record
    StatusCode: Integer;
    Body: string;
  end;

  /// <summary>O transporte lanca quando o tempo acabou sem resposta.</summary>
  EParceleCartTransportTimeout = class(Exception);

  /// <summary>O transporte lanca quando nao conseguiu falar com o servidor.</summary>
  EParceleCartTransportError = class(Exception);

  /// <summary>
  ///   Envia uma requisicao HTTP e devolve status e corpo, SEM lancar excecao
  ///   para status fora de 2xx. Em falha de rede, lanca qualquer excecao
  ///   (EParceleCartTransportTimeout quando for tempo esgotado).
  /// </summary>
  IParceleCartTransport = interface
    ['{6D0B2F7A-3C1E-4B8E-9A55-2F1C7D9E0B41}']
    function Send(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
  end;

  /// <summary>Relogio e espera. So precisa trocar em testes.</summary>
  IParceleCartRuntime = interface
    ['{0E5C9B1D-7A42-4F06-8C3B-5D2E8A61F7C9}']
    /// <summary>Data e hora atuais em UTC.</summary>
    function NowUtc: TDateTime;
    /// <summary>Espera antes de repetir uma consulta.</summary>
    procedure Wait(AMilliseconds: Integer);
  end;

  /// <summary>Relogio do Windows e Sleep de verdade.</summary>
  TParceleCartSystemRuntime = class(TInterfacedObject, IParceleCartRuntime)
  public
    function NowUtc: TDateTime;
    procedure Wait(AMilliseconds: Integer);
  end;

  /// <summary>
  ///   Faz as chamadas: autenticacao, retentativas e erros. Uso interno do
  ///   TParceleCartClient (pode ser usado direto para rotas novas).
  /// </summary>
  TParceleCartRequester = class
  private
    FTransport: IParceleCartTransport;
    FRuntime: IParceleCartRuntime;
    FBaseUrl: string;
    FTimeoutMs: Integer;
    FMaxRetries: Integer;
    FClientId: string;
    FClientSecret: string;
    FLock: TCriticalSection;
    FToken: string;
    FTokenExpiresAt: TDateTime;
    { Cada tentativa de login que termina (com ou sem sucesso) soma 1. }
    FLoginSerial: Integer;
    { Dados do ultimo login que falhou, para devolver o mesmo erro a quem
      estava esperando por ele (sem um login por chamada). }
    FLoginFailed: Boolean;
    FLoginErrorClass: EParceleCartClass;
    FLoginErrorMessage: string;
    FLoginErrorStatus: Integer;
    FLoginErrorMessages: TParceleCartStringArray;
    FLoginErrorApiPath: string;
    FLoginErrorBody: string;
    function Send(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
      AHasBody: Boolean; const AToken: string): TParceleCartHttpResponse;
    function MakeConnectionError(AError: Exception): EParceleCart;
    procedure WaitBeforeRetry(AAttempt: Integer);
    function Login: string;
    procedure RememberLoginError(AError: Exception);
    function SharedLoginError: EParceleCart;
    function GetToken: string;
    procedure InvalidateToken(const AToken: string);
  public
    constructor Create(const ATransport: IParceleCartTransport; const ARuntime: IParceleCartRuntime;
      const ABaseUrl: string; ATimeoutMs, AMaxRetries: Integer; const AClientId, AClientSecret: string);
    destructor Destroy; override;
    /// <summary>
    ///   Envia e devolve a resposta 2xx. AAuthenticated = False so nas rotas de
    ///   autenticacao (sem Authorization). Lanca EParceleCart* fora de 2xx.
    /// </summary>
    function Execute(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
      AHasBody, AAuthenticated: Boolean): TParceleCartHttpResponse;
    /// <summary>Como Execute, e le o corpo como JSON (nil se vazio). Quem chama libera.</summary>
    function Request(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
      AHasBody, AAuthenticated: Boolean): TParceleCartJson;
    property BaseUrl: string read FBaseUrl;
  end;

/// <summary>'GET' ou 'POST'.</summary>
function ParceleCartMethodName(AMethod: TParceleCartHttpMethod): string;

/// <summary>Valor do cabecalho (sem diferenciar maiusculas); '' se nao houver.</summary>
function ParceleCartFindHeader(const AHeaders: TParceleCartHttpHeaders; const AName: string): string;

/// <summary>Codifica um parametro de caminho. Vazio: EParceleCartArgument('Informe ' + ADescription + '.').</summary>
function ParceleCartPathSegment(const AValue, ADescription: string): string;

/// <summary>Le o "exp" do JWT (sem validar a assinatura). False se nao der.</summary>
function ParceleCartReadJwtExpiry(const AToken: string; out AExpiresAtUtc: TDateTime): Boolean;

/// <summary>Le o corpo de uma resposta 2xx: vazio -> nil; nao JSON -> EParceleCart.</summary>
function ParceleCartParseSuccessBody(const AResponse: TParceleCartHttpResponse): TParceleCartJson;

implementation

uses
  Windows;

const
  UnixEpochDays = 25569.0;
  SecondsPerDay = 86400.0;
  { Renova quando faltar menos de 60 s. }
  RenewMarginDays = 60.0 / 86400.0;
  { Validade usada quando o token nao traz "exp" legivel: 240 minutos. }
  DefaultLifetimeDays = 240.0 / 1440.0;
  LoginPath = '/v1/auth/login';

{ TParceleCartSystemRuntime }

function TParceleCartSystemRuntime.NowUtc: TDateTime;
var
  SystemTime: TSystemTime;
begin
  GetSystemTime(SystemTime);
  Result := SystemTimeToDateTime(SystemTime);
end;

procedure TParceleCartSystemRuntime.Wait(AMilliseconds: Integer);
begin
  if AMilliseconds > 0 then
    Windows.Sleep(AMilliseconds);
end;

{ Funcoes }

function ParceleCartMethodName(AMethod: TParceleCartHttpMethod): string;
begin
  if AMethod = hmPost then
    Result := 'POST'
  else
    Result := 'GET';
end;

function ParceleCartFindHeader(const AHeaders: TParceleCartHttpHeaders; const AName: string): string;
var
  I: Integer;
begin
  Result := '';
  for I := 0 to High(AHeaders) do
    if SameText(AHeaders[I].Name, AName) then
    begin
      Result := AHeaders[I].Value;
      Exit;
    end;
end;

procedure AddHeader(var AHeaders: TParceleCartHttpHeaders; const AName, AValue: string);
var
  N: Integer;
begin
  N := Length(AHeaders);
  SetLength(AHeaders, N + 1);
  AHeaders[N].Name := AName;
  AHeaders[N].Value := AValue;
end;

function BuildHeaders(const AToken: string; AHasBody: Boolean): TParceleCartHttpHeaders;
begin
  Result := nil;
  AddHeader(Result, 'Accept', 'application/json');
  AddHeader(Result, 'User-Agent', ParceleCartUserAgent);
  if AToken <> '' then
    AddHeader(Result, 'Authorization', 'Bearer ' + AToken);
  if AHasBody then
    AddHeader(Result, 'Content-Type', 'application/json');
end;

function ParceleCartPathSegment(const AValue, ADescription: string): string;
var
  Value: string;
begin
  Value := Trim(AValue);
  { "." e ".." mudariam a rota (o servidor normaliza esses segmentos). }
  if (Value = '') or (Value = '.') or (Value = '..') then
    raise EParceleCartArgument.Create('Informe ' + ADescription + '.');
  Result := ParceleCartUrlEncode(Value);
end;

function ParceleCartReadJwtExpiry(const AToken: string; out AExpiresAtUtc: TDateTime): Boolean;
var
  I, FirstDot, SecondDot: Integer;
  Payload: string;
  Claims: TParceleCartJson;
  Expiry: Int64;
begin
  Result := False;
  AExpiresAtUtc := 0;
  FirstDot := 0;
  SecondDot := 0;
  for I := 1 to Length(AToken) do
    if AToken[I] = '.' then
    begin
      if FirstDot = 0 then
        FirstDot := I
      else if SecondDot = 0 then
        SecondDot := I;
    end;
  if (FirstDot = 0) or (SecondDot <= FirstDot + 1) then
    Exit;
  Payload := Copy(AToken, FirstDot + 1, SecondDot - FirstDot - 1);
  Claims := nil;
  try
    Claims := JsonParse(ParceleCartUtf8ToString(ParceleCartBase64UrlDecode(Payload)));
  except
    on Exception do
      Claims := nil;
  end;
  if Claims = nil then
    Exit;
  try
    { Ate o ano 9999, para nao estourar o TDateTime. }
    if JsonGetInt64(Claims, 'exp', Expiry) and (Expiry > 0) and (Expiry < 253402300800) then
    begin
      AExpiresAtUtc := UnixEpochDays + (Expiry / SecondsPerDay);
      Result := True;
    end;
  finally
    Claims.Free;
  end;
end;

function ParceleCartParseSuccessBody(const AResponse: TParceleCartHttpResponse): TParceleCartJson;
begin
  Result := nil;
  { Vazio ou so com espacos/quebras de linha conta como vazio. }
  if Trim(AResponse.Body) = '' then
    Exit;
  try
    Result := JsonParse(AResponse.Body);
  except
    { O erro NAO leva o corpo: no login ele poderia trazer o token. }
    on EParceleCartJson do
      raise EParceleCart.CreateDetailed('ParceleCart respondeu ' + IntToStr(AResponse.StatusCode) +
        ' com um corpo que n'#227'o '#233' JSON', AResponse.StatusCode, ParceleCartNoStrings, '', '');
  end;
end;

function IsRetryableStatus(AStatus: Integer): Boolean;
begin
  Result := (AStatus = 429) or (AStatus = 502) or (AStatus = 503) or (AStatus = 504);
end;

{ TParceleCartRequester }

constructor TParceleCartRequester.Create(const ATransport: IParceleCartTransport; const ARuntime: IParceleCartRuntime;
  const ABaseUrl: string; ATimeoutMs, AMaxRetries: Integer; const AClientId, AClientSecret: string);
begin
  inherited Create;
  if ATransport = nil then
    raise EParceleCartArgument.Create('Informe o transporte HTTP.');
  FTransport := ATransport;
  if ARuntime = nil then
    FRuntime := TParceleCartSystemRuntime.Create
  else
    FRuntime := ARuntime;
  FBaseUrl := ABaseUrl;
  FTimeoutMs := ATimeoutMs;
  FMaxRetries := AMaxRetries;
  FClientId := AClientId;
  FClientSecret := AClientSecret;
  FLock := TCriticalSection.Create;
  FToken := '';
  FTokenExpiresAt := 0;
  FLoginSerial := 0;
  FLoginFailed := False;
  FLoginErrorClass := EParceleCart;
end;

destructor TParceleCartRequester.Destroy;
begin
  FLock.Free;
  FTransport := nil;
  FRuntime := nil;
  inherited Destroy;
end;

function TParceleCartRequester.MakeConnectionError(AError: Exception): EParceleCart;
begin
  if AError is EParceleCartTransportTimeout then
    Result := EParceleCartConnection.CreateDetailed('Sem resposta da ParceleCart em ' +
      ParceleCartFloatToText(FTimeoutMs / 1000) + ' s', 0, ParceleCartNoStrings, '', '')
  else
    Result := EParceleCartConnection.CreateDetailed('N'#227'o foi poss'#237'vel conectar '#224' ParceleCart: ' +
      AError.Message, 0, ParceleCartNoStrings, '', '');
end;

procedure TParceleCartRequester.WaitBeforeRetry(AAttempt: Integer);
var
  Base: Double;
  I: Integer;
begin
  { 0,5 s, 1 s, 2 s..., com variacao de 20% para mais ou para menos. }
  Base := 500;
  for I := 1 to AAttempt do
    Base := Base * 2;
  if RandSeed = 0 then
    Randomize;
  FRuntime.Wait(Round(Base * (0.8 + Random * 0.4)));
end;

function TParceleCartRequester.Send(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
  AHasBody: Boolean; const AToken: string): TParceleCartHttpResponse;
var
  HttpRequest: TParceleCartHttpRequest;
  Attempt, Retries: Integer;
  Done: Boolean;
  Failure: EParceleCart;
begin
  Result.StatusCode := 0;
  Result.Body := '';
  HttpRequest.Method := AMethod;
  HttpRequest.Url := FBaseUrl + APath;
  if AQuery <> '' then
    HttpRequest.Url := HttpRequest.Url + '?' + AQuery;
  HttpRequest.Headers := BuildHeaders(AToken, AHasBody);
  HttpRequest.HasBody := AHasBody;
  if AHasBody then
    HttpRequest.Body := ABody
  else
    HttpRequest.Body := '';
  HttpRequest.TimeoutMs := FTimeoutMs;

  { POST nunca e repetido aqui: repetir uma cobranca pode cobrar duas vezes. }
  if AMethod = hmGet then
    Retries := FMaxRetries
  else
    Retries := 0;

  Attempt := 0;
  Done := False;
  while not Done do
  begin
    Failure := nil;
    try
      Result := FTransport.Send(HttpRequest);
    except
      on EParceleCart do
        raise;
      on E: Exception do
        Failure := MakeConnectionError(E);
    end;
    if Failure <> nil then
    begin
      if Attempt < Retries then
      begin
        Failure.Free;
        WaitBeforeRetry(Attempt);
        Inc(Attempt);
      end
      else
        raise Failure;
    end
    else if IsRetryableStatus(Result.StatusCode) and (Attempt < Retries) then
    begin
      WaitBeforeRetry(Attempt);
      Inc(Attempt);
    end
    else
      Done := True;
  end;

  if (Result.StatusCode < 200) or (Result.StatusCode > 299) then
    raise ParceleCartErrorFromResponse(Result.StatusCode, Result.Body);
end;

function TParceleCartRequester.Login: string;
var
  Body: TParceleCartJson;
  BodyText: string;
  Response: TParceleCartHttpResponse;
  Json: TParceleCartJson;
begin
  Body := JsonNewObject;
  try
    JsonPutString(Body, 'clientId', FClientId);
    JsonPutString(Body, 'clientSecret', FClientSecret);
    BodyText := JsonToText(Body);
  finally
    Body.Free;
  end;
  Response := Send(hmPost, LoginPath, '', BodyText, True, '');
  Json := ParceleCartParseSuccessBody(Response);
  try
    Result := JsonGetString(Json, 'token');
  finally
    Json.Free;
  end;
  if Result = '' then
    raise EParceleCartAuthentication.CreateDetailed('ParceleCart n'#227'o devolveu o token no login',
      Response.StatusCode, ParceleCartNoStrings, '', '');
end;

procedure TParceleCartRequester.RememberLoginError(AError: Exception);
begin
  FLoginFailed := True;
  FLoginErrorMessage := AError.Message;
  if AError is EParceleCart then
  begin
    FLoginErrorClass := EParceleCartClass(AError.ClassType);
    FLoginErrorStatus := EParceleCart(AError).Status;
    FLoginErrorMessages := EParceleCart(AError).Messages;
    FLoginErrorApiPath := EParceleCart(AError).ApiPath;
    FLoginErrorBody := EParceleCart(AError).ResponseBody;
  end
  else
  begin
    FLoginErrorClass := EParceleCart;
    FLoginErrorStatus := 0;
    FLoginErrorMessages := nil;
    FLoginErrorApiPath := '';
    FLoginErrorBody := '';
  end;
end;

function TParceleCartRequester.SharedLoginError: EParceleCart;
begin
  { Mesma classe e mesmos dados do erro do login que esta chamada esperou. }
  Result := FLoginErrorClass.CreateDetailed(FLoginErrorMessage, FLoginErrorStatus,
    FLoginErrorMessages, FLoginErrorApiPath, FLoginErrorBody);
end;

function TParceleCartRequester.GetToken: string;
var
  SerialBefore: Integer;
  ExpiresAt: TDateTime;
begin
  { Um login por vez: chamadas simultaneas esperam e reaproveitam o token.
    O numero de logins terminados e lido ANTES de esperar a trava: se mudar
    enquanto esta chamada esperava e o login falhou, ela recebe o mesmo erro,
    sem fazer outro login. }
  SerialBefore := FLoginSerial;
  FLock.Acquire;
  try
    if (FToken <> '') and (FRuntime.NowUtc < FTokenExpiresAt - RenewMarginDays) then
    begin
      Result := FToken;
      Exit;
    end;
    if (FLoginSerial <> SerialBefore) and FLoginFailed then
      raise SharedLoginError;
    FToken := '';
    try
      FToken := Login;
    except
      on E: Exception do
      begin
        RememberLoginError(E);
        Inc(FLoginSerial);
        raise;
      end;
    end;
    FLoginFailed := False;
    Inc(FLoginSerial);
    if not ParceleCartReadJwtExpiry(FToken, ExpiresAt) then
      ExpiresAt := FRuntime.NowUtc + DefaultLifetimeDays;
    FTokenExpiresAt := ExpiresAt;
    Result := FToken;
  finally
    FLock.Release;
  end;
end;

procedure TParceleCartRequester.InvalidateToken(const AToken: string);
begin
  FLock.Acquire;
  try
    if FToken = AToken then
    begin
      FToken := '';
      FTokenExpiresAt := 0;
    end;
  finally
    FLock.Release;
  end;
end;

function TParceleCartRequester.Execute(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
  AHasBody, AAuthenticated: Boolean): TParceleCartHttpResponse;
var
  Token: string;
  Retry: Boolean;
begin
  Result.StatusCode := 0;
  Result.Body := '';
  if not AAuthenticated then
  begin
    Result := Send(AMethod, APath, AQuery, ABody, AHasBody, '');
    Exit;
  end;

  Token := GetToken;
  Retry := False;
  try
    Result := Send(AMethod, APath, AQuery, ABody, AHasBody, Token);
  except
    on EParceleCartAuthentication do
    begin
      { Token recusado: descarta, faz login de novo e repete UMA vez. }
      InvalidateToken(Token);
      Retry := True;
    end;
  end;
  if Retry then
  begin
    Token := GetToken;
    Result := Send(AMethod, APath, AQuery, ABody, AHasBody, Token);
  end;
end;

function TParceleCartRequester.Request(AMethod: TParceleCartHttpMethod; const APath, AQuery, ABody: string;
  AHasBody, AAuthenticated: Boolean): TParceleCartJson;
var
  Response: TParceleCartHttpResponse;
begin
  Response := Execute(AMethod, APath, AQuery, ABody, AHasBody, AAuthenticated);
  Result := ParceleCartParseSuccessBody(Response);
end;

end.
