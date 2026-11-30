unit ParceleCartScenarioTests;

{ Cenarios contra a API de verdade (sandbox ou release-v2): E01-E18 de
  scenarios/README.md, espelhando node/scenarios/api.e2e.ts.

  Sem as variaveis de ambiente, cada cenario escreve "[Exx] pulado: motivo"
  no console e termina sem chamar nada (no DUnit aparece como OK).

  Regras de seguranca:
  - Producao e recusada, a nao ser com PARCELECART_E2E_ALLOW_PRODUCTION=1;
    mesmo assim, so rodam os cenarios marcados "Producao: sim".
  - Cartao (E16, E17) e Bolepix (E18) so com PARCELECART_E2E_CARD=1 /
    PARCELECART_E2E_BOLEPIX=1, e nunca em producao.
  - Todo pedido leva o prefixo SDK-E2E-DELPHI-<data e hora UTC>.
  - Todo link criado e cancelado no fim (TearDown do TParceleCartScenarioSetup),
    mesmo se um cenario falhar.
  - Credenciais so por variavel de ambiente; nunca aparecem no log.

  DUnit. Compila do Delphi 7 ao 12. ASCII puro de proposito. }

{$H+}
{$X+}
{$B-}

interface

uses
  SysUtils, Classes, TestFramework, TestExtensions,
  ParceleCart.Text, ParceleCart.Errors, ParceleCart.Http, ParceleCart.Models,
  ParceleCart.Client, ParceleCartTestSupport;

type
  TParceleCartScenarioTests = class(TTestCase)
  private
    function ScenarioEnabled(const AId: string): Boolean;
    function OutsideProduction(const AId: string): Boolean;
    function Requires(const AId: string; ACondition: Boolean; const AReason: string): Boolean;
  published
    procedure E01_LoginValido;
    procedure E02_LoginInvalido;
    procedure E03_SimuladorDeTaxas;
    procedure E04_CriarLink;
    procedure E05_ConsultarLink;
    procedure E06_ListarLinks;
    procedure E07_AssociarPedido;
    procedure E08_CancelarLink;
    procedure E09_LinkInexistente;
    procedure E10_DadosInvalidos;
    procedure E11_PixQrCode;
    procedure E12_ListarVendas;
    procedure E13_ConsultarVenda;
    procedure E14_RecebiveisDoMes;
    procedure E15_RecebiveisDoDia;
    procedure E16_CobrancaNoCartao;
    procedure E17_Comprovante;
    procedure E18_Bolepix;
  end;

  /// <summary>Cria o cliente antes dos cenarios e cancela os links abertos no fim.</summary>
  TParceleCartScenarioSetup = class(TTestSetup)
  public
    procedure SetUp; override;
    procedure TearDown; override;
  end;

implementation

uses
  Windows;

var
  GClientId: string;
  GClientSecret: string;
  GEnvironment: string;
  GBaseUrl: string;
  GConfigured: Boolean;
  GIsProduction: Boolean;
  GProductionBlocked: Boolean;
  GEnabled: Boolean;
  GCardEnabled: Boolean;
  GBolepixEnabled: Boolean;
  GClient: TParceleCartClient;
  GOpenLinks: TStringList;
  GSkipped: TStringList;
  GLinkId: string;
  GSaleId: string;
  GPaidCardLinkId: string;
  GRunTag: string;
  GToday: string;
  GTomorrow: string;
  GWeekAgo: string;
  GYear: string;
  GMonth: string;
  GDay: string;

procedure Log(const AText: string);
begin
  if IsConsole then
    WriteLn(AText);
end;

function UtcNow: TDateTime;
var
  SystemTime: TSystemTime;
begin
  GetSystemTime(SystemTime);
  Result := SystemTimeToDateTime(SystemTime);
end;

function EnvOr(const AName, ADefault: string): string;
begin
  Result := EnvVar(AName);
  if Result = '' then
    Result := ADefault;
end;

