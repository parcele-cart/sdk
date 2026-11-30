unit ParceleCart.Client;

{ Cliente da API ParceleCart.

    var
      Client: TParceleCartClient;
      Req: TPaymentLinkRequest;
      Link: TPaymentLink;
    begin
      Client := TParceleCartClient.Create(ParceleCartOptions(
        GetEnvironmentVariable('PARCELECART_CLIENT_ID'),
        GetEnvironmentVariable('PARCELECART_CLIENT_SECRET'),
        peSandbox));
      try
        Req := NewPaymentLinkRequest;
        Req.valueLiquid := 15075;
        ...
        Link := Client.PaymentLinks.CreateLink(Req);
      finally
        Client.Free;
      end;
    end;

  O login acontece na primeira chamada e o token e renovado sozinho. Crie o
  cliente UMA vez e reaproveite (pode ser usado por varias threads).
  Quem cria o cliente libera (Free). As respostas sao records: nada a liberar.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, ParceleCart.Http, ParceleCart.Resources;

type
  /// <summary>Ambiente da API. peNotSet = nao informado (erro, a nao ser que BaseUrl seja informado).</summary>
  TParceleCartEnvironment = (peNotSet, peSandbox, peProduction);

  /// <summary>
  ///   Opcoes do cliente. Crie SEMPRE com ParceleCartOptions(...) ou
  ///   NewParceleCartOptions: variavel local de record nao e zerada pelo Delphi.
  /// </summary>
  TParceleCartOptions = record
    /// <summary>Credencial do integrador. Obrigatorio.</summary>
    ClientId: string;
    /// <summary>Segredo do integrador. Obrigatorio. Fica so em memoria; nunca vai para erro.</summary>
    ClientSecret: string;
    /// <summary>peSandbox ou peProduction. Obrigatorio, a nao ser que BaseUrl seja informado.</summary>
    Environment: TParceleCartEnvironment;
    /// <summary>Outro endereco da API (testes, homologacao interna). Substitui o Environment.</summary>
    BaseUrl: string;
    /// <summary>Tempo maximo de cada requisicao, em milissegundos. Padrao: 30000.</summary>
    TimeoutMs: Integer;
    /// <summary>Quantas vezes repetir um GET em falha de rede, 429, 502, 503 ou 504. Padrao: 2 (de 0 a 10).</summary>
    MaxRetries: Integer;
    /// <summary>Outro transporte HTTP (testes ou outro cliente HTTP). nil = WinHTTP.</summary>
    Transport: IParceleCartTransport;
    /// <summary>Relogio e espera (so em testes). nil = relogio do Windows.</summary>
    Runtime: IParceleCartRuntime;
  end;

  /// <summary>
  ///   Cliente da API. Recursos: PaymentLinks, Charges, Orders, Sales,
  ///   Receivables, Simulator e Auth. Quem cria libera (Free).
  /// </summary>
  TParceleCartClient = class
  private
    FBaseUrl: string;
    FRequester: TParceleCartRequester;
    FAuth: TParceleCartAuth;
    FPaymentLinks: TParceleCartPaymentLinks;
    FCharges: TParceleCartCharges;
    FOrders: TParceleCartOrders;
    FSales: TParceleCartSales;
    FReceivables: TParceleCartReceivables;
    FSimulator: TParceleCartSimulator;
  public
    /// <summary>Valida as opcoes (EParceleCartArgument se faltar algo). Nao chama a API.</summary>
    constructor Create(const AOptions: TParceleCartOptions);
    destructor Destroy; override;
    /// <summary>Endereco da API usado por este cliente.</summary>
    property BaseUrl: string read FBaseUrl;
    /// <summary>Autenticacao manual (opcional: o cliente ja cuida do token).</summary>
    property Auth: TParceleCartAuth read FAuth;
    /// <summary>Links de pagamento.</summary>
    property PaymentLinks: TParceleCartPaymentLinks read FPaymentLinks;
    /// <summary>Cobrancas: cartao de credito, Pix QR Code e Bolepix.</summary>
    property Charges: TParceleCartCharges read FCharges;
    /// <summary>Pedidos.</summary>
    property Orders: TParceleCartOrders read FOrders;
    /// <summary>Vendas.</summary>
    property Sales: TParceleCartSales read FSales;
    /// <summary>Recebiveis.</summary>
    property Receivables: TParceleCartReceivables read FReceivables;
    /// <summary>Simulador de taxas.</summary>
    property Simulator: TParceleCartSimulator read FSimulator;
  end;

/// <summary>Opcoes com os padroes (TimeoutMs 30000, MaxRetries 2) e Environment = peNotSet.</summary>
function NewParceleCartOptions: TParceleCartOptions;

/// <summary>Opcoes prontas: credenciais e ambiente, com os padroes no resto.</summary>
function ParceleCartOptions(const AClientId, AClientSecret: string;
  AEnvironment: TParceleCartEnvironment): TParceleCartOptions;

/// <summary>Endereco de cada ambiente ('' para peNotSet).</summary>
function ParceleCartEnvironmentUrl(AEnvironment: TParceleCartEnvironment): string;

implementation

uses
  ParceleCart.Errors, ParceleCart.WinHttp;

function NewParceleCartOptions: TParceleCartOptions;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  Result.Environment := peNotSet;
  Result.TimeoutMs := ParceleCartDefaultTimeoutMs;
  Result.MaxRetries := ParceleCartDefaultMaxRetries;
end;

function ParceleCartOptions(const AClientId, AClientSecret: string;
  AEnvironment: TParceleCartEnvironment): TParceleCartOptions;
begin
  Result := NewParceleCartOptions;
  Result.ClientId := AClientId;
  Result.ClientSecret := AClientSecret;
  Result.Environment := AEnvironment;
end;

function ParceleCartEnvironmentUrl(AEnvironment: TParceleCartEnvironment): string;
begin
  case AEnvironment of
    peSandbox: Result := ParceleCartSandboxUrl;
    peProduction: Result := ParceleCartProductionUrl;
  else
    Result := '';
  end;
end;

function ResolveBaseUrl(const AOptions: TParceleCartOptions): string;
var
  Url: string;
begin
  Url := Trim(AOptions.BaseUrl);
  if Url <> '' then
  begin
    if not (SameText(Copy(Url, 1, 7), 'http://') or SameText(Copy(Url, 1, 8), 'https://')) then
      raise EParceleCartArgument.Create('BaseUrl deve come'#231'ar com http:// ou https://.');
    while (Length(Url) > 0) and (Url[Length(Url)] = '/') do
      Delete(Url, Length(Url), 1);
    Result := Url;
    Exit;
  end;
  if AOptions.Environment = peNotSet then
    raise EParceleCartArgument.Create('Informe o Environment: peSandbox ou peProduction.');
  Result := ParceleCartEnvironmentUrl(AOptions.Environment);
  { Valor fora do enum (registro nao inicializado, typecast): vem vazio. }
  if Result = '' then
    raise EParceleCartArgument.Create('Environment inv'#225'lido: use peSandbox ou peProduction.');
end;

{ TParceleCartClient }

constructor TParceleCartClient.Create(const AOptions: TParceleCartOptions);
var
  Transport: IParceleCartTransport;
begin
  inherited Create;
  if Trim(AOptions.ClientId) = '' then
    raise EParceleCartArgument.Create('Informe o ClientId.');
  if Trim(AOptions.ClientSecret) = '' then
    raise EParceleCartArgument.Create('Informe o ClientSecret.');
  FBaseUrl := ResolveBaseUrl(AOptions);
  if AOptions.TimeoutMs <= 0 then
    raise EParceleCartArgument.Create('TimeoutMs deve ser maior que zero (milissegundos).');
  if (AOptions.MaxRetries < 0) or (AOptions.MaxRetries > 10) then
    raise EParceleCartArgument.Create('MaxRetries deve ficar entre 0 e 10.');

  Transport := AOptions.Transport;
  if Transport = nil then
    Transport := TParceleCartWinHttpTransport.Create;

  FRequester := TParceleCartRequester.Create(Transport, AOptions.Runtime, FBaseUrl,
    AOptions.TimeoutMs, AOptions.MaxRetries, AOptions.ClientId, AOptions.ClientSecret);
  FAuth := TParceleCartAuth.Create(FRequester);
  FPaymentLinks := TParceleCartPaymentLinks.Create(FRequester);
  FCharges := TParceleCartCharges.Create(FRequester);
  FOrders := TParceleCartOrders.Create(FRequester);
  FSales := TParceleCartSales.Create(FRequester);
  FReceivables := TParceleCartReceivables.Create(FRequester);
  FSimulator := TParceleCartSimulator.Create(FRequester);
end;

destructor TParceleCartClient.Destroy;
begin
  FSimulator.Free;
  FReceivables.Free;
  FSales.Free;
  FOrders.Free;
  FCharges.Free;
  FPaymentLinks.Free;
  FAuth.Free;
  FRequester.Free;
  inherited Destroy;
end;

end.
