unit ParceleCart.Resources;

{ Recursos da API ParceleCart: um metodo por rota da documentacao publica.

  Todos os metodos sao sincronos e devolvem records (nada para liberar).
  Resposta fora de 2xx vira excecao (ParceleCart.Errors). Resultado de
  negocio (cartao recusado, "errors" do Pix) vem no record, nao e excecao.

  Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, ParceleCart.Text, ParceleCart.Json, ParceleCart.Http, ParceleCart.Models;

type
  /// <summary>Base dos recursos: guarda o TParceleCartRequester (o cliente e o dono).</summary>
  TParceleCartResource = class
  protected
    FRequester: TParceleCartRequester;
  public
    constructor Create(ARequester: TParceleCartRequester);
  end;

  /// <summary>
  ///   Autenticacao manual. O cliente ja faz login e renova o token sozinho;
  ///   use so se quiser controlar o token por conta propria.
  /// </summary>
  TParceleCartAuth = class(TParceleCartResource)
  public
    /// <summary>Troca clientId e clientSecret por um token JWT (POST /v1/auth/login).</summary>
    function Login(const ARequest: TAuthLoginRequest): TAuthLoginResponse;
    /// <summary>Renova um token ainda valido (POST /v1/auth/refresh-token).</summary>
    function RefreshToken(const ARequest: TRefreshTokenRequest): TRefreshTokenResponse;
  end;

  /// <summary>Links de pagamento.</summary>
  TParceleCartPaymentLinks = class(TParceleCartResource)
  public
    /// <summary>
    ///   Cria um link de pagamento (POST /v1/payment-link). valueLiquid em
    ///   centavos. Chama-se CreateLink porque Create e o construtor no Delphi.
    /// </summary>
    function CreateLink(const ARequest: TPaymentLinkRequest): TPaymentLink;
    /// <summary>Lista os links de um periodo (GET /v1/payment-link/list).</summary>
    function List(const AParams: TListPaymentLinksParams): TPaymentLinkListResponse;
    /// <summary>Consulta um link, com pedidos e tentativas (GET /v1/payment-link/{idLinkPayment}).</summary>
    function Get(const AIdLinkPayment: string): TPaymentLinkDetail;
    /// <summary>Comprovante do link pago (GET /v1/payment-link/receipt-pdf/{idPaymentLink}).</summary>
    function GetReceiptPdf(const AIdPaymentLink: string): TReceiptPdf;
    /// <summary>Cancela um link pendente (POST /v1/payment-link/cancel/{id}).</summary>
    function Cancel(const AId: string): TMessageResponse;
  end;

  /// <summary>Cobrancas: cartao de credito, Pix QR Code e Bolepix.</summary>
  TParceleCartCharges = class(TParceleCartResource)
  public
    /// <summary>Gera um Bolepix (boleto com Pix) (POST /v1/payment-link/add-payment-boleto-pix).</summary>
    function CreateBoletoPix(const ARequest: TBoletoPixRequest): TBolepixResult;
    /// <summary>Gera o Pix QR Code de um link (POST /v1/payment/pix-qrcode/generate).</summary>
    function GeneratePixQrCode(const ARequest: TPixQrCodeRequest): TPixQrCodeResult;
    /// <summary>
    ///   Cria o link e cobra no cartao numa chamada so (POST /v1/payment/credit-card/pay).
    ///   valueBrute em centavos. Recebe dados de cartao: chame so do servidor.
    ///   Nunca e repetida automaticamente, para nao cobrar duas vezes.
    /// </summary>
    function PayWithCreditCard(const ARequest: TCreditCardChargeRequest): TCreditCardChargeResult;
  end;

  /// <summary>Pedidos associados a links de pagamento ou vendas.</summary>
  TParceleCartOrders = class(TParceleCartResource)
  public
    /// <summary>Adiciona ou atualiza pedidos de um link ou de uma venda (POST /v1/order). A API nao devolve corpo.</summary>
    procedure Upsert(const ARequest: TOrderUpsertRequest);
  end;

  /// <summary>Vendas (cartao, Pix e boleto).</summary>
  TParceleCartSales = class(TParceleCartResource)
  public
    /// <summary>Lista as vendas de um periodo (GET /v1/sale/list).</summary>
    function List(const AParams: TListSalesParams): TSaleListResponse;
    /// <summary>Consulta uma venda (GET /v1/sale/{id}).</summary>
    function Get(const AId: string): TSaleDetail;
  end;

  /// <summary>Recebiveis por dia ou por mes.</summary>
  TParceleCartReceivables = class(TParceleCartResource)
  public
    /// <summary>Recebiveis de um dia. GetDaily(2026, 9, 2) consulta /v1/receivable/date/2026/09/02.</summary>
    function GetDaily(AYear, AMonth, ADay: Integer): TReceivableDaily; overload;
    /// <summary>Recebiveis de um dia, com texto: GetDaily('2026', '09', '02').</summary>
    function GetDaily(const AYear, AMonth, ADay: string): TReceivableDaily; overload;
    /// <summary>Recebiveis do mes, um item por dia. GetMonthly(2026, 9) consulta /v1/receivable/2026/09.</summary>
    function GetMonthly(AYear, AMonth: Integer): TReceivableMonthly; overload;
    /// <summary>Recebiveis do mes, com texto: GetMonthly('2026', '09').</summary>
    function GetMonthly(const AYear, AMonth: string): TReceivableMonthly; overload;
  end;

  /// <summary>Simulador de taxas.</summary>
  TParceleCartSimulator = class(TParceleCartResource)
  public
    /// <summary>Condicoes de pagamento (credito por parcela, debito e Pix) para um valor (POST /v1/simulator/consult-payment-fees).</summary>
    function ConsultPaymentFees(const ARequest: TFeeSimulationRequest): TFeeSimulationResult;
  end;

implementation

{ TParceleCartResource }

constructor TParceleCartResource.Create(ARequester: TParceleCartRequester);
begin
  inherited Create;
  FRequester := ARequester;
end;

{ TParceleCartAuth }

function TParceleCartAuth.Login(const ARequest: TAuthLoginRequest): TAuthLoginResponse;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/auth/login', '',
    JsonToTextAndFree(AuthLoginRequestToJson(ARequest)), True, False);
  try
    Result := JsonToAuthLoginResponse(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartAuth.RefreshToken(const ARequest: TRefreshTokenRequest): TRefreshTokenResponse;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/auth/refresh-token', '',
    JsonToTextAndFree(RefreshTokenRequestToJson(ARequest)), True, False);
  try
    Result := JsonToRefreshTokenResponse(Json);
  finally
    Json.Free;
  end;