procedure ReadConfig;
begin
  GClientId := EnvVar('PARCELECART_CLIENT_ID');
  GClientSecret := EnvVar('PARCELECART_CLIENT_SECRET');
  GEnvironment := EnvVar('PARCELECART_ENVIRONMENT');
  GBaseUrl := EnvVar('PARCELECART_BASE_URL');
  GConfigured := (GClientId <> '') and (GClientSecret <> '') and ((GBaseUrl <> '') or (GEnvironment <> ''));
  { Producao pelo HOST da URL (com porta, maiusculas ou ponto final tambem). }
  GIsProduction := IsProductionTarget(GEnvironment, GBaseUrl);
  GProductionBlocked := GIsProduction and (EnvVar('PARCELECART_E2E_ALLOW_PRODUCTION') <> '1');
  GEnabled := GConfigured and not GProductionBlocked;
  GCardEnabled := GEnabled and not GIsProduction and (EnvVar('PARCELECART_E2E_CARD') = '1');
  GBolepixEnabled := GEnabled and not GIsProduction and (EnvVar('PARCELECART_E2E_BOLEPIX') = '1');
end;

function ScenarioOptions(const ASecret: string): TParceleCartOptions;
begin
  Result := NewParceleCartOptions;
  Result.ClientId := GClientId;
  Result.ClientSecret := ASecret;
  if GBaseUrl <> '' then
    Result.BaseUrl := GBaseUrl
  else if SameText(GEnvironment, 'sandbox') then
    Result.Environment := peSandbox
  else if SameText(GEnvironment, 'production') then
    Result.Environment := peProduction
  else
    raise Exception.Create('PARCELECART_ENVIRONMENT invalido: use sandbox ou production.');
end;

procedure Skip(const AId, AReason: string);
begin
  GSkipped.Add(AId);
  Log('[' + AId + '] pulado: ' + AReason);
end;

function CountChar(const AText: string; AChar: Char): Integer;
var
  I: Integer;
begin
  Result := 0;
  for I := 1 to Length(AText) do
    if AText[I] = AChar then
      Inc(Result);
end;

function StartsWithHttp(const AUrl: string): Boolean;
begin
  Result := SameText(Copy(AUrl, 1, 7), 'http://') or SameText(Copy(AUrl, 1, 8), 'https://');
end;

function ConditionPresent(const ACondition: TFeeSimulationCondition): Boolean;
begin
  Result := ACondition.HasInstallment_amount or ACondition.HasOriginal_amount or ACondition.HasInstallment or
    ACondition.HasTotal_amount or ACondition.HasTotal_effective_cost;
end;

function PageInfoPresent(const APageInfo: TPageInfo): Boolean;
begin
  Result := APageInfo.HasTotalPages or APageInfo.HasTotalItems or APageInfo.HasItemsPerPage or
    APageInfo.HasCurrentPage or APageInfo.HasHasPreviousPage or APageInfo.HasHasNextPage;
end;

function OrdersContain(const AOrders: TOrderInputArray; const AOrderId: string): Boolean;
var
  I: Integer;
begin
  Result := False;
  for I := 0 to High(AOrders) do
    if ParceleCartContains(AOrders[I].orderIds, AOrderId) then
    begin
      Result := True;
      Exit;
    end;
end;

procedure ForgetOpenLink(const AId: string);
var
  Index: Integer;
begin
  Index := GOpenLinks.IndexOf(AId);
  if Index >= 0 then
    GOpenLinks.Delete(Index);
end;

function TestCustomer: TCustomer;
begin
  Result := NewCustomer;
  Result.name := 'Cliente Teste SDK';
  Result.email := 'sdk-e2e@example.com';
  Result.document := EnvVar('PARCELECART_E2E_DOCUMENT');
end;

{ TParceleCartScenarioSetup }

procedure TParceleCartScenarioSetup.SetUp;
var
  SaoPaulo: TDateTime;
begin
  inherited SetUp;
  { "Hoje" e "amanha" no fuso de Sao Paulo (UTC-3, sem horario de verao desde 2019). }
  SaoPaulo := UtcNow - (3 / 24);
  GToday := FormatDateTime('yyyy-mm-dd', SaoPaulo);
  GTomorrow := FormatDateTime('yyyy-mm-dd', SaoPaulo + 1);
  GWeekAgo := FormatDateTime('yyyy-mm-dd', SaoPaulo - 7);
  GYear := FormatDateTime('yyyy', SaoPaulo);
  GMonth := FormatDateTime('mm', SaoPaulo);
  GDay := FormatDateTime('dd', SaoPaulo);
  GRunTag := 'SDK-E2E-DELPHI-' + FormatDateTime('yyyymmddhhnnss', UtcNow);
  GLinkId := '';
  GSaleId := '';
  GPaidCardLinkId := '';
  GOpenLinks.Clear;
  GSkipped.Clear;

  if not GConfigured then
    Log('[cenarios] Pulados: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e ' +
      'PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL).')
  else if GProductionBlocked then
    Log('[cenarios] Producao recusada. Para rodar os cenarios seguros em producao: ' +
      'PARCELECART_E2E_ALLOW_PRODUCTION=1.')
  else
  begin
    if GBaseUrl <> '' then
      Log('[cenarios] Contra ' + GBaseUrl + ' (pedidos ' + GRunTag + ')')
    else
      Log('[cenarios] Contra ' + GEnvironment + ' (pedidos ' + GRunTag + ')');
    GClient := TParceleCartClient.Create(ScenarioOptions(GClientSecret));
  end;
