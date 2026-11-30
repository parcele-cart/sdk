unit ParceleCartTestSupport;

{ Apoio aos testes: transporte HTTP falso, relogio falso e leitura das
  respostas de exemplo de ../../fixtures.

  O transporte falso responde na ordem em que os passos foram cadastrados e
  guarda cada chamada (metodo, URL, cabecalhos, corpo). E seguro para varias
  threads (teste U03).

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, Classes, SyncObjs, ParceleCart.Text, ParceleCart.Json, ParceleCart.Http;

const
  TestBaseUrl = 'https://api.teste.local';
  TestClientId = 'cliente-teste';
  TestClientSecret = 'segredo-de-teste-123';
  TestCardNumber = '4111111111111111';
  TestCardCvv = '123';

type
  TFakeStepKind = (fsRespond, fsNetworkError, fsTimeout);

  TFakeStep = record
    Kind: TFakeStepKind;
    Status: Integer;
    Body: string;
    DelayMs: Integer;
  end;

  TFakeSteps = array of TFakeStep;

  /// <summary>Uma chamada recebida pelo transporte falso.</summary>
  TRecordedCall = record
    Method: string;
    Url: string;
    /// <summary>URL sem o TestBaseUrl (ex.: /v1/auth/login).</summary>
    Path: string;
    Headers: TParceleCartHttpHeaders;
    HasBody: Boolean;
    Body: string;
  end;

  TRecordedCalls = array of TRecordedCall;

  TFakeTransport = class(TInterfacedObject, IParceleCartTransport)
  private
    FLock: TCriticalSection;
    FSteps: TFakeSteps;
    FNext: Integer;
    FCalls: TRecordedCalls;
    procedure AddStep(AKind: TFakeStepKind; AStatus: Integer; const ABody: string; ADelayMs: Integer);
  public
    constructor Create;
    destructor Destroy; override;
    /// <summary>Proxima resposta: status e corpo.</summary>
    procedure Respond(AStatus: Integer; const ABody: string);
    /// <summary>Proxima resposta: status e o conteudo de fixtures/AName.json.</summary>
    procedure RespondFixture(AStatus: Integer; const AName: string);
    /// <summary>Como Respond, mas demora ADelayMs (para o teste de threads).</summary>
    procedure RespondSlow(AStatus: Integer; const ABody: string; ADelayMs: Integer);
    /// <summary>Proxima chamada falha como rede fora do ar.</summary>
    procedure FailNetwork;
    /// <summary>Proxima chamada falha por tempo esgotado.</summary>
    procedure FailTimeout;
    function Send(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
    function CallCount: Integer;
    function Call(AIndex: Integer): TRecordedCall;
    /// <summary>Quantas chamadas foram para este caminho.</summary>
    function CountPath(const APath: string): Integer;
  end;

  TFakeRuntime = class(TInterfacedObject, IParceleCartRuntime)
  private
    FNowUtc: TDateTime;
    FWaits: Integer;
  public
    constructor Create(ANowUtc: TDateTime);
    function NowUtc: TDateTime;
    procedure Wait(AMilliseconds: Integer);
    property Current: TDateTime read FNowUtc write FNowUtc;
    property Waits: Integer read FWaits;
  end;

/// <summary>Pasta fixtures (procura subindo a partir do .exe, ou PARCELECART_FIXTURES_DIR).</summary>
function FixturesDir: string;
/// <summary>Conteudo de fixtures/AName.json (UTF-8).</summary>
function LoadFixture(const AName: string): string;
/// <summary>Campo "token" de uma fixture de login.</summary>
function FixtureToken(const AName: string): string;
/// <summary>Le um arquivo UTF-8 inteiro.</summary>
function ReadFileUtf8(const AFileName: string): string;
/// <summary>Variavel de ambiente ('' se nao existir).</summary>
function EnvVar(const AName: string): string;
/// <summary>Data e hora UTC de um "exp" de JWT (segundos desde 1970).</summary>
function UnixToUtc(ASeconds: Int64): TDateTime;

/// <summary>
///   Host de uma URL: o que vem entre "//" e a proxima "/" (ou "?" ou "#"),
///   sem usuario/senha, sem porta, em minusculas e sem ponto final.
///   Devolve '' se nao der para achar.
/// </summary>
function UrlHost(const AUrl: string): string;

/// <summary>True se a URL aponta para o host de producao (api.parcelecart.com.br).</summary>
function IsProductionUrl(const AUrl: string): Boolean;

/// <summary>
///   Guarda dos cenarios E: producao se PARCELECART_ENVIRONMENT = production,
///   ou se a BaseUrl aponta para o host de producao. BaseUrl informada mas sem
///   host legivel tambem conta como producao (na duvida, recusa).
/// </summary>
function IsProductionTarget(const AEnvironment, ABaseUrl: string): Boolean;

implementation

uses
  Windows;

{ TFakeTransport }

constructor TFakeTransport.Create;
begin
  inherited Create;
  FLock := TCriticalSection.Create;
  FSteps := nil;
  FCalls := nil;
  FNext := 0;
end;

destructor TFakeTransport.Destroy;
begin
  FLock.Free;
  inherited Destroy;
end;

procedure TFakeTransport.AddStep(AKind: TFakeStepKind; AStatus: Integer; const ABody: string; ADelayMs: Integer);
var
  N: Integer;
begin
  FLock.Acquire;
  try
    N := Length(FSteps);
    SetLength(FSteps, N + 1);
    FSteps[N].Kind := AKind;
    FSteps[N].Status := AStatus;
    FSteps[N].Body := ABody;
    FSteps[N].DelayMs := ADelayMs;
  finally
    FLock.Release;
  end;
end;

procedure TFakeTransport.Respond(AStatus: Integer; const ABody: string);
begin
  AddStep(fsRespond, AStatus, ABody, 0);
end;

procedure TFakeTransport.RespondFixture(AStatus: Integer; const AName: string);
begin
  AddStep(fsRespond, AStatus, LoadFixture(AName), 0);
end;

procedure TFakeTransport.RespondSlow(AStatus: Integer; const ABody: string; ADelayMs: Integer);
begin
  AddStep(fsRespond, AStatus, ABody, ADelayMs);
end;

procedure TFakeTransport.FailNetwork;
begin
  AddStep(fsNetworkError, 0, '', 0);
end;

procedure TFakeTransport.FailTimeout;
begin
  AddStep(fsTimeout, 0, '', 0);
end;

function TFakeTransport.Send(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
var
  Step: TFakeStep;
  HasStep: Boolean;
  N: Integer;
begin
  Result.StatusCode := 0;
  Result.Body := '';
  HasStep := False;
  Step.Kind := fsRespond;
  Step.Status := 0;
  Step.Body := '';
  Step.DelayMs := 0;
  FLock.Acquire;
  try
    N := Length(FCalls);
    SetLength(FCalls, N + 1);
    FCalls[N].Method := ParceleCartMethodName(ARequest.Method);
    FCalls[N].Url := ARequest.Url;
    if Copy(ARequest.Url, 1, Length(TestBaseUrl)) = TestBaseUrl then
      FCalls[N].Path := Copy(ARequest.Url, Length(TestBaseUrl) + 1, MaxInt)
    else
      FCalls[N].Path := ARequest.Url;
    FCalls[N].Headers := Copy(ARequest.Headers, 0, Length(ARequest.Headers));
    FCalls[N].HasBody := ARequest.HasBody;
    FCalls[N].Body := ARequest.Body;
    if FNext < Length(FSteps) then
    begin
      Step := FSteps[FNext];
      Inc(FNext);
      HasStep := True;
    end;
  finally
    FLock.Release;
  end;

  if not HasStep then
    raise Exception.Create('chamada inesperada: ' + ParceleCartMethodName(ARequest.Method) + ' ' + ARequest.Url);
  if Step.DelayMs > 0 then
    Windows.Sleep(Step.DelayMs);
  case Step.Kind of
    fsNetworkError:
      raise EParceleCartTransportError.Create('falha de rede simulada');
    fsTimeout:
      raise EParceleCartTransportTimeout.Create('tempo esgotado simulado');
  else
    Result.StatusCode := Step.Status;
    Result.Body := Step.Body;
  end;
end;

function TFakeTransport.CallCount: Integer;
begin
  FLock.Acquire;
  try
    Result := Length(FCalls);
  finally
    FLock.Release;
  end;
end;

function TFakeTransport.Call(AIndex: Integer): TRecordedCall;
begin
  FLock.Acquire;
  try
    if (AIndex < 0) or (AIndex >= Length(FCalls)) then
      raise Exception.Create('chamada ' + IntToStr(AIndex) + ' nao existe (houve ' + IntToStr(Length(FCalls)) + ')');
    Result := FCalls[AIndex];
  finally
    FLock.Release;
  end;
end;

function TFakeTransport.CountPath(const APath: string): Integer;
var
  I: Integer;
begin
  Result := 0;
  FLock.Acquire;
  try
    for I := 0 to High(FCalls) do
      if FCalls[I].Path = APath then
        Inc(Result);
  finally
    FLock.Release;
  end;
end;

{ TFakeRuntime }

constructor TFakeRuntime.Create(ANowUtc: TDateTime);
begin
  inherited Create;
  FNowUtc := ANowUtc;
  FWaits := 0;
end;

function TFakeRuntime.NowUtc: TDateTime;
begin
  Result := FNowUtc;
end;

procedure TFakeRuntime.Wait(AMilliseconds: Integer);
begin
  { Nao espera de verdade: so conta. }
  Inc(FWaits);
end;

{ Funcoes }

function EnvVar(const AName: string): string;
var
  Size: DWORD;
  Buffer: string;
begin
  Result := '';
  Size := Windows.GetEnvironmentVariable(PChar(AName), nil, 0);
  if Size = 0 then
    Exit;
  SetLength(Buffer, Size);
  Size := Windows.GetEnvironmentVariable(PChar(AName), PChar(Buffer), Size);
  SetLength(Buffer, Size);
  Result := Buffer;
end;

function ReadFileUtf8(const AFileName: string): string;
var
  Stream: TFileStream;
  Bytes: TParceleCartBytes;
  Size: Integer;
begin
  Bytes := nil;
  Stream := TFileStream.Create(AFileName, fmOpenRead or fmShareDenyWrite);
  try
    Size := Integer(Stream.Size);
    SetLength(Bytes, Size);
    if Size > 0 then
      Stream.ReadBuffer(Bytes[0], Size);
  finally
    Stream.Free;
  end;
  Result := ParceleCartUtf8ToString(Bytes);
end;

function FixturesDir: string;
var
  Dir, Parent: string;
  Level: Integer;
begin
  Result := EnvVar('PARCELECART_FIXTURES_DIR');
  if Result <> '' then
  begin
    Result := IncludeTrailingPathDelimiter(Result);
    Exit;
  end;
  Dir := ExcludeTrailingPathDelimiter(ExtractFilePath(ParamStr(0)));
  for Level := 0 to 6 do
  begin
    if FileExists(IncludeTrailingPathDelimiter(Dir) + 'fixtures' + PathDelim + 'auth-login.json') then
    begin
      Result := IncludeTrailingPathDelimiter(Dir) + 'fixtures' + PathDelim;
      Exit;
    end;
    Parent := ExtractFileDir(Dir);
    if (Parent = '') or (Parent = Dir) then
      Break;
    Dir := Parent;
  end;
  raise Exception.Create('Pasta fixtures nao encontrada subindo a partir de ' + ExtractFilePath(ParamStr(0)) +
    '. Defina PARCELECART_FIXTURES_DIR com o caminho de sdk\fixtures.');
end;

function LoadFixture(const AName: string): string;
begin
  Result := ReadFileUtf8(FixturesDir + AName + '.json');
end;

function FixtureToken(const AName: string): string;
var
  Json: TParceleCartJson;
begin
  Json := JsonParse(LoadFixture(AName));
  try
    Result := JsonGetString(Json, 'token');
  finally
    Json.Free;
  end;
end;

function UnixToUtc(ASeconds: Int64): TDateTime;
begin
  Result := 25569.0 + (ASeconds / 86400.0);
end;

const
  ProductionHost = 'api.parcelecart.com.br';

function UrlHost(const AUrl: string): string;
var
  Rest, Authority: string;
  Start, I, AtPos, BracketPos: Integer;
begin
  Result := '';
  Start := Pos('//', AUrl);
  if Start = 0 then
    Exit;
  Rest := Copy(AUrl, Start + 2, MaxInt);
  { Autoridade: ate a primeira "/", "?" ou "#". }
  Authority := Rest;
  for I := 1 to Length(Rest) do
    if (Rest[I] = '/') or (Rest[I] = '?') or (Rest[I] = '#') then
    begin
      Authority := Copy(Rest, 1, I - 1);
      Break;
    end;
  { Sem usuario e senha: fica o que vem depois do ultimo "@". }
  AtPos := 0;
  for I := 1 to Length(Authority) do
    if Authority[I] = '@' then
      AtPos := I;
  if AtPos > 0 then
    Authority := Copy(Authority, AtPos + 1, MaxInt);
  { Sem porta. IPv6 vem entre colchetes: [::1]:443. }
  if (Length(Authority) > 0) and (Authority[1] = '[') then
  begin
    BracketPos := Pos(']', Authority);
    if BracketPos = 0 then
      Exit;
    Authority := Copy(Authority, 1, BracketPos);
  end
  else
  begin
    I := Pos(':', Authority);
    if I > 0 then
      Authority := Copy(Authority, 1, I - 1);
  end;
  Authority := LowerCase(Trim(Authority));
  while (Length(Authority) > 0) and (Authority[Length(Authority)] = '.') do
    Delete(Authority, Length(Authority), 1);
  Result := Authority;
end;

function IsProductionUrl(const AUrl: string): Boolean;
begin
  Result := UrlHost(AUrl) = ProductionHost;
end;

function IsProductionTarget(const AEnvironment, ABaseUrl: string): Boolean;
var
  Host: string;
begin
  Result := SameText(Trim(AEnvironment), 'production');
  if Result or (Trim(ABaseUrl) = '') then
    Exit;
  Host := UrlHost(ABaseUrl);
  Result := (Host = '') or (Host = ProductionHost);
end;

end.
