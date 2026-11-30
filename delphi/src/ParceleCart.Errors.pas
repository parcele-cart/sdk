unit ParceleCart.Errors;

{ Excecoes do SDK ParceleCart.

  Toda resposta da API fora de 2xx vira uma excecao com classe propria:

    EParceleCart                  base de todas (qualquer outro status)
      EParceleCartBadRequest      400: dados recusados pela API
      EParceleCartAuthentication  401: credenciais invalidas ou token recusado
      EParceleCartNotFound        404: recurso nao existe
      EParceleCartConnection      sem resposta: rede ou tempo esgotado (Status 0)

  Resultado de negocio (cartao recusado, "errors" do Pix) NAO e excecao: volta
  no registro de resposta.

  Nunca guardam o corpo da requisicao (dados de cartao), o token nem o
  ClientSecret: so o que a API respondeu.

  EParceleCartArgument (fora da hierarquia acima) avisa de opcao ou parametro
  invalido antes de chamar a API.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, ParceleCart.Text;

type
  /// <summary>Base de todos os erros devolvidos pela API ou pela rede.</summary>
  EParceleCart = class(Exception)
  private
    FStatus: Integer;
    FMessages: TParceleCartStringArray;
    FApiPath: string;
    FResponseBody: string;
  public
    constructor CreateDetailed(const AMessage: string; AStatus: Integer;
      const AMessages: TParceleCartStringArray; const AApiPath, AResponseBody: string);
    /// <summary>Status HTTP da resposta; 0 quando nao houve resposta.</summary>
    property Status: Integer read FStatus;
    /// <summary>Mensagens da API (campo "message" do envelope de erro).</summary>
    property Messages: TParceleCartStringArray read FMessages;
    /// <summary>Rota informada pela API no envelope de erro ("path"), quando houver.</summary>
    property ApiPath: string read FApiPath;
    /// <summary>Corpo da resposta de erro, como veio.</summary>
    property ResponseBody: string read FResponseBody;
  end;

  /// <summary>Referencia de classe de EParceleCart (para recriar o mesmo tipo de erro).</summary>
  EParceleCartClass = class of EParceleCart;

  /// <summary>A API recusou os dados enviados (HTTP 400). Veja Messages.</summary>
  EParceleCartBadRequest = class(EParceleCart);

  /// <summary>Credenciais invalidas ou token recusado (HTTP 401).</summary>
  EParceleCartAuthentication = class(EParceleCart);

  /// <summary>O recurso pedido nao existe (HTTP 404).</summary>
  EParceleCartNotFound = class(EParceleCart);

  /// <summary>Sem resposta da API: falha de rede ou tempo esgotado (Status = 0).</summary>
  EParceleCartConnection = class(EParceleCart);

  /// <summary>Opcao ou parametro invalido, detectado antes de chamar a API.</summary>
  EParceleCartArgument = class(Exception);

/// <summary>Extrai as mensagens do envelope de erro da API ("message" em lista ou texto, ou "error").</summary>
function ParceleCartExtractMessages(const ABody: string): TParceleCartStringArray;

/// <summary>Monta a excecao certa para uma resposta HTTP fora de 2xx.</summary>
function ParceleCartErrorFromResponse(AStatus: Integer; const ABody: string): EParceleCart;

implementation

uses
  ParceleCart.Json;

const
  MaxRawMessageLength = 500;

constructor EParceleCart.CreateDetailed(const AMessage: string; AStatus: Integer;
  const AMessages: TParceleCartStringArray; const AApiPath, AResponseBody: string);
begin
  inherited Create(AMessage);
  FStatus := AStatus;
  FMessages := AMessages;
  FApiPath := AApiPath;
  FResponseBody := AResponseBody;
end;

function ItemText(AValue: TParceleCartJson): string;
begin
  if AValue = nil then
    Result := ''
  else if (AValue.Kind = pjString) or (AValue.Kind = pjNumber) or (AValue.Kind = pjBoolean) then
    Result := JsonValueToString(AValue)
  else
    Result := JsonToText(AValue);
end;

function TryParse(const ABody: string): TParceleCartJson;
begin
  Result := nil;
  if Trim(ABody) = '' then
    Exit;
  try
    Result := JsonParse(ABody);
  except
    on EParceleCartJson do
      Result := nil;
  end;
end;

function MessagesFromJson(AJson: TParceleCartJson): TParceleCartStringArray;
var
  Member: TParceleCartJson;
  I: Integer;
begin
  Result := nil;
  if AJson = nil then
    Exit;
  if AJson.Kind = pjString then
  begin
    if AJson.Text <> '' then
      ParceleCartAppendString(Result, AJson.Text);
    Exit;
  end;
  if AJson.Kind <> pjObject then
    Exit;
  Member := JsonMember(AJson, 'message');
  if (Member <> nil) and (Member.Kind = pjArray) then
  begin
    for I := 0 to Member.Count - 1 do
      ParceleCartAppendString(Result, ItemText(Member.Items[I]));
    Exit;
  end;
  if (Member <> nil) and (Member.Kind = pjString) and (Member.Text <> '') then
  begin
    ParceleCartAppendString(Result, Member.Text);
    Exit;
  end;
  Member := JsonMember(AJson, 'error');
  if (Member <> nil) and (Member.Kind = pjString) and (Member.Text <> '') then
    ParceleCartAppendString(Result, Member.Text);
end;

function ParceleCartExtractMessages(const ABody: string): TParceleCartStringArray;
var
  Json: TParceleCartJson;
  Raw: string;
begin
  Result := nil;
  Json := TryParse(ABody);
  try
    if Json <> nil then
      Result := MessagesFromJson(Json)
    else
    begin
      { Corpo que nao e JSON (ex.: pagina HTML de um proxy): vai como texto. }
      Raw := Trim(ABody);
      if Raw <> '' then
        ParceleCartAppendString(Result, Copy(Raw, 1, MaxRawMessageLength));
    end;
  finally
    Json.Free;
  end;
end;

function ExtractApiPath(const ABody: string): string;
var
  Json: TParceleCartJson;
  Member: TParceleCartJson;
begin
  Result := '';
  Json := TryParse(ABody);
  try
    Member := JsonMember(Json, 'path');
    if (Member <> nil) and (Member.Kind = pjString) then
      Result := Member.Text;
  finally
    Json.Free;
  end;
end;

function ParceleCartErrorFromResponse(AStatus: Integer; const ABody: string): EParceleCart;
var
  Messages: TParceleCartStringArray;
  ApiPath, MessageText: string;
begin
  Messages := ParceleCartExtractMessages(ABody);
  ApiPath := ExtractApiPath(ABody);
  MessageText := 'ParceleCart respondeu ' + IntToStr(AStatus);
  if Length(Messages) > 0 then
    MessageText := MessageText + ': ' + ParceleCartJoin(Messages, '; ');
  case AStatus of
    400: Result := EParceleCartBadRequest.CreateDetailed(MessageText, AStatus, Messages, ApiPath, ABody);
    401: Result := EParceleCartAuthentication.CreateDetailed(MessageText, AStatus, Messages, ApiPath, ABody);
    404: Result := EParceleCartNotFound.CreateDetailed(MessageText, AStatus, Messages, ApiPath, ABody);
  else
    Result := EParceleCart.CreateDetailed(MessageText, AStatus, Messages, ApiPath, ABody);
  end;
end;

end.