end;

{ TParceleCartPaymentLinks }

function TParceleCartPaymentLinks.CreateLink(const ARequest: TPaymentLinkRequest): TPaymentLink;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/payment-link', '',
    JsonToTextAndFree(PaymentLinkRequestToJson(ARequest)), True, True);
  try
    Result := JsonToPaymentLink(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartPaymentLinks.List(const AParams: TListPaymentLinksParams): TPaymentLinkListResponse;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmGet, '/v1/payment-link/list', ListPaymentLinksParamsToQuery(AParams),
    '', False, True);
  try
    Result := JsonToPaymentLinkListResponse(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartPaymentLinks.Get(const AIdLinkPayment: string): TPaymentLinkDetail;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/payment-link/' + ParceleCartPathSegment(AIdLinkPayment, 'o id do link de pagamento');
  Json := FRequester.Request(hmGet, Path, '', '', False, True);
  try
    Result := JsonToPaymentLinkDetail(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartPaymentLinks.GetReceiptPdf(const AIdPaymentLink: string): TReceiptPdf;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/payment-link/receipt-pdf/' + ParceleCartPathSegment(AIdPaymentLink, 'o id do link de pagamento');
  Json := FRequester.Request(hmGet, Path, '', '', False, True);
  try
    Result := JsonToReceiptPdf(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartPaymentLinks.Cancel(const AId: string): TMessageResponse;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/payment-link/cancel/' + ParceleCartPathSegment(AId, 'o id do link de pagamento');
  { Sem corpo e sem Content-Type. }
  Json := FRequester.Request(hmPost, Path, '', '', False, True);
  try
    Result := JsonToMessageResponse(Json);
  finally
    Json.Free;
  end;
end;

{ TParceleCartCharges }

function TParceleCartCharges.CreateBoletoPix(const ARequest: TBoletoPixRequest): TBolepixResult;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/payment-link/add-payment-boleto-pix', '',
    JsonToTextAndFree(BoletoPixRequestToJson(ARequest)), True, True);
  try
    Result := JsonToBolepixResult(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartCharges.GeneratePixQrCode(const ARequest: TPixQrCodeRequest): TPixQrCodeResult;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/payment/pix-qrcode/generate', '',
    JsonToTextAndFree(PixQrCodeRequestToJson(ARequest)), True, True);
  try
    Result := JsonToPixQrCodeResult(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartCharges.PayWithCreditCard(const ARequest: TCreditCardChargeRequest): TCreditCardChargeResult;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/payment/credit-card/pay', '',
    JsonToTextAndFree(CreditCardChargeRequestToJson(ARequest)), True, True);
  try
    Result := JsonToCreditCardChargeResult(Json);
  finally
    Json.Free;
  end;
end;

{ TParceleCartOrders }

procedure TParceleCartOrders.Upsert(const ARequest: TOrderUpsertRequest);
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/order', '',
    JsonToTextAndFree(OrderUpsertRequestToJson(ARequest)), True, True);
  { A API responde com corpo vazio; se vier algo, e ignorado. }
  Json.Free;
end;

{ TParceleCartSales }

function TParceleCartSales.List(const AParams: TListSalesParams): TSaleListResponse;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmGet, '/v1/sale/list', ListSalesParamsToQuery(AParams), '', False, True);
  try
    Result := JsonToSaleListResponse(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartSales.Get(const AId: string): TSaleDetail;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/sale/' + ParceleCartPathSegment(AId, 'o id da venda');
  Json := FRequester.Request(hmGet, Path, '', '', False, True);
  try
    Result := JsonToSaleDetail(Json);
  finally
    Json.Free;
  end;
end;

{ TParceleCartReceivables }

function TParceleCartReceivables.GetDaily(AYear, AMonth, ADay: Integer): TReceivableDaily;
begin
  Result := GetDaily(IntToStr(AYear), ParceleCartTwoDigits(AMonth), ParceleCartTwoDigits(ADay));
end;

function TParceleCartReceivables.GetDaily(const AYear, AMonth, ADay: string): TReceivableDaily;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/receivable/date/' + ParceleCartPathSegment(AYear, 'o ano') + '/' +
    ParceleCartPathSegment(AMonth, 'o m'#234's') + '/' + ParceleCartPathSegment(ADay, 'o dia');
  Json := FRequester.Request(hmGet, Path, '', '', False, True);
  try
    Result := JsonToReceivableDaily(Json);
  finally
    Json.Free;
  end;
end;

function TParceleCartReceivables.GetMonthly(AYear, AMonth: Integer): TReceivableMonthly;
begin
  Result := GetMonthly(IntToStr(AYear), ParceleCartTwoDigits(AMonth));
end;

function TParceleCartReceivables.GetMonthly(const AYear, AMonth: string): TReceivableMonthly;
var
  Path: string;
  Json: TParceleCartJson;
begin
  Path := '/v1/receivable/' + ParceleCartPathSegment(AYear, 'o ano') + '/' +
    ParceleCartPathSegment(AMonth, 'o m'#234's');
  Json := FRequester.Request(hmGet, Path, '', '', False, True);
  try
    Result := JsonToReceivableMonthly(Json);
  finally
    Json.Free;
  end;
end;

{ TParceleCartSimulator }

function TParceleCartSimulator.ConsultPaymentFees(const ARequest: TFeeSimulationRequest): TFeeSimulationResult;
var
  Json: TParceleCartJson;
begin
  Json := FRequester.Request(hmPost, '/v1/simulator/consult-payment-fees', '',
    JsonToTextAndFree(FeeSimulationRequestToJson(ARequest)), True, True);
  try
    Result := JsonToFeeSimulationResult(Json);
  finally
    Json.Free;
  end;
end;

end.