end;

procedure TParceleCartScenarioSetup.TearDown;
var
  I: Integer;
begin
  try
    if GClient <> nil then
      for I := 0 to GOpenLinks.Count - 1 do
      begin
        try
          GClient.PaymentLinks.Cancel(GOpenLinks[I]);
          Log('[cenarios] Link cancelado no fim: ' + GOpenLinks[I]);
        except
          on E: Exception do
            Log('[cenarios] Nao consegui cancelar o link ' + GOpenLinks[I] + ': ' + E.Message);
        end;
      end;
    GOpenLinks.Clear;
    if GSkipped.Count > 0 then
      Log('[cenarios] Pulados: ' + GSkipped.CommaText);
  finally
    GClient.Free;
    GClient := nil;
    inherited TearDown;
  end;
end;

{ TParceleCartScenarioTests }

function TParceleCartScenarioTests.ScenarioEnabled(const AId: string): Boolean;
begin
  Result := GEnabled and (GClient <> nil);
  if Result then
    Exit;
  if not GConfigured then
    Skip(AId, 'sem PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e PARCELECART_ENVIRONMENT (ou _BASE_URL)')
  else if GProductionBlocked then
    Skip(AId, 'producao recusada (PARCELECART_E2E_ALLOW_PRODUCTION diferente de 1)')
  else
    Skip(AId, 'cliente nao foi criado');
end;

function TParceleCartScenarioTests.OutsideProduction(const AId: string): Boolean;
begin
  Result := ScenarioEnabled(AId);
  if Result and GIsProduction then
  begin
    Skip(AId, 'nunca roda em producao');
    Result := False;
  end;
end;

function TParceleCartScenarioTests.Requires(const AId: string; ACondition: Boolean; const AReason: string): Boolean;
begin
  Result := ACondition;
  if not Result then
    Skip(AId, AReason);
end;

procedure TParceleCartScenarioTests.E01_LoginValido;
var
  Req: TAuthLoginRequest;
  Resp: TAuthLoginResponse;
begin
  if not ScenarioEnabled('E01') then
    Exit;
  Req := NewAuthLoginRequest;
  Req.clientId := GClientId;
  Req.clientSecret := GClientSecret;
  Resp := GClient.Auth.Login(Req);
  Check(Resp.token <> '', 'token vazio');
  CheckEquals(2, CountChar(Resp.token, '.'), 'o JWT tem 3 partes');
end;

procedure TParceleCartScenarioTests.E02_LoginInvalido;
var
  Wrong: TParceleCartClient;
  Params: TListSalesParams;
begin
  if not ScenarioEnabled('E02') then
    Exit;
  Wrong := TParceleCartClient.Create(ScenarioOptions('segredo-invalido-cenario-e02'));
  try
    Params := NewListSalesParams;
    Params.startDate := GToday;
    Params.endDate := GToday;
    Params.startTime := '00:00:00';
    Params.endTime := '23:59:59';
    try
      Wrong.Sales.List(Params);
      Fail('esperava EParceleCartAuthentication');
    except
      on E: EParceleCartAuthentication do
        CheckEquals(401, E.Status);
    end;
  finally
    Wrong.Free;
  end;
end;

procedure TParceleCartScenarioTests.E03_SimuladorDeTaxas;
var
  Req: TFeeSimulationRequest;
  Fees: TFeeSimulationResult;
begin
  if not ScenarioEnabled('E03') then
    Exit;
  Req := NewFeeSimulationRequest;
  Req.HasValue := True;
  Req.value := 10000;
  Req.typeOut := TypeOut_CENTS;
  Fees := GClient.Simulator.ConsultPaymentFees(Req);
  Check(Length(Fees.CREDIT_CARD) >= 1, 'CREDIT_CARD com ao menos 1 parcela');
  Check(ConditionPresent(Fees.DEBIT), 'DEBIT presente');
  Check(ConditionPresent(Fees.PIX), 'PIX presente');
