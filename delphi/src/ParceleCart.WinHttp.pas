unit ParceleCart.WinHttp;

{ Transporte HTTP padrao do SDK ParceleCart: WinHTTP do proprio Windows,
  pelo objeto COM "WinHttp.WinHttpRequest.5.1" (late binding).

  - Funciona do Delphi 7 ao 12, sem DLL extra (nada de OpenSSL).
  - HTTPS pelo Windows. Pede TLS 1.2 e 1.3 (Option 9 = $2800); se o Windows
    nao aceitar (mais antigo), pede TLS 1.0/1.1/1.2 ($A80). O Windows 7
    precisa da atualizacao KB3140245 para ter TLS 1.2 no WinHTTP.
  - NUNCA segue redirecionamento (Option 6 = False): um 3xx volta como esta e
    o TParceleCartRequester lanca EParceleCart com o status. Seguir reenviaria
    o corpo (dados de cartao, segredo) e o token para outro endereco.
  - O tempo limite vale para a chamada INTEIRA, inclusive a leitura do corpo:
    envio assincrono + WaitForResponse(TimeoutMs). SetTimeouts fica como
    segunda protecao (ele conta cada etapa separada).
  - Envia o corpo como bytes UTF-8 e le a resposta como bytes (ResponseBody),
    convertendo de UTF-8 aqui (nao usa ResponseText, que pode errar o charset).
  - Tempo esgotado (erro WinHTTP 12002) vira EParceleCartTransportTimeout;
    outras falhas de COM/rede viram EParceleCartTransportError. O
    TParceleCartRequester transforma as duas em EParceleCartConnection.
  - Chama CoInitialize/CoUninitialize sozinho em cada envio: funciona na
    thread principal da VCL, em aplicativo de console e em threads proprias.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, ParceleCart.Http;

type
  /// <summary>Transporte padrao: WinHTTP via COM.</summary>
  TParceleCartWinHttpTransport = class(TInterfacedObject, IParceleCartTransport)
  private
    function DoSend(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
  public
    function Send(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
  end;

implementation

uses
  Windows, ActiveX, ComObj, Variants, ParceleCart.Text;

const
  WinHttpRequestProgId = 'WinHttp.WinHttpRequest.5.1';
  { WinHttpRequestOption_UserAgentString }
  WinHttpOptionUserAgent = 0;
  { WinHttpRequestOption_EnableRedirects }
  WinHttpOptionEnableRedirects = 6;
  { WinHttpRequestOption_SecureProtocols }
  WinHttpOptionSecureProtocols = 9;
  { WINHTTP_FLAG_SECURE_PROTOCOL_TLS1_2 (0x800) + TLS1_3 (0x2000) }
  WinHttpProtocolsTls12And13 = $2800;
  { WINHTTP_FLAG_SECURE_PROTOCOL_TLS1 (0x80) + TLS1_1 (0x200) + TLS1_2 (0x800) }
  WinHttpProtocolsTls10To12 = $A80;
  { ERROR_WINHTTP_TIMEOUT }
  WinHttpErrorTimeout = 12002;

function BytesToVariant(const ABytes: TParceleCartBytes): OleVariant;
var
  Data: Variant;
  P: Pointer;
begin
  Data := VarArrayCreate([0, Length(ABytes) - 1], varByte);
  P := VarArrayLock(Data);
  try
    Move(ABytes[0], P^, Length(ABytes));
  finally
    VarArrayUnlock(Data);
  end;
  Result := Data;
end;

function VariantToBytes(const AValue: OleVariant): TParceleCartBytes;
var
  Data: Variant;
  LowBound, HighBound, Len: Integer;
  P: Pointer;
begin
  Result := nil;
  if not VarIsArray(AValue) then
    Exit;
  Data := AValue;
  { ResponseBody e um SAFEARRAY de bytes (VT_ARRAY or VT_UI1). Outro tipo: ignora. }
  if ((VarType(Data) and varTypeMask) <> varByte) or (VarArrayDimCount(Data) <> 1) then
    Exit;
  LowBound := VarArrayLowBound(Data, 1);
  HighBound := VarArrayHighBound(Data, 1);
  Len := HighBound - LowBound + 1;
  if Len <= 0 then
    Exit;
  SetLength(Result, Len);
  P := VarArrayLock(Data);
  try
    Move(P^, Result[0], Len);
  finally
    VarArrayUnlock(Data);
  end;
end;

function IsTimeoutCode(ACode: Integer): Boolean;
begin
  { HRESULT do WinHTTP: 0x80072EE2. Os 16 bits de baixo sao o erro 12002. }
  Result := (ACode and $FFFF) = WinHttpErrorTimeout;
end;

function TimeoutSeconds(AMilliseconds: Integer): Double;
begin
  { Funcao (e nao variavel) de proposito: o Delphi passa o valor por copia
    (VT_R8) para o WaitForResponse, e nao por referencia. }
  Result := AMilliseconds / 1000;
end;

{ TParceleCartWinHttpTransport }

function TParceleCartWinHttpTransport.Send(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
var
  InitResult: HRESULT;
begin
  { COM precisa estar iniciado nesta thread. Se ja estiver (S_FALSE) ou se
    estiver em outro modelo (RPC_E_CHANGED_MODE), segue do mesmo jeito; so
    desfaz o que esta chamada fez. }
  InitResult := CoInitialize(nil);
  try
    { DoSend separado: os objetos COM e variantes temporarios sao liberados
      quando DoSend termina, antes do CoUninitialize. }
    Result := DoSend(ARequest);
  finally
    if Succeeded(InitResult) then
      CoUninitialize;
  end;
end;

function TParceleCartWinHttpTransport.DoSend(const ARequest: TParceleCartHttpRequest): TParceleCartHttpResponse;
var
  Http: OleVariant;
  Body: OleVariant;
  ResponseBody: OleVariant;
  BodyBytes: TParceleCartBytes;
  Timeout: Integer;
  Completed: Boolean;
  I: Integer;
begin
  Result.StatusCode := 0;
  Result.Body := '';
  Timeout := ARequest.TimeoutMs;
  if Timeout <= 0 then
    Timeout := ParceleCartDefaultTimeoutMs;
  try
    Http := CreateOleObject(WinHttpRequestProgId);
    { True = assincrono: o Send volta na hora e o WaitForResponse controla o
      tempo total da chamada. }
    Http.Open(ParceleCartMethodName(ARequest.Method), ARequest.Url, True);
    { Segunda protecao: resolver nome, conectar, enviar e receber (por etapa). }
    Http.SetTimeouts(Timeout, Timeout, Timeout, Timeout);
    { Sem redirecionamento. Se esta opcao falhar, a chamada falha (nao segue). }
    Http.Option[WinHttpOptionEnableRedirects] := False;
    try
      Http.Option[WinHttpOptionSecureProtocols] := WinHttpProtocolsTls12And13;
    except
      try
        Http.Option[WinHttpOptionSecureProtocols] := WinHttpProtocolsTls10To12;
      except
        { Windows antigo sem essa opcao: segue com os protocolos padrao dele. }
      end;
    end;
    for I := 0 to High(ARequest.Headers) do
    begin
      if SameText(ARequest.Headers[I].Name, 'User-Agent') then
      begin
        try
          Http.Option[WinHttpOptionUserAgent] := ARequest.Headers[I].Value;
        except
          { Se a opcao falhar, o cabecalho abaixo ainda vale. }
        end;
      end;
      Http.SetRequestHeader(ARequest.Headers[I].Name, ARequest.Headers[I].Value);
    end;
    BodyBytes := nil;
    if ARequest.HasBody then
      BodyBytes := ParceleCartStringToUtf8(ARequest.Body);
    if Length(BodyBytes) > 0 then
    begin
      Body := BytesToVariant(BodyBytes);
      Http.Send(Body);
    end
    else
      Http.Send;
    { Espera a resposta inteira (cabecalhos e corpo) ate o limite. }
    Completed := Http.WaitForResponse(TimeoutSeconds(Timeout));
    if not Completed then
    begin
      try
        Http.Abort;
      except
        { Ja vai lancar o erro de tempo esgotado de qualquer jeito. }
      end;
      Http := Unassigned;
      raise EParceleCartTransportTimeout.Create('tempo esgotado depois de ' + IntToStr(Timeout) + ' ms');
    end;
    Result.StatusCode := Http.Status;
    ResponseBody := Http.ResponseBody;
    Result.Body := ParceleCartUtf8ToString(VariantToBytes(ResponseBody));
    Http := Unassigned;
  except
    on E: EOleSysError do
    begin
      if IsTimeoutCode(E.ErrorCode) then
        raise EParceleCartTransportTimeout.Create(E.Message)
      else
        raise EParceleCartTransportError.Create(E.Message);
    end;
  end;
end;

end.
