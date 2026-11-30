unit ParceleCart.Json;

{ JSON do SDK ParceleCart: arvore simples, leitura, escrita e as funcoes
  que os modelos gerados usam.

  Esta unit e o ADAPTADOR de JSON. ParceleCart.Models.pas (gerado) so chama
  o que esta declarado aqui: JsonNewObject, JsonNewArray, JsonPut*, JsonGet*,
  JsonMember, JsonIsObject, JsonArrayCount, JsonArrayItem e JsonAppendValue.
  Para trocar a biblioteca de JSON, reimplemente esta unit com os mesmos
  nomes e assinaturas (e, se precisar, ajuste ADAPTER em
  delphi/scripts/generate-models.mjs).

  Regras:
  - Numeros saem e entram sempre com ponto decimal (independe do Windows).
  - Na escrita, todo caractere fora do ASCII vira \uXXXX: o corpo enviado e
    ASCII puro e nao depende da pagina de codigo do Delphi 7.
  - Na leitura, campo que falta, nulo ou de tipo inesperado vira "sem valor"
    (texto vazio, HasXxx = False). Campo desconhecido e ignorado.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, Classes, ParceleCart.Text;

type
  /// <summary>Tipo de um valor JSON.</summary>
  TParceleCartJsonKind = (pjNull, pjBoolean, pjNumber, pjString, pjArray, pjObject);

  /// <summary>Texto que nao e JSON valido.</summary>
  EParceleCartJson = class(Exception);

  /// <summary>
  ///   Um valor JSON. Objeto e lista sao donos dos filhos: liberar o pai
  ///   libera tudo. Numero guarda o texto original (ex.: '150.75').
  /// </summary>
  TParceleCartJson = class
  private
    FKind: TParceleCartJsonKind;
    FText: string;
    FBoolean: Boolean;
    FNames: TStringList;
    FItems: TList;
    function GetCount: Integer;
    function GetItem(AIndex: Integer): TParceleCartJson;
    function GetName(AIndex: Integer): string;
  public
    constructor Create(AKind: TParceleCartJsonKind);
    destructor Destroy; override;
    /// <summary>Campo do objeto pelo nome exato; nil se nao existir.</summary>
    function Find(const AName: string): TParceleCartJson;
    /// <summary>Acrescenta um campo no objeto. Passa a ser dono de AValue.</summary>
    procedure Add(const AName: string; AValue: TParceleCartJson);
    /// <summary>Acrescenta um item na lista. Passa a ser dono de AValue.</summary>
    procedure Append(AValue: TParceleCartJson);
    property Kind: TParceleCartJsonKind read FKind;
    /// <summary>Texto (pjString) ou numero como texto (pjNumber).</summary>
    property Text: string read FText write FText;
    property AsBoolean: Boolean read FBoolean write FBoolean;
    /// <summary>Quantidade de campos (objeto) ou de itens (lista).</summary>
    property Count: Integer read GetCount;
    property Items[AIndex: Integer]: TParceleCartJson read GetItem;
    property Names[AIndex: Integer]: string read GetName;
  end;

{ Criacao de valores }

function JsonNewObject: TParceleCartJson;
function JsonNewArray: TParceleCartJson;
function JsonNewString(const AValue: string): TParceleCartJson;
function JsonNewNumberText(const AText: string): TParceleCartJson;
function JsonNewBoolean(AValue: Boolean): TParceleCartJson;
function JsonNewNull: TParceleCartJson;

{ Texto <-> arvore }

/// <summary>Le um texto JSON. Lanca EParceleCartJson se for invalido. Quem chama libera o resultado.</summary>
function JsonParse(const AText: string): TParceleCartJson;
/// <summary>Escreve a arvore como texto JSON compacto (ASCII puro).</summary>
function JsonToText(AValue: TParceleCartJson): string;
/// <summary>Escreve como texto e libera a arvore.</summary>
function JsonToTextAndFree(AValue: TParceleCartJson): string;
/// <summary>Texto entre aspas, com escapes JSON (\" \\ \n \uXXXX...).</summary>
function JsonQuote(const AText: string): string;

{ Escrita (usada pelos modelos gerados) }

/// <summary>Grava o texto; texto vazio nao entra.</summary>
procedure JsonPutString(AObject: TParceleCartJson; const AName, AValue: string);
procedure JsonPutInteger(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Integer);
procedure JsonPutInt64(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Int64);
procedure JsonPutCurrency(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Currency);
procedure JsonPutBoolean(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Boolean);
/// <summary>Grava a lista de textos; lista vazia nao entra.</summary>
procedure JsonPutStringArray(AObject: TParceleCartJson; const AName: string; const AValues: TParceleCartStringArray);
/// <summary>Grava um objeto ou lista ja montado (fica dono dele). Objeto ou lista vazios sao descartados.</summary>
procedure JsonPutValue(AObject: TParceleCartJson; const AName: string; AValue: TParceleCartJson);
/// <summary>Acrescenta um item na lista (fica dono dele), mesmo vazio.</summary>
procedure JsonAppendValue(AArray, AValue: TParceleCartJson);

{ Leitura (usada pelos modelos gerados). Todas aceitam nil. }

function JsonIsObject(AValue: TParceleCartJson): Boolean;
function JsonMember(AObject: TParceleCartJson; const AName: string): TParceleCartJson;
/// <summary>Valor simples como texto: texto, numero ou 'true'/'false'. Nulo ou ausente: ''.</summary>
function JsonValueToString(AValue: TParceleCartJson): string;
function JsonGetString(AObject: TParceleCartJson; const AName: string): string;
function JsonGetInteger(AObject: TParceleCartJson; const AName: string; out AValue: Integer): Boolean;
function JsonGetInt64(AObject: TParceleCartJson; const AName: string; out AValue: Int64): Boolean;
function JsonGetCurrency(AObject: TParceleCartJson; const AName: string; out AValue: Currency): Boolean;
function JsonGetBoolean(AObject: TParceleCartJson; const AName: string; out AValue: Boolean): Boolean;
function JsonGetStringArray(AObject: TParceleCartJson; const AName: string): TParceleCartStringArray;
function JsonArrayCount(AValue: TParceleCartJson): Integer;
function JsonArrayItem(AValue: TParceleCartJson; AIndex: Integer): TParceleCartJson;

implementation

const
  MaxDepth = 256;

{ TParceleCartJson }

constructor TParceleCartJson.Create(AKind: TParceleCartJsonKind);
begin
  inherited Create;
  FKind := AKind;
  if (AKind = pjArray) or (AKind = pjObject) then
    FItems := TList.Create;
  if AKind = pjObject then
    FNames := TStringList.Create;
end;

destructor TParceleCartJson.Destroy;
var
  I: Integer;
begin
  if FItems <> nil then
  begin
    for I := 0 to FItems.Count - 1 do
      TObject(FItems[I]).Free;
    FItems.Free;
  end;
  FNames.Free;
  inherited Destroy;
end;

function TParceleCartJson.GetCount: Integer;
begin
  if FItems = nil then
    Result := 0
  else
    Result := FItems.Count;
end;

function TParceleCartJson.GetItem(AIndex: Integer): TParceleCartJson;
begin
  if (FItems = nil) or (AIndex < 0) or (AIndex >= FItems.Count) then
    Result := nil
  else
    Result := TParceleCartJson(FItems[AIndex]);
end;

function TParceleCartJson.GetName(AIndex: Integer): string;
begin
  if (FNames = nil) or (AIndex < 0) or (AIndex >= FNames.Count) then
    Result := ''
  else
    Result := FNames[AIndex];
end;

function TParceleCartJson.Find(const AName: string): TParceleCartJson;
var
  I: Integer;
begin
  Result := nil;
  if FNames = nil then
    Exit;
  for I := 0 to FNames.Count - 1 do
    if FNames[I] = AName then
    begin
      Result := TParceleCartJson(FItems[I]);
      Exit;
    end;
end;

procedure TParceleCartJson.Add(const AName: string; AValue: TParceleCartJson);
begin
  if FKind <> pjObject then
  begin
    AValue.Free;
    raise EParceleCartJson.Create('Add so vale para objeto JSON');
  end;
  if AValue = nil then
    AValue := TParceleCartJson.Create(pjNull);
  FItems.Add(AValue);
  FNames.Add(AName);
end;

procedure TParceleCartJson.Append(AValue: TParceleCartJson);
begin
  if FKind <> pjArray then
  begin
    AValue.Free;
    raise EParceleCartJson.Create('Append so vale para lista JSON');
  end;
  if AValue = nil then
    AValue := TParceleCartJson.Create(pjNull);
  FItems.Add(AValue);
end;

{ Criacao }

function JsonNewObject: TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjObject);
end;