end;

procedure TParceleCartScenarioTests.E04_CriarLink;
var
  Req: TPaymentLinkRequest;
  Link: TPaymentLink;
begin
  if not ScenarioEnabled('E04') then
    Exit;
  Req := NewPaymentLinkRequest;
  Req.valueLiquid := 100;
  Req.expirationDate := GTomorrow;
  SetLength(Req.orders, 1);
  Req.orders[0].orderIds := ParceleCartStrings([GRunTag + '-E04']);
  Req.orders[0].description := 'Cenario E04 do SDK';
  Req.availableLinkMethods := ParceleCartStrings([LinkMethod_PIX_QR_CODE, LinkMethod_CARD]);
  Link := GClient.PaymentLinks.CreateLink(Req);
  if Link.id <> '' then
  begin
    { Registra antes de conferir: se algo falhar, o link ainda e cancelado no fim. }
    GLinkId := Link.id;
    GOpenLinks.Add(Link.id);
  end;
  Check(Link.id <> '', 'id');
  Check(StartsWithHttp(Link.paymentUrl), 'paymentUrl: ' + Link.paymentUrl);
  CheckEquals(PaymentLinkStatus_PENDENTE, Link.status);
end;

procedure TParceleCartScenarioTests.E05_ConsultarLink;
var
  Detail: TPaymentLinkDetail;
begin
  if not ScenarioEnabled('E05') then
    Exit;
  if not Requires('E05', GLinkId <> '', 'sem o link do E04') then
    Exit;
  Detail := GClient.PaymentLinks.Get(GLinkId);
  CheckEquals(GLinkId, Detail.id);
  CheckEquals(PaymentLinkStatus_PENDENTE, Detail.status);
  Check(OrdersContain(Detail.orders, GRunTag + '-E04'), 'pedido do E04 no link');
end;

procedure TParceleCartScenarioTests.E06_ListarLinks;
var
  Params: TListPaymentLinksParams;
  Page: TPaymentLinkListResponse;
  I: Integer;
  Found: Boolean;
begin
  if not ScenarioEnabled('E06') then
    Exit;
  if not Requires('E06', GLinkId <> '', 'sem o link do E04') then
    Exit;
  Params := NewListPaymentLinksParams;
  Params.dateType := DateType_CREATION;
  Params.startDate := GToday;
  Params.endDate := GToday;
  Params.startTime := '00:00:00';
  Params.endTime := '23:59:59';
  Params.orderField := ListPaymentLinksParamsOrderField_createdAt;
  Params.orderOrientation := OrderOrientation_DESC;
  Params.HasLimit := True;
  Params.limit := 50;
  Page := GClient.PaymentLinks.List(Params);
  Check(PageInfoPresent(Page.pageInfo), 'pageInfo');
  Found := False;
  for I := 0 to High(Page.edges) do
    if Page.edges[I].node.id = GLinkId then
      Found := True;
  Check(Found, 'o link do E04 aparece na lista');
end;

procedure TParceleCartScenarioTests.E07_AssociarPedido;
var
  Req: TOrderUpsertRequest;
  Detail: TPaymentLinkDetail;
begin
  if not ScenarioEnabled('E07') then
    Exit;
  if not Requires('E07', GLinkId <> '', 'sem o link do E04') then
    Exit;
  Req := NewOrderUpsertRequest;
  Req.idTypeAllocated := GLinkId;
  Req.typeAllocated := TypeAllocated_PAYMENTS;
  SetLength(Req.orders, 1);
  Req.orders[0].orderIds := ParceleCartStrings([GRunTag + '-E07']);
  Req.orders[0].description := 'Cenario E07 do SDK';
  GClient.Orders.Upsert(Req);
  Detail := GClient.PaymentLinks.Get(GLinkId);
  Check(OrdersContain(Detail.orders, GRunTag + '-E07'), 'pedido novo no link');
end;

procedure TParceleCartScenarioTests.E08_CancelarLink;
var
  Response: TMessageResponse;
  Detail: TPaymentLinkDetail;
