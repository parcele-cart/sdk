unit ParceleCart.Text;

{ Utilidades de texto do SDK ParceleCart.

  - Listas de texto e de bytes (sem generics, para compilar no Delphi 7).
  - Conversao de/para UTF-8 (a API so fala UTF-8).
  - Codificacao de URL (parametros de caminho e de consulta).
  - Numeros <-> texto SEMPRE com ponto decimal, sem depender da
    configuracao regional do Windows (no Brasil o separador e virgula).
  - Base64 URL (para ler a validade do JWT).

  Compila do Delphi 7 ao 12. Este arquivo e ASCII puro de proposito:
  o Delphi 7 nao le fontes em UTF-8. Letras acentuadas em textos usam
  o codigo do caractere (#227 = a com til, #231 = c cedilha...). }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils;

type
  /// <summary>Lista de textos (por exemplo, orderIds).</summary>
  TParceleCartStringArray = array of string;

  /// <summary>Sequencia de bytes (por exemplo, o corpo em UTF-8).</summary>
  TParceleCartBytes = array of Byte;

/// <summary>Monta uma lista de textos: ParceleCartStrings(['PEDIDO-1', 'PEDIDO-2']).</summary>
function ParceleCartStrings(const AItems: array of string): TParceleCartStringArray;

/// <summary>Lista de textos vazia.</summary>
function ParceleCartNoStrings: TParceleCartStringArray;

/// <summary>Acrescenta um texto no fim da lista.</summary>
procedure ParceleCartAppendString(var AItems: TParceleCartStringArray; const AValue: string);

/// <summary>Junta os textos com o separador informado.</summary>
function ParceleCartJoin(const AItems: TParceleCartStringArray; const ASeparator: string): string;

/// <summary>True se a lista tem exatamente este texto.</summary>
function ParceleCartContains(const AItems: TParceleCartStringArray; const AValue: string): Boolean;

/// <summary>Texto -> bytes UTF-8.</summary>
function ParceleCartStringToUtf8(const AText: string): TParceleCartBytes;

/// <summary>
///   Bytes UTF-8 -> texto. Ignora o BOM, se houver. Byte invalido vira o
///   caractere de substituicao (no Delphi 7/2007, '?'): o resto do texto nao se perde.
/// </summary>
function ParceleCartUtf8ToString(const ABytes: TParceleCartBytes): string;

/// <summary>Codifica para URL (UTF-8, percent-encoding). Mantem so A-Z a-z 0-9 - _ . ~</summary>
function ParceleCartUrlEncode(const AText: string): string;

/// <summary>Acrescenta nome=valor na consulta. Valor vazio nao entra.</summary>
procedure ParceleCartQueryAdd(var AQuery: string; const AName, AValue: string);

/// <summary>Configuracao numerica do SDK: ponto decimal, independente do Windows.</summary>
function ParceleCartFormatSettings: TFormatSettings;

/// <summary>Inteiro -> texto.</summary>
function ParceleCartIntToText(AValue: Integer): string;

/// <summary>Inteiro de 64 bits -> texto.</summary>
function ParceleCartInt64ToText(AValue: Int64): string;

/// <summary>Currency -> texto com ponto decimal (150.75).</summary>
function ParceleCartCurrencyToText(AValue: Currency): string;

/// <summary>Double -> texto com ponto decimal.</summary>
function ParceleCartFloatToText(AValue: Double): string;

/// <summary>Texto -> inteiro. Aceita "3" e tambem "3.0".</summary>
function ParceleCartTextToInteger(const AText: string; out AValue: Integer): Boolean;

/// <summary>Texto -> inteiro de 64 bits. Aceita "3" e tambem "3.0".</summary>
function ParceleCartTextToInt64(const AText: string; out AValue: Int64): Boolean;

/// <summary>Texto com ponto decimal -> Currency ("150.75" -> 150,75).</summary>
function ParceleCartTextToCurrency(const AText: string; out AValue: Currency): Boolean;

/// <summary>Numero com dois digitos: 9 -> '09'.</summary>
function ParceleCartTwoDigits(AValue: Integer): string;

/// <summary>Decodifica Base64 URL (sem preenchimento). Lanca EConvertError se invalido.</summary>
function ParceleCartBase64UrlDecode(const AText: string): TParceleCartBytes;

implementation

uses
  Windows;

const
  CodePageUtf8 = 65001;

var
  GFormat: TFormatSettings;

function ParceleCartStrings(const AItems: array of string): TParceleCartStringArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, Length(AItems));
  for I := 0 to High(AItems) do
    Result[I] := AItems[I];
end;

function ParceleCartNoStrings: TParceleCartStringArray;
begin
  Result := nil;
end;

procedure ParceleCartAppendString(var AItems: TParceleCartStringArray; const AValue: string);
var
  N: Integer;
begin
  N := Length(AItems);
  SetLength(AItems, N + 1);
  AItems[N] := AValue;
end;

function ParceleCartJoin(const AItems: TParceleCartStringArray; const ASeparator: string): string;
var
  I: Integer;
begin
  Result := '';
  for I := 0 to High(AItems) do
  begin
    if I > 0 then
      Result := Result + ASeparator;
    Result := Result + AItems[I];
  end;
end;

function ParceleCartContains(const AItems: TParceleCartStringArray; const AValue: string): Boolean;
var
  I: Integer;
begin
  Result := False;
  for I := 0 to High(AItems) do
    if AItems[I] = AValue then
    begin
      Result := True;
      Exit;
    end;
end;

function ParceleCartStringToUtf8(const AText: string): TParceleCartBytes;
var
  Utf8: UTF8String;
  Len: Integer;
begin
  Result := nil;
{$IFDEF UNICODE}
  Utf8 := UTF8Encode(AText);
{$ELSE}
  Utf8 := UTF8Encode(WideString(AText));
{$ENDIF}
  Len := Length(Utf8);
  SetLength(Result, Len);
  if Len > 0 then
    Move(Pointer(Utf8)^, Result[0], Len);
end;

function ParceleCartUtf8ToString(const ABytes: TParceleCartBytes): string;
var
  Wide: WideString;
  Start, Count, WideLen: Integer;
begin
  { MultiByteToWideChar com flags 0 troca sequencias invalidas pelo caractere
    de substituicao em vez de falhar (o UTF8Decode do Delphi 7 devolveria
    vazio por causa de um unico byte ruim). }
  Result := '';
  Start := 0;
  if (Length(ABytes) >= 3) and (ABytes[0] = $EF) and (ABytes[1] = $BB) and (ABytes[2] = $BF) then
    Start := 3;
  Count := Length(ABytes) - Start;
  if Count <= 0 then
    Exit;
  WideLen := MultiByteToWideChar(CodePageUtf8, 0, PAnsiChar(@ABytes[Start]), Count, nil, 0);
  if WideLen <= 0 then
    Exit;
  SetLength(Wide, WideLen);
  WideLen := MultiByteToWideChar(CodePageUtf8, 0, PAnsiChar(@ABytes[Start]), Count, PWideChar(Wide), WideLen);
  SetLength(Wide, WideLen);
  { Delphi 2009+: WideString -> UnicodeString, sem perda. Delphi 7/2007:
    WideString -> AnsiString pela pagina de codigo do Windows. }
  Result := Wide;
end;

function IsUnreservedByte(AByte: Byte): Boolean;
begin
  Result := ((AByte >= Ord('A')) and (AByte <= Ord('Z'))) or
            ((AByte >= Ord('a')) and (AByte <= Ord('z'))) or
            ((AByte >= Ord('0')) and (AByte <= Ord('9'))) or
            (AByte = Ord('-')) or (AByte = Ord('_')) or
            (AByte = Ord('.')) or (AByte = Ord('~'));
end;

function ParceleCartUrlEncode(const AText: string): string;
var
  Bytes: TParceleCartBytes;
  I: Integer;
begin
  Result := '';
  Bytes := ParceleCartStringToUtf8(AText);
  for I := 0 to High(Bytes) do
  begin
    if IsUnreservedByte(Bytes[I]) then
      Result := Result + Char(Bytes[I])
    else
      Result := Result + '%' + IntToHex(Bytes[I], 2);
  end;
end;

procedure ParceleCartQueryAdd(var AQuery: string; const AName, AValue: string);
begin
  if AValue = '' then
    Exit;
  if AQuery <> '' then
    AQuery := AQuery + '&';
  AQuery := AQuery + ParceleCartUrlEncode(AName) + '=' + ParceleCartUrlEncode(AValue);
end;

function ParceleCartFormatSettings: TFormatSettings;
begin
  Result := GFormat;
end;

function ParceleCartIntToText(AValue: Integer): string;
begin
  Result := IntToStr(AValue);
end;

function ParceleCartInt64ToText(AValue: Int64): string;
begin
  Result := IntToStr(AValue);
end;

function ParceleCartCurrencyToText(AValue: Currency): string;
begin
  Result := CurrToStr(AValue, GFormat);
end;

function ParceleCartFloatToText(AValue: Double): string;
begin
  Result := FloatToStr(AValue, GFormat);
end;

function ParceleCartTextToInt64(const AText: string; out AValue: Int64): Boolean;
var
  S: string;
  D: Double;
begin
  AValue := 0;
  S := Trim(AText);
  if S = '' then
  begin
    Result := False;
    Exit;
  end;
  Result := TryStrToInt64(S, AValue);
  if Result then
    Exit;
  AValue := 0;
  { Inteiro escrito como decimal ("3.0") ou com expoente ("1e3"). }
  if TryStrToFloat(S, D, GFormat) and (Frac(D) = 0) and (Abs(D) < 9.0E15) then
  begin
    AValue := Round(D);
    Result := True;
  end;
end;

function ParceleCartTextToInteger(const AText: string; out AValue: Integer): Boolean;
var
  Value64: Int64;
begin
  AValue := 0;
  Result := ParceleCartTextToInt64(AText, Value64);
  if Result then
  begin
    if (Value64 >= -2147483647 - 1) and (Value64 <= 2147483647) then
      AValue := Integer(Value64)
    else
      Result := False;
  end;
end;

function ParceleCartTextToCurrency(const AText: string; out AValue: Currency): Boolean;
var
  S: string;
  D: Double;
begin
  AValue := 0;
  S := Trim(AText);
  if S = '' then
  begin
    Result := False;
    Exit;
  end;
  Result := TryStrToCurr(S, AValue, GFormat);
  if Result then
    Exit;
  AValue := 0;
  if TryStrToFloat(S, D, GFormat) and (D < 922337203685477.0) and (D > -922337203685477.0) then
  begin
    AValue := D;
    Result := True;
  end;
end;

function ParceleCartTwoDigits(AValue: Integer): string;
begin
  if (AValue >= 0) and (AValue < 10) then
    Result := '0' + IntToStr(AValue)
  else
    Result := IntToStr(AValue);
end;

function Base64Value(AChar: Char): Integer;
begin
  if (AChar >= 'A') and (AChar <= 'Z') then
    Result := Ord(AChar) - Ord('A')
  else if (AChar >= 'a') and (AChar <= 'z') then
    Result := Ord(AChar) - Ord('a') + 26
  else if (AChar >= '0') and (AChar <= '9') then
    Result := Ord(AChar) - Ord('0') + 52
  else if (AChar = '+') or (AChar = '-') then
    Result := 62
  else if (AChar = '/') or (AChar = '_') then
    Result := 63
  else
    Result := -1;
end;

function ParceleCartBase64UrlDecode(const AText: string): TParceleCartBytes;
var
  I, Value, Buffer, Bits, Count: Integer;
begin
  Result := nil;
  SetLength(Result, (Length(AText) * 3) div 4 + 3);
  Count := 0;
  Buffer := 0;
  Bits := 0;
  for I := 1 to Length(AText) do
  begin
    if AText[I] = '=' then
      Break;
    Value := Base64Value(AText[I]);
    if Value < 0 then
      raise EConvertError.Create('Base64 invalido');
    Buffer := ((Buffer shl 6) or Value) and $FFFFFF;
    Inc(Bits, 6);
    if Bits >= 8 then
    begin
      Dec(Bits, 8);
      Result[Count] := Byte((Buffer shr Bits) and $FF);
      Inc(Count);
    end;
  end;
  SetLength(Result, Count);
end;

initialization
  { Variavel global: comeca zerada. So o separador decimal importa para as
    conversoes usadas aqui (CurrToStr, FloatToStr, TryStrToCurr,
    TryStrToFloat). O separador de milhar fica #0 de proposito: assim
    '150,75' nunca e lido como 15075. }
  GFormat.DecimalSeparator := '.';
  GFormat.ThousandSeparator := #0;
end.