function JsonNewArray: TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjArray);
end;

function JsonNewString(const AValue: string): TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjString);
  Result.Text := AValue;
end;

function JsonNewNumberText(const AText: string): TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjNumber);
  Result.Text := AText;
end;

function JsonNewBoolean(AValue: Boolean): TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjBoolean);
  Result.AsBoolean := AValue;
end;

function JsonNewNull: TParceleCartJson;
begin
  Result := TParceleCartJson.Create(pjNull);
end;

{ Leitura do texto }

function IsAsciiDigit(AChar: Char): Boolean;
begin
  Result := (AChar >= '0') and (AChar <= '9');
end;

function CodeUnitToString(ACode: Integer): string;
{$IFNDEF UNICODE}
var
  Wide: WideString;
{$ENDIF}
begin
{$IFDEF UNICODE}
  Result := Char(ACode);
{$ELSE}
  if ACode < 128 then
    Result := Char(ACode)
  else
  begin
    Wide := WideChar(ACode);
    Result := string(Wide);
  end;
{$ENDIF}
end;

type
  TParceleCartJsonReader = class
  private
    FText: string;
    FPos: Integer;
    FLen: Integer;
    FDepth: Integer;
    procedure RaiseError(const AMessage: string);
    function Current: Char;
    procedure SkipWhitespace;
    procedure Expect(AChar: Char);
    function ReadValue: TParceleCartJson;
    function ReadObject: TParceleCartJson;
    function ReadArray: TParceleCartJson;
    function ReadString: string;
    function ReadNumber: TParceleCartJson;
    function ReadKeyword: TParceleCartJson;
    function ReadHex4: Integer;
  public
    constructor Create(const AText: string);
    function ReadDocument: TParceleCartJson;
  end;