begin
  if not ScenarioEnabled('E08') then
    Exit;
  if not Requires('E08', GLinkId <> '', 'sem o link do E04') then
    Exit;
  Response := GClient.PaymentLinks.Cancel(GLinkId);
  Check(Response.message <> '', 'mensagem de sucesso');
  ForgetOpenLink(GLinkId);
  Detail := GClient.PaymentLinks.Get(GLinkId);
  CheckEquals(PaymentLinkStatus_CANCELADO, Detail.status);
end;

procedure TParceleCartScenarioTests.E09_LinkInexistente;
begin
  if not ScenarioEnabled('E09') then
    Exit;
  try
    GClient.PaymentLinks.Get('00000000-0000-4000-8000-000000000000');
    Fail('esperava EParceleCartNotFound');
  except
    on E: EParceleCartNotFound do
      CheckEquals(404, E.Status);
  end;
end;

procedure TParceleCartScenarioTests.E10_DadosInvalidos;
var
  Req: TPaymentLinkRequest;
begin
  if not ScenarioEnabled('E10') then
    Exit;
  Req := NewPaymentLinkRequest;
  Req.valueLiquid := 100;
  Req.expirationDate := 'data-invalida';
  { Sem orders: lista vazia nao vai no JSON. }
  try
    GClient.PaymentLinks.CreateLink(Req);
    Fail('esperava EParceleCartBadRequest');
  except
    on E: EParceleCartBadRequest do
      Check(Length(E.Messages) >= 1, 'ao menos 1 mensagem');
  end;
end;

procedure TParceleCartScenarioTests.E11_PixQrCode;
var
  Req: TPixQrCodeRequest;
  Pix: TPixQrCodeResult;
begin
  if not OutsideProduction('E11') then
    Exit;
  Req := NewPixQrCodeRequest;
  Req.paymentLink.expirationDate := GTomorrow;
  Req.paymentLink.valueLiquid := 100;
  SetLength(Req.paymentLink.orders, 1);
  Req.paymentLink.orders[0].orderIds := ParceleCartStrings([GRunTag + '-E11']);
  Pix := GClient.Charges.GeneratePixQrCode(Req);
  if Pix.idPaymentLink <> '' then
    GOpenLinks.Add(Pix.idPaymentLink);
  Check(Pix.idPaymentLink <> '', 'idPaymentLink');
  Check(Pix.pixQrCode.emv <> '', 'codigo copia e cola');
end;

procedure TParceleCartScenarioTests.E12_ListarVendas;
var
  Params: TListSalesParams;
  Page: TSaleListResponse;
begin
  if not ScenarioEnabled('E12') then
    Exit;
  Params := NewListSalesParams;
  Params.startDate := GWeekAgo;
  Params.endDate := GToday;
  Params.startTime := '00:00:00';
  Params.endTime := '23:59:59';
  Params.HasLimit := True;
  Params.limit := 5;
  Page := GClient.Sales.List(Params);
  Check(PageInfoPresent(Page.pageInfo), 'pageInfo');
  if Length(Page.edges) > 0 then
    GSaleId := Page.edges[0].node.id;
end;

procedure TParceleCartScenarioTests.E13_ConsultarVenda;
var
  Sale: TSaleDetail;
begin
  if not ScenarioEnabled('E13') then
    Exit;
  if not Requires('E13', GSaleId <> '', 'o E12 nao trouxe vendas') then
    Exit;
  Sale := GClient.Sales.Get(GSaleId);
  CheckEquals(GSaleId, Sale.id);
end;

procedure TParceleCartScenarioTests.E14_RecebiveisDoMes;
var
  Days: TReceivableMonthly;
begin
  if not ScenarioEnabled('E14') then
    Exit;
  Days := GClient.Receivables.GetMonthly(GYear, GMonth);
  Check(True, 'lista lida (a API respondeu 2xx)');
  Log('[E14] ' + IntToStr(Length(Days)) + ' dia(s)');
end;

procedure TParceleCartScenarioTests.E15_RecebiveisDoDia;
var
  Daily: TReceivableDaily;
begin
  if not ScenarioEnabled('E15') then
    Exit;
  Daily := GClient.Receivables.GetDaily(GYear, GMonth, GDay);
  Check(True, 'objeto lido (a API respondeu 2xx)');
  Log('[E15] cartao: ' + IntToStr(Length(Daily.cardReceivables)) + ' bandeira(s); Pix: ' + Daily.pixReceivables);
end;

