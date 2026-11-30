unit ParceleCartWinHttpTests;

{ Testes do transporte de verdade (WinHTTP via COM), contra um httpbin
  publico. Conferem o que o transporte falso nao consegue simular:

    UW01  nunca segue redirecionamento (307 volta como 307)
    UW02  o tempo limite vale para a chamada inteira, inclusive o corpo
    UW03  o User-Agent do SDK chega ao servidor

  So rodam com PARCELECART_TEST_WINHTTP=1 (precisam de internet). Sem a
  variavel, escrevem "[UWxx] pulado" e terminam sem chamar nada. Nao usam
  credenciais da ParceleCart. Para usar outro httpbin (por exemplo, um local
  em Docker): PARCELECART_TEST_HTTPBIN=http://localhost:8080.

  DUnit. Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, TestFramework, ParceleCart.Text, ParceleCart.Json, ParceleCart.Http,
  ParceleCart.WinHttp, ParceleCartTestSupport;

type
  TParceleCartWinHttpTests = class(TTestCase)
  private
    function TransportEnabled(const AId: string): Boolean;
    function HttpBin: string;
    function NewRequest(AMethod: TParceleCartHttpMethod; const AUrl: string;
      ATimeoutMs: Integer): TParceleCartHttpRequest;
  published
    procedure UW01_NaoSegueRedirecionamento;
    procedure UW02_TempoValeParaAChamadaInteira;
    procedure UW03_UserAgentChegaAoServidor;
  end;

implementation

uses
  Windows;

procedure Log(const AText: string);
begin
  if IsConsole then
    WriteLn(AText);
end;

function TParceleCartWinHttpTests.TransportEnabled(const AId: string): Boolean;
begin
  Result := EnvVar('PARCELECART_TEST_WINHTTP') = '1';
  if not Result then
    Log('[' + AId + '] pulado: defina PARCELECART_TEST_WINHTTP=1 (usa a internet, sem credenciais)');
end;

function TParceleCartWinHttpTests.HttpBin: string;
begin
  Result := EnvVar('PARCELECART_TEST_HTTPBIN');
  if Result = '' then
    Result := 'https://httpbin.org';
  while (Length(Result) > 0) and (Result[Length(Result)] = '/') do
    Delete(Result, Length(Result), 1);
end;

function TParceleCartWinHttpTests.NewRequest(AMethod: TParceleCartHttpMethod; const AUrl: string;
  ATimeoutMs: Integer): TParceleCartHttpRequest;
begin
  Result.Method := AMethod;
  Result.Url := AUrl;
  Result.Headers := nil;
  SetLength(Result.Headers, 2);
  Result.Headers[0].Name := 'Accept';
  Result.Headers[0].Value := 'application/json';
  Result.Headers[1].Name := 'User-Agent';
  Result.Headers[1].Value := ParceleCartUserAgent;
  Result.HasBody := False;
  Result.Body := '';
  Result.TimeoutMs := ATimeoutMs;
end;

procedure TParceleCartWinHttpTests.UW01_NaoSegueRedirecionamento;
var
  Transport: IParceleCartTransport;
  Request: TParceleCartHttpRequest;
  Response: TParceleCartHttpResponse;
begin
  if not TransportEnabled('UW01') then
    Exit;
  { POST com corpo para uma URL que responde 307 apontando para /anything.
    Se o WinHTTP seguisse, a resposta seria 200 do /anything (com o corpo
    reenviado). Tem que voltar 307. }
  Request := NewRequest(hmPost, HttpBin + '/redirect-to?url=' +
    ParceleCartUrlEncode(HttpBin + '/anything') + '&status_code=307', 30000);
  SetLength(Request.Headers, 3);
  Request.Headers[2].Name := 'Content-Type';
  Request.Headers[2].Value := 'application/json';
  Request.HasBody := True;
  Request.Body := '{"teste":"nao pode ser reenviado"}';
  Transport := TParceleCartWinHttpTransport.Create;
  Response := Transport.Send(Request);
  CheckEquals(307, Response.StatusCode, 'o redirecionamento foi seguido');
end;

procedure TParceleCartWinHttpTests.UW02_TempoValeParaAChamadaInteira;
var
  Transport: IParceleCartTransport;
  Request: TParceleCartHttpRequest;
  Started, Elapsed: Cardinal;
  TimedOut: Boolean;
begin
  if not TransportEnabled('UW02') then
    Exit;
  { /drip manda os cabecalhos na hora e 1 byte por segundo durante 8 s. Um
    limite "por etapa" nunca venceria (sempre chega byte novo); o limite da
    chamada inteira (2 s) tem que vencer. }
  Request := NewRequest(hmGet, HttpBin + '/drip?duration=8&numbytes=8&code=200&delay=0', 2000);
  Transport := TParceleCartWinHttpTransport.Create;
  TimedOut := False;
  Started := GetTickCount;
  try
    Transport.Send(Request);
  except
    on EParceleCartTransportTimeout do
      TimedOut := True;
  end;
  Elapsed := GetTickCount - Started;
  Check(TimedOut, 'esperava EParceleCartTransportTimeout');
  Check(Elapsed < 6000, 'demorou ' + IntToStr(Integer(Elapsed)) + ' ms (limite era 2000 ms)');
end;

procedure TParceleCartWinHttpTests.UW03_UserAgentChegaAoServidor;
var
  Transport: IParceleCartTransport;
  Response: TParceleCartHttpResponse;
  Json: TParceleCartJson;
  Agent: string;
begin
  if not TransportEnabled('UW03') then
    Exit;
  Transport := TParceleCartWinHttpTransport.Create;
  Response := Transport.Send(NewRequest(hmGet, HttpBin + '/user-agent', 30000));
  CheckEquals(200, Response.StatusCode);
  Json := JsonParse(Response.Body);
  try
    Agent := JsonGetString(Json, 'user-agent');
  finally
    Json.Free;
  end;
  CheckEquals(ParceleCartUserAgent, Agent);
end;

initialization
  RegisterTest(TParceleCartWinHttpTests.Suite);
end.