constructor TParceleCartJsonReader.Create(const AText: string);
begin
  inherited Create;
  FText := AText;
  FLen := Length(AText);
  FPos := 1;
  FDepth := 0;
end;

procedure TParceleCartJsonReader.RaiseError(const AMessage: string);
begin
  raise EParceleCartJson.Create('JSON inv'#225'lido na posi'#231#227'o ' + IntToStr(FPos) + ': ' + AMessage);
end;

function TParceleCartJsonReader.Current: Char;
begin
  if FPos > FLen then
    Result := #0
  else
    Result := FText[FPos];
end;

procedure TParceleCartJsonReader.SkipWhitespace;
begin
  while (FPos <= FLen) and
        ((FText[FPos] = ' ') or (FText[FPos] = #9) or (FText[FPos] = #10) or (FText[FPos] = #13)) do
    Inc(FPos);
end;

procedure TParceleCartJsonReader.Expect(AChar: Char);
begin
  SkipWhitespace;
  if Current <> AChar then
    RaiseError('esperava ' + AChar);
  Inc(FPos);
end;

function TParceleCartJsonReader.ReadDocument: TParceleCartJson;
begin
{$IFDEF UNICODE}
  if (FLen > 0) and (Ord(FText[1]) = $FEFF) then
    FPos := 2;
{$ENDIF}
  SkipWhitespace;
  if FPos > FLen then
    RaiseError('texto vazio');
  Result := ReadValue;
  try
    SkipWhitespace;
    if FPos <= FLen then
      RaiseError('sobrou texto depois do valor');
  except
    Result.Free;
    raise;
  end;
end;

function TParceleCartJsonReader.ReadValue: TParceleCartJson;
var
  C: Char;
  S: string;
begin
  Result := nil;
  SkipWhitespace;
  if FPos > FLen then
    RaiseError('fim inesperado');
  C := Current;
  if C = '{' then
    Result := ReadObject
  else if C = '[' then
    Result := ReadArray
  else if C = '"' then
  begin
    S := ReadString;
    Result := JsonNewString(S);
  end
  else if (C = '-') or IsAsciiDigit(C) then
    Result := ReadNumber
  else if (C = 't') or (C = 'f') or (C = 'n') then
    Result := ReadKeyword
  else
    RaiseError('caractere inesperado');
end;

function TParceleCartJsonReader.ReadObject: TParceleCartJson;
var
  Key: string;
  Value: TParceleCartJson;
  Done: Boolean;
begin
  Inc(FDepth);
  if FDepth > MaxDepth then
    RaiseError('aninhamento profundo demais');
  Result := JsonNewObject;
  try
    Inc(FPos); { pula a chave de abertura }
    SkipWhitespace;
    if Current = '}' then
      Inc(FPos)
    else
    begin
      Done := False;
      while not Done do
      begin
        SkipWhitespace;
        if Current <> '"' then
          RaiseError('esperava o nome do campo');
        Key := ReadString;
        Expect(':');
        Value := ReadValue;
        Result.Add(Key, Value);
        SkipWhitespace;
        if Current = ',' then
          Inc(FPos)
        else if Current = '}' then
        begin
          Inc(FPos);
          Done := True;
        end
        else
          RaiseError('esperava , ou }');
      end;
    end;
  except
    Result.Free;
    raise;
  end;
  Dec(FDepth);
end;

function TParceleCartJsonReader.ReadArray: TParceleCartJson;
var
  Done: Boolean;
begin
  Inc(FDepth);
  if FDepth > MaxDepth then
    RaiseError('aninhamento profundo demais');
  Result := JsonNewArray;
  try
    Inc(FPos); { pula o colchete de abertura }
    SkipWhitespace;
    if Current = ']' then
      Inc(FPos)
    else
    begin
      Done := False;
      while not Done do
      begin
        Result.Append(ReadValue);
        SkipWhitespace;
        if Current = ',' then
          Inc(FPos)
        else if Current = ']' then
        begin
          Inc(FPos);
          Done := True;
        end
        else
          RaiseError('esperava , ou ]');
      end;
    end;
  except
    Result.Free;
    raise;
  end;
  Dec(FDepth);
end;

function TParceleCartJsonReader.ReadHex4: Integer;
var
  I, Digit: Integer;
  C: Char;
begin
  Result := 0;
  if FPos + 3 > FLen then
    RaiseError('escape \u incompleto');
  for I := 0 to 3 do
  begin
    C := FText[FPos + I];
    if IsAsciiDigit(C) then
      Digit := Ord(C) - Ord('0')
    else if (C >= 'a') and (C <= 'f') then
      Digit := Ord(C) - Ord('a') + 10
    else if (C >= 'A') and (C <= 'F') then
      Digit := Ord(C) - Ord('A') + 10
    else
    begin
      Digit := 0;
      RaiseError('escape \u com caractere que n'#227'o '#233' hexadecimal');
    end;
    Result := Result * 16 + Digit;
  end;
  Inc(FPos, 4);
end;

function TParceleCartJsonReader.ReadString: string;
var
  Start: Integer;
  C: Char;
begin
  Result := '';
  Inc(FPos); { pula as aspas de abertura }
  while True do
  begin
    Start := FPos;
    while (FPos <= FLen) and (FText[FPos] <> '"') and (FText[FPos] <> '\') do
      Inc(FPos);
    if FPos > Start then
      Result := Result + Copy(FText, Start, FPos - Start);
    if FPos > FLen then
      RaiseError('texto sem aspas de fechamento');
    if FText[FPos] = '"' then
    begin
      Inc(FPos);
      Exit;
    end;
    { barra invertida: escape }
    Inc(FPos);
    if FPos > FLen then
      RaiseError('escape incompleto');
    C := FText[FPos];
    Inc(FPos);
    if C = '"' then
      Result := Result + '"'
    else if C = '\' then
      Result := Result + '\'
    else if C = '/' then
      Result := Result + '/'
    else if C = 'b' then
      Result := Result + #8
    else if C = 'f' then
      Result := Result + #12
    else if C = 'n' then
      Result := Result + #10
    else if C = 'r' then
      Result := Result + #13
    else if C = 't' then
      Result := Result + #9
    else if C = 'u' then
      Result := Result + CodeUnitToString(ReadHex4)
    else
      RaiseError('escape desconhecido');
  end;
end;

function TParceleCartJsonReader.ReadNumber: TParceleCartJson;
var
  Start: Integer;
begin
  Start := FPos;
  if Current = '-' then
    Inc(FPos);
  if not IsAsciiDigit(Current) then
    RaiseError('n'#250'mero inv'#225'lido');
  while IsAsciiDigit(Current) do
    Inc(FPos);
  if Current = '.' then
  begin
    Inc(FPos);
    if not IsAsciiDigit(Current) then
      RaiseError('n'#250'mero inv'#225'lido');
    while IsAsciiDigit(Current) do
      Inc(FPos);
  end;
  if (Current = 'e') or (Current = 'E') then
  begin
    Inc(FPos);
    if (Current = '+') or (Current = '-') then
      Inc(FPos);
    if not IsAsciiDigit(Current) then
      RaiseError('n'#250'mero inv'#225'lido');
    while IsAsciiDigit(Current) do
      Inc(FPos);
  end;
  Result := JsonNewNumberText(Copy(FText, Start, FPos - Start));
end;

function TParceleCartJsonReader.ReadKeyword: TParceleCartJson;
begin
  Result := nil;
  if Copy(FText, FPos, 4) = 'true' then
  begin
    Inc(FPos, 4);
    Result := JsonNewBoolean(True);
  end
  else if Copy(FText, FPos, 5) = 'false' then
  begin
    Inc(FPos, 5);
    Result := JsonNewBoolean(False);
  end
  else if Copy(FText, FPos, 4) = 'null' then
  begin
    Inc(FPos, 4);
    Result := JsonNewNull;
  end
  else
    RaiseError('palavra desconhecida');
end;

function JsonParse(const AText: string): TParceleCartJson;
var
  Reader: TParceleCartJsonReader;
begin
  Reader := TParceleCartJsonReader.Create(AText);
  try
    Result := Reader.ReadDocument;
  finally
    Reader.Free;
  end;
end;

{ Escrita do texto }

function EscapeCode(ACode: Integer): string;
begin
  case ACode of
    8: Result := '\b';
    9: Result := '\t';
    10: Result := '\n';
    12: Result := '\f';
    13: Result := '\r';
    34: Result := '\"';
    92: Result := '\\';
  else
    if (ACode < 32) or (ACode > 126) then
      Result := '\u' + LowerCase(IntToHex(ACode, 4))
    else
      Result := Char(ACode);
  end;
end;

function JsonQuote(const AText: string): string;
var
{$IFDEF UNICODE}
  Source: string;
{$ELSE}
  Source: WideString;
{$ENDIF}
  I, Start: Integer;
  Code: Integer;
begin
  { No Delphi 7 o texto e ANSI: passa por WideString para saber o codigo
    Unicode de cada letra (ex.: c cedilha vira \u00e7). }
  Source := AText;
  Result := '"';
  Start := 1;
  for I := 1 to Length(Source) do
  begin
    Code := Ord(Source[I]);
    if (Code < 32) or (Code > 126) or (Code = 34) or (Code = 92) then
    begin
      if I > Start then
        Result := Result + string(Copy(Source, Start, I - Start));
      Result := Result + EscapeCode(Code);
      Start := I + 1;
    end;
  end;
  if Length(Source) >= Start then
    Result := Result + string(Copy(Source, Start, Length(Source) - Start + 1));
  Result := Result + '"';
end;

procedure WriteValue(AValue: TParceleCartJson; var AOut: string);
var
  I: Integer;
begin
  if AValue = nil then
  begin
    AOut := AOut + 'null';
    Exit;
  end;
  case AValue.Kind of
    pjNull:
      AOut := AOut + 'null';
    pjBoolean:
      begin
        if AValue.AsBoolean then
          AOut := AOut + 'true'
        else
          AOut := AOut + 'false';
      end;
    pjNumber:
      begin
        if AValue.Text = '' then
          AOut := AOut + '0'
        else
          AOut := AOut + AValue.Text;
      end;
    pjString:
      AOut := AOut + JsonQuote(AValue.Text);
    pjArray:
      begin
        AOut := AOut + '[';
        for I := 0 to AValue.Count - 1 do
        begin
          if I > 0 then
            AOut := AOut + ',';
          WriteValue(AValue.Items[I], AOut);
        end;
        AOut := AOut + ']';
      end;
    pjObject:
      begin
        AOut := AOut + '{';
        for I := 0 to AValue.Count - 1 do
        begin
          if I > 0 then
            AOut := AOut + ',';
          AOut := AOut + JsonQuote(AValue.Names[I]) + ':';
          WriteValue(AValue.Items[I], AOut);
        end;
        AOut := AOut + '}';
      end;
  end;
end;

function JsonToText(AValue: TParceleCartJson): string;
begin
  Result := '';
  WriteValue(AValue, Result);
end;

function JsonToTextAndFree(AValue: TParceleCartJson): string;
begin
  try
    Result := JsonToText(AValue);
  finally
    AValue.Free;
  end;
end;

{ Escrita de campos }

procedure JsonPutString(AObject: TParceleCartJson; const AName, AValue: string);
begin
  if AValue <> '' then
    AObject.Add(AName, JsonNewString(AValue));
end;

procedure JsonPutInteger(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Integer);
begin
  if AHasValue then
    AObject.Add(AName, JsonNewNumberText(ParceleCartIntToText(AValue)));
end;

procedure JsonPutInt64(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Int64);
begin
  if AHasValue then
    AObject.Add(AName, JsonNewNumberText(ParceleCartInt64ToText(AValue)));
end;

procedure JsonPutCurrency(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Currency);
begin
  if AHasValue then
    AObject.Add(AName, JsonNewNumberText(ParceleCartCurrencyToText(AValue)));
end;

procedure JsonPutBoolean(AObject: TParceleCartJson; const AName: string; AHasValue: Boolean; AValue: Boolean);
begin
  if AHasValue then
    AObject.Add(AName, JsonNewBoolean(AValue));
end;

procedure JsonPutStringArray(AObject: TParceleCartJson; const AName: string; const AValues: TParceleCartStringArray);
var
  List: TParceleCartJson;
  I: Integer;
begin
  if Length(AValues) = 0 then
    Exit;
  List := JsonNewArray;
  try
    for I := 0 to High(AValues) do
      List.Append(JsonNewString(AValues[I]));
  except
    List.Free;
    raise;
  end;
  AObject.Add(AName, List);
end;

procedure JsonPutValue(AObject: TParceleCartJson; const AName: string; AValue: TParceleCartJson);
begin
  if AValue = nil then
    Exit;
  if ((AValue.Kind = pjObject) or (AValue.Kind = pjArray)) and (AValue.Count = 0) then
  begin
    AValue.Free;
    Exit;
  end;
  AObject.Add(AName, AValue);
end;

procedure JsonAppendValue(AArray, AValue: TParceleCartJson);
begin
  AArray.Append(AValue);
end;

{ Leitura de campos }

function JsonIsObject(AValue: TParceleCartJson): Boolean;
begin
  Result := (AValue <> nil) and (AValue.Kind = pjObject);
end;

function JsonMember(AObject: TParceleCartJson; const AName: string): TParceleCartJson;
begin
  if JsonIsObject(AObject) then
    Result := AObject.Find(AName)
  else
    Result := nil;
end;

function JsonValueToString(AValue: TParceleCartJson): string;
begin
  Result := '';
  if AValue = nil then
    Exit;
  if (AValue.Kind = pjString) or (AValue.Kind = pjNumber) then
    Result := AValue.Text
  else if AValue.Kind = pjBoolean then
  begin
    if AValue.AsBoolean then
      Result := 'true'
    else
      Result := 'false';
  end;
end;

function JsonGetString(AObject: TParceleCartJson; const AName: string): string;
begin
  Result := JsonValueToString(JsonMember(AObject, AName));
end;

function IsNumberOrString(AValue: TParceleCartJson): Boolean;
begin
  Result := (AValue <> nil) and ((AValue.Kind = pjNumber) or (AValue.Kind = pjString));
end;

function JsonGetInteger(AObject: TParceleCartJson; const AName: string; out AValue: Integer): Boolean;
var
  Member: TParceleCartJson;
begin
  AValue := 0;
  Result := False;
  Member := JsonMember(AObject, AName);
  if IsNumberOrString(Member) then
    Result := ParceleCartTextToInteger(Member.Text, AValue);
end;

function JsonGetInt64(AObject: TParceleCartJson; const AName: string; out AValue: Int64): Boolean;
var
  Member: TParceleCartJson;
begin
  AValue := 0;
  Result := False;
  Member := JsonMember(AObject, AName);
  if IsNumberOrString(Member) then
    Result := ParceleCartTextToInt64(Member.Text, AValue);
end;

function JsonGetCurrency(AObject: TParceleCartJson; const AName: string; out AValue: Currency): Boolean;
var
  Member: TParceleCartJson;
begin
  AValue := 0;
  Result := False;
  Member := JsonMember(AObject, AName);
  if IsNumberOrString(Member) then
    Result := ParceleCartTextToCurrency(Member.Text, AValue);
end;

function JsonGetBoolean(AObject: TParceleCartJson; const AName: string; out AValue: Boolean): Boolean;
var
  Member: TParceleCartJson;
begin
  AValue := False;
  Result := False;
  Member := JsonMember(AObject, AName);
  if Member = nil then
    Exit;
  if Member.Kind = pjBoolean then
  begin
    AValue := Member.AsBoolean;
    Result := True;
  end
  else if (Member.Kind = pjString) and (SameText(Member.Text, 'true') or SameText(Member.Text, 'false')) then
  begin
    AValue := SameText(Member.Text, 'true');
    Result := True;
  end;
end;

function JsonGetStringArray(AObject: TParceleCartJson; const AName: string): TParceleCartStringArray;
var
  Member: TParceleCartJson;
  I: Integer;
begin
  Result := nil;
  Member := JsonMember(AObject, AName);
  if (Member = nil) or (Member.Kind <> pjArray) then
    Exit;
  SetLength(Result, Member.Count);
  for I := 0 to Member.Count - 1 do
    Result[I] := JsonValueToString(Member.Items[I]);
end;

function JsonArrayCount(AValue: TParceleCartJson): Integer;
begin
  if (AValue <> nil) and (AValue.Kind = pjArray) then
    Result := AValue.Count
  else
    Result := 0;
end;

function JsonArrayItem(AValue: TParceleCartJson; AIndex: Integer): TParceleCartJson;
begin
  if (AValue <> nil) and (AValue.Kind = pjArray) then
    Result := AValue.Items[AIndex]
  else
    Result := nil;
end;

end.