procedure TParceleCartScenarioTests.E16_CobrancaNoCartao;
var
  Req: TCreditCardChargeRequest;
  Charge: TCreditCardChargeResult;
begin
  if not OutsideProduction('E16') then
    Exit;
  if not Requires('E16', GCardEnabled, 'PARCELECART_E2E_CARD diferente de 1') then
    Exit;
  Req := NewCreditCardChargeRequest;
  Req.customer := TestCustomer;
  Req.payment.paymentMethod := CreditCardChargeRequestPaymentPaymentMethod_CREDIT_CARD;
  Req.payment.installment := 1;
  Req.cardInfo.number := EnvVar('PARCELECART_E2E_CARD_NUMBER');
  Req.cardInfo.holderName := EnvOr('PARCELECART_E2E_CARD_HOLDER', 'CLIENTE TESTE');
  Req.cardInfo.month := StrToIntDef(EnvVar('PARCELECART_E2E_CARD_MONTH'), 12);
  Req.cardInfo.year := StrToIntDef(EnvVar('PARCELECART_E2E_CARD_YEAR'), CurrentYear + 2);
  Req.cardInfo.cvv := EnvVar('PARCELECART_E2E_CARD_CVV');
  Req.paymentLink.valueBrute := 100;
  Req.paymentLink.expirationDate := GTomorrow;
  SetLength(Req.paymentLink.orders, 1);
  Req.paymentLink.orders[0].orderIds := ParceleCartStrings([GRunTag + '-E16']);
  Charge := GClient.Charges.PayWithCreditCard(Req);
  if Charge.idPaymentLink <> '' then
  begin
    if Charge.status = CreditCardChargeResultStatus_PAGO then
      GPaidCardLinkId := Charge.idPaymentLink
    else
      GOpenLinks.Add(Charge.idPaymentLink);
  end;
  Check(Charge.idPaymentLink <> '', 'idPaymentLink');
  Check((Charge.status = CreditCardChargeResultStatus_PENDENTE) or
    (Charge.status = CreditCardChargeResultStatus_PROCESSANDO) or
    (Charge.status = CreditCardChargeResultStatus_PAGO) or
    (Charge.status = CreditCardChargeResultStatus_CANCELADO) or
    (Charge.status = CreditCardChargeResultStatus_ESTORNADO), 'status da cobranca: ' + Charge.status);
end;

procedure TParceleCartScenarioTests.E17_Comprovante;
var
  Receipt: TReceiptPdf;
begin
  if not OutsideProduction('E17') then
    Exit;
  if not Requires('E17', GCardEnabled, 'PARCELECART_E2E_CARD diferente de 1') then
    Exit;
  if not Requires('E17', GPaidCardLinkId <> '', 'a cobranca do E16 nao ficou PAGO') then
    Exit;
  Receipt := GClient.PaymentLinks.GetReceiptPdf(GPaidCardLinkId);
  Check(StartsWithHttp(Receipt.urlPdf), 'urlPdf: ' + Receipt.urlPdf);
end;

procedure TParceleCartScenarioTests.E18_Bolepix;
var
  Req: TBoletoPixRequest;
  Bolepix: TBolepixResult;
  Id: string;
begin
  if not OutsideProduction('E18') then
    Exit;
  if not Requires('E18', GBolepixEnabled, 'PARCELECART_E2E_BOLEPIX diferente de 1') then
    Exit;
  Req := NewBoletoPixRequest;
  Req.customer := TestCustomer;
  Req.payment.dueDate := GTomorrow;
  Req.payment.valueLiquid := 500;
  SetLength(Req.payment.orders, 1);
  Req.payment.orders[0].orderIds := ParceleCartStrings([GRunTag + '-E18']);
  Req.payment.showPixOnPDF := True;
  Req.payment.showDocument := True;
  Req.payment.showImagesBase64 := False;
  Bolepix := GClient.Charges.CreateBoletoPix(Req);
  Id := Bolepix.paymentLink.paymentLinkId;
  if Id <> '' then
    GOpenLinks.Add(Id);
  Check(Id <> '', 'link do Bolepix');
end;

initialization
  GClient := nil;
  GOpenLinks := TStringList.Create;
  GSkipped := TStringList.Create;
  ReadConfig;
  RegisterTest(TParceleCartScenarioSetup.Create(TParceleCartScenarioTests.Suite));

finalization
  GClient.Free;
  GClient := nil;
  GOpenLinks.Free;
  GSkipped.Free;

end.
