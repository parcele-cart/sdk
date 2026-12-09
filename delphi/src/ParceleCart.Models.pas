unit ParceleCart.Models;

{ GERADO por delphi/scripts/generate-models.mjs a partir de openapi/openapi.json
  (ParceleCart API 1.0.0). NAO EDITE A MAO:
  rode "node delphi/scripts/generate-models.mjs" depois de mudar o contrato.

  Records sem metodos (compila do Delphi 7 ao 12). Campos com o mesmo nome
  da API; palavra reservada do Delphi ganha "_" no fim (type -> type_).
  Numero ou booleano opcional tem a flag HasXxx. Na escrita, texto vazio,
  lista vazia, objeto sem campo preenchido e HasXxx = False nao vao no JSON.

  Sempre comece um registro com NewXxx (ex.: Req := NewPaymentLinkRequest):
  variavel local de record nao e zerada pelo Delphi. NewXxx tambem preenche
  os padroes da API de campos obrigatorios booleanos e de texto (nunca
  numeros). JsonToXxx (leitura) mostra so o que veio na resposta. }

{$H+}
{$X+}
{$B-}

interface

uses
  ParceleCart.Text, ParceleCart.Json;

const
  { OrderOrientation: Orientacao da ordenacao. }
  OrderOrientation_ASC = 'ASC';
  OrderOrientation_DESC = 'DESC';

  { DateType: Data de referencia do filtro: `DUE_DATE` (vencimento), `CREATION` (criacao), `UPDATE` (ultima atualizacao), `PAYMENT_DATE` (pagamento). }
  DateType_DUE_DATE = 'DUE_DATE';
  DateType_CREATION = 'CREATION';
  DateType_UPDATE = 'UPDATE';
  DateType_PAYMENT_DATE = 'PAYMENT_DATE';

  { LinkMethod: Metodo de pagamento disponivel no checkout. }
  LinkMethod_CARD = 'CARD';
  LinkMethod_PIX_QR_CODE = 'PIX_QR_CODE';
  LinkMethod_BOLETO = 'BOLETO';

  { PaymentLinkStatus: Status do link de pagamento. }
  PaymentLinkStatus_PENDENTE = 'PENDENTE';
  PaymentLinkStatus_PROCESSANDO = 'PROCESSANDO';
  PaymentLinkStatus_PAGO = 'PAGO';
  PaymentLinkStatus_EXPIRADO = 'EXPIRADO';
  PaymentLinkStatus_CANCELADO = 'CANCELADO';
  PaymentLinkStatus_ESTORNADA = 'ESTORNADA';

  { SaleStatus: Status da venda. }
  SaleStatus_PENDENTE = 'PENDENTE';
  SaleStatus_CONFIRMADA = 'CONFIRMADA';
  SaleStatus_DESFEITA = 'DESFEITA';
  SaleStatus_NEGADA = 'NEGADA';
  SaleStatus_ESTORNADA = 'ESTORNADA';

  { PaymentInstrument: Instrumento usado na tentativa de pagamento. }
  PaymentInstrument_CARD = 'CARD';
  PaymentInstrument_PIX = 'PIX';
  PaymentInstrument_BOLETO = 'BOLETO';

  { TypeOfSale: Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento). }
  TypeOfSale_POS = 'POS';
  TypeOfSale_LINK = 'LINK';

  { Brand: Bandeira do cartao. }
  Brand_VISA = 'VISA';
  Brand_MASTERCARD = 'MASTERCARD';
  Brand_MAESTRO = 'MAESTRO';
  Brand_ELO_CREDITO = 'ELO CREDITO';
  Brand_VISA_ELECTRON = 'VISA ELECTRON';
  Brand_ELO_DEBITO = 'ELO D'#201'BITO';
  Brand_AMEX = 'AMEX';
  Brand_HIPERCARD = 'HIPERCARD';

  { TypeOut: Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos). }
  TypeOut_PRICE = 'PRICE';
  TypeOut_CENTS = 'CENTS';

  { TypeAllocated: Alvo da associacao de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda). }
  TypeAllocated_PAYMENTS = 'PAYMENTS';
  TypeAllocated_SALES = 'SALES';

  { CreditCardChargeRequestPaymentPaymentMethod: }
  CreditCardChargeRequestPaymentPaymentMethod_CREDIT_CARD = 'CREDIT_CARD';

  { CreditCardChargeRequestPaymentFeePayer: Opcional. Quem paga a taxa do cartao nesta cobranca: `CUSTOMER` (repassa: o cartao e cobrado com a taxa por cima e o estabelecimento recebe o valor do servico) ou `ESTABLISHMENT` (absorve: o cartao e cobrado no valor do servico e o estabelecimento recebe descontada a taxa). Com o campo, `paymentLink.valueBrute` e o valor do servico. **Sem o campo**, vale o calculo de sempre: `valueBrute` e o valor cobrado no cartao, a cobranca nasce com `valueBrute` menos a taxa da parcela e o pagador paga a taxa. }
  CreditCardChargeRequestPaymentFeePayer_CUSTOMER = 'CUSTOMER';
  CreditCardChargeRequestPaymentFeePayer_ESTABLISHMENT = 'ESTABLISHMENT';

  { CreditCardChargeResultStatus: Status da cobranca. }
  CreditCardChargeResultStatus_PENDENTE = 'PENDENTE';
  CreditCardChargeResultStatus_PROCESSANDO = 'PROCESSANDO';
  CreditCardChargeResultStatus_PAGO = 'PAGO';
  CreditCardChargeResultStatus_CANCELADO = 'CANCELADO';
  CreditCardChargeResultStatus_ESTORNADO = 'ESTORNADO';

  { CreditCardChargeResultFeePayer: So quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobranca. }
  CreditCardChargeResultFeePayer_CUSTOMER = 'CUSTOMER';
  CreditCardChargeResultFeePayer_ESTABLISHMENT = 'ESTABLISHMENT';

  { FeeSimulationRequestFeePayer: Opcional. Quem paga a taxa do cartao de credito na simulacao: `CUSTOMER` (repassa: `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount` igual ao valor). **Sem o campo**, a simulacao repassa, como sempre (o mesmo que `CUSTOMER`). }
  FeeSimulationRequestFeePayer_CUSTOMER = 'CUSTOMER';
  FeeSimulationRequestFeePayer_ESTABLISHMENT = 'ESTABLISHMENT';

  { ListPaymentLinksParamsOrderField: }
  ListPaymentLinksParamsOrderField_id = 'id';
  ListPaymentLinksParamsOrderField_valueLiquid = 'valueLiquid';
  ListPaymentLinksParamsOrderField_expirationDate = 'expirationDate';
  ListPaymentLinksParamsOrderField_createdAt = 'createdAt';

  { ListSalesParamsOrderField: }
  ListSalesParamsOrderField_id = 'id';
  ListSalesParamsOrderField_dateOfSale = 'dateOfSale';
  ListSalesParamsOrderField_dateOfReceivables = 'dateOfReceivables';
  ListSalesParamsOrderField_valueLiquid = 'valueLiquid';
  ListSalesParamsOrderField_valueBrute = 'valueBrute';
  ListSalesParamsOrderField_brand = 'brand';
  ListSalesParamsOrderField_installment = 'installment';
  ListSalesParamsOrderField_typeOfPayment = 'typeOfPayment';
  ListSalesParamsOrderField_typeOfSale = 'typeOfSale';
  ListSalesParamsOrderField_cardNumber = 'cardNumber';
  ListSalesParamsOrderField_cardHolder = 'cardHolder';
  ListSalesParamsOrderField_status = 'status';

  { ListSalesParamsTypeOfPayment: }
  ListSalesParamsTypeOfPayment_Credito_a_Vista = 'Cr'#233'dito '#224' Vista';
  ListSalesParamsTypeOfPayment_Debito = 'D'#233'bito';
  ListSalesParamsTypeOfPayment_Credito_Parcelado = 'Cr'#233'dito Parcelado';
  ListSalesParamsTypeOfPayment_Cancelamento = 'Cancelamento';
  ListSalesParamsTypeOfPayment_PIX = 'PIX';

type
  /// <summary>Envelope de erro padrao da API ParceleCart.</summary>
  TApiError = record
    /// <summary>Lista de mensagens que descrevem o erro.</summary>
    message: TParceleCartStringArray;
    /// <summary>True quando statusCode tem valor (veio na resposta ou deve ser enviado).</summary>
    HasStatusCode: Boolean;
    /// <summary>Codigo HTTP do erro.</summary>
    statusCode: Integer;
    /// <summary>Rota interna que gerou o erro.</summary>
    path: string;
  end;

  /// <summary>Objeto MessageResponse da API.</summary>
  TMessageResponse = record
    /// <summary>Mensagem amigavel de retorno.</summary>
    message: string;
  end;

  /// <summary>Metadados de paginacao (formato relay).</summary>
  TPageInfo = record
    /// <summary>True quando totalPages tem valor (veio na resposta ou deve ser enviado).</summary>
    HasTotalPages: Boolean;
    totalPages: Integer;
    /// <summary>True quando totalItems tem valor (veio na resposta ou deve ser enviado).</summary>
    HasTotalItems: Boolean;
    totalItems: Integer;
    /// <summary>True quando itemsPerPage tem valor (veio na resposta ou deve ser enviado).</summary>
    HasItemsPerPage: Boolean;
    itemsPerPage: Integer;
    /// <summary>True quando currentPage tem valor (veio na resposta ou deve ser enviado).</summary>
    HasCurrentPage: Boolean;
    currentPage: Integer;
    /// <summary>True quando hasPreviousPage tem valor (veio na resposta ou deve ser enviado).</summary>
    HasHasPreviousPage: Boolean;
    hasPreviousPage: Boolean;
    /// <summary>True quando hasNextPage tem valor (veio na resposta ou deve ser enviado).</summary>
    HasHasNextPage: Boolean;
    hasNextPage: Boolean;
  end;

  /// <summary>Pedido associado a uma cobranca ou venda.</summary>
  TOrderInput = record
    /// <summary>Codigos de identificacao do pedido. Obrigatorio.</summary>
    orderIds: TParceleCartStringArray;
    /// <summary>Tipo do pedido (livre).</summary>
    type_: string;
    /// <summary>Descricao do pedido.</summary>
    description: string;
  end;

  /// <summary>Lista de TOrderInput.</summary>
  TOrderInputArray = array of TOrderInput;

  /// <summary>Pedido associado a uma cobranca ou venda.</summary>
  TOrder = record
    /// <summary>Codigos de identificacao do pedido. Obrigatorio.</summary>
    orderIds: TParceleCartStringArray;
    /// <summary>Tipo do pedido (livre).</summary>
    type_: string;
    /// <summary>Descricao do pedido.</summary>
    description: string;
    /// <summary>Identificador interno do pedido.</summary>
    id: string;
  end;

  /// <summary>Lista de TOrder.</summary>
  TOrderArray = array of TOrder;

  /// <summary>Endereco do pagador. Se enviado, todos os campos sao obrigatorios.</summary>
  TAddress = record
    /// <summary>CEP (apenas numeros).</summary>
    postalCode: string;
    /// <summary>Logradouro.</summary>
    street: string;
    /// <summary>Numero.</summary>
    number: string;
    /// <summary>Complemento.</summary>
    complement: string;
    /// <summary>Bairro.</summary>
    neighborhood: string;
    /// <summary>Cidade.</summary>
    city: string;
    /// <summary>UF.</summary>
    state: string;
  end;

  /// <summary>Dados do pagador.</summary>
  TCustomer = record
    /// <summary>Nome completo do pagador. Obrigatorio.</summary>
    name: string;
    /// <summary>E-mail do pagador. Obrigatorio.</summary>
    email: string;
    /// <summary>CPF ou CNPJ do pagador (apenas numeros). Obrigatorio.</summary>
    document: string;
    /// <summary>IP de origem da requisicao.</summary>
    ip: string;
    /// <summary>Endereco do pagador. Se enviado, todos os campos sao obrigatorios.</summary>
    address: TAddress;
  end;

  /// <summary>Dados do cartao de credito.</summary>
  TCardInfo = record
    /// <summary>Numero do cartao (apenas numeros). Obrigatorio.</summary>
    number: string;
    /// <summary>Nome impresso no cartao. Obrigatorio.</summary>
    holderName: string;
    /// <summary>Mes de validade (MM). Obrigatorio.</summary>
    month: Integer;
    /// <summary>Ano de validade (AAAA). Obrigatorio.</summary>
    year: Integer;
    /// <summary>Codigo de seguranca. Obrigatorio.</summary>
    cvv: string;
  end;

  /// <summary>Objeto EmailNotificationEmail da API.</summary>
  TEmailNotificationEmail = record
    /// <summary>Destinatarios.</summary>
    to_: TParceleCartStringArray;
    /// <summary>Copias.</summary>
    cc: TParceleCartStringArray;
  end;

  /// <summary>Notificacao por e-mail do link de pagamento.</summary>
  TEmailNotification = record
    email: TEmailNotificationEmail;
  end;

  /// <summary>Objeto QrCode da API.</summary>
  TQrCode = record
    /// <summary>Imagem do QR Code em base64 apontando para a URL do checkout.</summary>
    paymentUrl: string;
  end;

  /// <summary>Objeto AuthLoginRequest da API.</summary>
  TAuthLoginRequest = record
    /// <summary>ID de identificacao do estabelecimento, gerado no Portal de Vendas. Obrigatorio.</summary>
    clientId: string;
    /// <summary>Chave secreta de identificacao do estabelecimento, gerada no Portal de Vendas. Obrigatorio.</summary>
    clientSecret: string;
  end;

  /// <summary>Objeto AuthLoginResponse da API.</summary>
  TAuthLoginResponse = record
    /// <summary>Token de acesso JWT. Validade de 240 minutos.</summary>
    token: string;
  end;

  /// <summary>Objeto RefreshTokenRequest da API.</summary>
  TRefreshTokenRequest = record
    /// <summary>Token de acesso atual. Obrigatorio.</summary>
    token: string;
  end;

  /// <summary>Objeto RefreshTokenResponse da API.</summary>
  TRefreshTokenResponse = record
    /// <summary>Token de acesso (novo, ou o mesmo se ainda estiver valido).</summary>
    newToken: string;
    /// <summary>Mensagem amigavel de retorno.</summary>
    message: string;
    /// <summary>True quando isValidRequest tem valor (veio na resposta ou deve ser enviado).</summary>
    HasIsValidRequest: Boolean;
    /// <summary>Indica se a requisicao foi valida.</summary>
    isValidRequest: Boolean;
  end;

  /// <summary>Objeto PaymentLinkRequest da API.</summary>
  TPaymentLinkRequest = record
    /// <summary>Valor liquido da cobranca, em centavos. Obrigatorio.</summary>
    valueLiquid: Currency;
    /// <summary>Data de expiracao do link, no formato `AAAA-MM-DD`. Obrigatorio.</summary>
    expirationDate: string;
    /// <summary>Pedidos associados a cobranca. Obrigatorio.</summary>
    orders: TOrderInputArray;
    /// <summary>Metodos de pagamento liberados no checkout. Se omitido, todos os metodos habilitados para o estabelecimento ficam disponiveis. Valores em LinkMethod_*.</summary>
    availableLinkMethods: TParceleCartStringArray;
    /// <summary>URL para redirecionamento do cliente apos o pagamento.</summary>
    urlRedirect: string;
    /// <summary>Notificacao por e-mail do link de pagamento.</summary>
    notifications: TEmailNotification;
    /// <summary>Informacao extra enviada na notificacao ao cliente.</summary>
    additionalInfo: string;
  end;

  /// <summary>Link de pagamento criado.</summary>
  TPaymentLink = record
    /// <summary>Identificador do link de pagamento.</summary>
    id: string;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido da cobranca, em reais.</summary>
    valueLiquid: Currency;
    /// <summary>Data de expiracao do link (`AAAA-MM-DD`).</summary>
    expirationDate: string;
    /// <summary>URL publica do checkout.</summary>
    paymentUrl: string;
    /// <summary>Metodos liberados, separados por virgula (ex.: `CARD,PIX_QR_CODE,BOLETO`).</summary>
    availableLinkMethods: string;
    /// <summary>Status do link de pagamento. Valores em PaymentLinkStatus_*.</summary>
    status: string;
    /// <summary>URL de redirecionamento pos-pagamento. Pode vir nulo (fica vazio).</summary>
    urlRedirect: string;
    qrCode: TQrCode;
  end;

  /// <summary>Objeto PaymentLinkPaymentAttempt da API.</summary>
  TPaymentLinkPaymentAttempt = record
    /// <summary>Identificador da venda gerada, quando o status e `PAGO`. Pode vir nulo (fica vazio).</summary>
    id_sale: string;
    /// <summary>Instrumento usado na tentativa de pagamento. Valores em PaymentInstrument_*.</summary>
    type_: string;
    /// <summary>Status da tentativa de pagamento.</summary>
    status: string;
    /// <summary>Data e hora da tentativa.</summary>
    createdAt: string;
  end;

  /// <summary>Lista de TPaymentLinkPaymentAttempt.</summary>
  TPaymentLinkPaymentAttemptArray = array of TPaymentLinkPaymentAttempt;

  /// <summary>Detalhes de um link de pagamento.</summary>
  TPaymentLinkDetail = record
    id: string;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido, em reais.</summary>
    valueLiquid: Currency;
    expirationDate: string;
    /// <summary>Data do pagamento, quando pago. Pode vir nulo (fica vazio).</summary>
    paymentDate: string;
    paymentUrl: string;
    availableLinkMethods: string;
    /// <summary>Status do link de pagamento. Valores em PaymentLinkStatus_*.</summary>
    status: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    pixRedirectUrl: string;
    orders: TOrderInputArray;
    payments: TPaymentLinkPaymentAttemptArray;
  end;

  /// <summary>Objeto PaymentLinkListNodePayment da API.</summary>
  TPaymentLinkListNodePayment = record
    /// <summary>`CARD` ou `PIX`.</summary>
    type_: string;
    status: string;
    createdAt: string;
  end;

  /// <summary>Lista de TPaymentLinkListNodePayment.</summary>
  TPaymentLinkListNodePaymentArray = array of TPaymentLinkListNodePayment;

  /// <summary>Objeto PaymentLinkListNode da API.</summary>
  TPaymentLinkListNode = record
    id: string;
    orders: TOrderInputArray;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido, em reais.</summary>
    valueLiquid: Currency;
    expirationDate: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    paymentDate: string;
    paymentUrl: string;
    availableLinkMethods: string;
    /// <summary>Status do link de pagamento. Valores em PaymentLinkStatus_*.</summary>
    status: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    pixRedirectUrl: string;
    payments: TPaymentLinkListNodePaymentArray;
    /// <summary>Data e hora no fuso de Sao Paulo (`AAAA-MM-DD HH:mm:ss`).</summary>
    dateTimePtBr: string;
    createdAt: string;
    updatedAt: string;
  end;

  /// <summary>Objeto PaymentLinkListResponseEdge da API.</summary>
  TPaymentLinkListResponseEdge = record
    cursor: string;
    node: TPaymentLinkListNode;
  end;

  /// <summary>Lista de TPaymentLinkListResponseEdge.</summary>
  TPaymentLinkListResponseEdgeArray = array of TPaymentLinkListResponseEdge;

  /// <summary>Objeto PaymentLinkListResponse da API.</summary>
  TPaymentLinkListResponse = record
    /// <summary>Metadados de paginacao (formato relay).</summary>
    pageInfo: TPageInfo;
    edges: TPaymentLinkListResponseEdgeArray;
  end;

  /// <summary>Objeto ReceiptPdfContentItem da API.</summary>
  TReceiptPdfContentItem = record
    /// <summary>Rotulo do campo.</summary>
    key: string;
    /// <summary>Valor do campo.</summary>
    value: string;
    /// <summary>True quando isLarge tem valor (veio na resposta ou deve ser enviado).</summary>
    HasIsLarge: Boolean;
    /// <summary>Indica se o campo deve receber destaque visual.</summary>
    isLarge: Boolean;
  end;

  /// <summary>Lista de TReceiptPdfContentItem.</summary>
  TReceiptPdfContentItemArray = array of TReceiptPdfContentItem;

  /// <summary>Objeto ReceiptPdfDataHeader da API.</summary>
  TReceiptPdfDataHeader = record
    /// <summary>Logo do estabelecimento em base64.</summary>
    imageBase64: string;
    title: string;
    description: string;
  end;

  /// <summary>Objeto ReceiptPdfDataBodyItem da API.</summary>
  TReceiptPdfDataBodyItem = record
    title: string;
    content: TReceiptPdfContentItemArray;
  end;

  /// <summary>Lista de TReceiptPdfDataBodyItem.</summary>
  TReceiptPdfDataBodyItemArray = array of TReceiptPdfDataBodyItem;

  /// <summary>Objeto ReceiptPdfData da API.</summary>
  TReceiptPdfData = record
    header: TReceiptPdfDataHeader;
    body: TReceiptPdfDataBodyItemArray;
  end;

  /// <summary>Objeto ReceiptPdf da API.</summary>
  TReceiptPdf = record
    /// <summary>URL temporaria para download do PDF do comprovante. Pode vir nulo (fica vazio).</summary>
    urlPdf: string;
    data: TReceiptPdfData;
  end;

  /// <summary>Objeto BoletoPixRequestPayment da API.</summary>
  TBoletoPixRequestPayment = record
    /// <summary>Data de vencimento do boleto (`AAAA-MM-DD`). E ajustada para ate dois dias uteis antes da expiracao do link. Obrigatorio.</summary>
    dueDate: string;
    /// <summary>Valor liquido da cobranca, em centavos. Minimo de R$ 5,00 para boleto. Obrigatorio.</summary>
    valueLiquid: Integer;
    orders: TOrderInputArray;
    /// <summary>Renderiza o Pix QR Code no PDF do boleto (Bolepix). Obrigatorio. Padrao da API: true (NewXxx ja preenche).</summary>
    showPixOnPDF: Boolean;
    /// <summary>Gera o PDF do boleto em URL dinamica. Obrigatorio. Padrao da API: true (NewXxx ja preenche).</summary>
    showDocument: Boolean;
    /// <summary>Retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64. Obrigatorio. Padrao da API: true (NewXxx ja preenche).</summary>
    showImagesBase64: Boolean;
  end;

  /// <summary>Objeto BoletoPixRequest da API.</summary>
  TBoletoPixRequest = record
    /// <summary>Dados do pagador. Obrigatorio.</summary>
    customer: TCustomer;
    /// <summary>Obrigatorio.</summary>
    payment: TBoletoPixRequestPayment;
  end;

  /// <summary>Objeto BolepixResultPaymentLinkChargeDocument da API.</summary>
  TBolepixResultPaymentLinkChargeDocument = record
    urlPdf: string;
    urlImage: string;
  end;

  /// <summary>Objeto BolepixResultPaymentLinkImageBase64QrCode da API.</summary>
  TBolepixResultPaymentLinkImageBase64QrCode = record
    /// <summary>QR Code Pix em base64.</summary>
    pix: string;
    /// <summary>QR Code do link de pagamento em base64.</summary>
    paymentLink: string;
  end;

  /// <summary>Objeto BolepixResultPaymentLinkImageBase64 da API.</summary>
  TBolepixResultPaymentLinkImageBase64 = record
    /// <summary>Imagem do boleto em base64.</summary>
    boleto: string;
    qrCode: TBolepixResultPaymentLinkImageBase64QrCode;
  end;

  /// <summary>Objeto BolepixResultPaymentLink da API.</summary>
  TBolepixResultPaymentLink = record
    idPayment: string;
    paymentLinkId: string;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido, em reais.</summary>
    valueLiquid: Currency;
    expirationDate: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    paymentDate: string;
    paymentUrl: string;
    chargeDocument: TBolepixResultPaymentLinkChargeDocument;
    imageBase64: TBolepixResultPaymentLinkImageBase64;
    orders: TOrderArray;
    dateTimePtBr: string;
    status: string;
  end;

  /// <summary>Objeto BolepixResultPaymentDebtor da API.</summary>
  TBolepixResultPaymentDebtor = record
    postalCode: string;
    name: string;
    document: string;
    publicArea: string;
    number: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    complement: string;
    neighborhood: string;
    city: string;
    state: string;
  end;

  /// <summary>Objeto BolepixResultPaymentReceiver da API.</summary>
  TBolepixResultPaymentReceiver = record
    account: string;
    document: string;
    name: string;
    postalCode: string;
    publicArea: string;
    city: string;
    state: string;
  end;

  /// <summary>Objeto BolepixResultPaymentPix da API.</summary>
  TBolepixResultPaymentPix = record
    transactionId: string;
    transactionIdentification: string;
    status: string;
    key: string;
    /// <summary>Codigo Pix copia e cola.</summary>
    emv: string;
    /// <summary>True quando amount tem valor (veio na resposta ou deve ser enviado).</summary>
    HasAmount: Boolean;
    amount: Currency;
  end;

  /// <summary>Objeto BolepixResultPaymentBoleto da API.</summary>
  TBolepixResultPaymentBoleto = record
    transactionId: string;
    status: string;
    bankEmissor: string;
    /// <summary>Linha digitavel.</summary>
    bankLine: string;
    bankNumber: string;
    bankAgency: string;
    bankAccount: string;
    /// <summary>Codigo de barras.</summary>
    barCode: string;
    bankAssignor: string;
    /// <summary>True quando amount tem valor (veio na resposta ou deve ser enviado).</summary>
    HasAmount: Boolean;
    amount: Currency;
    boletoInstructions: TParceleCartStringArray;
  end;

  /// <summary>Objeto BolepixResultPayment da API.</summary>
  TBolepixResultPayment = record
    debtor: TBolepixResultPaymentDebtor;
    receiver: TBolepixResultPaymentReceiver;
    pix: TBolepixResultPaymentPix;
    boleto: TBolepixResultPaymentBoleto;
  end;

  /// <summary>Objeto BolepixResult da API.</summary>
  TBolepixResult = record
    paymentLink: TBolepixResultPaymentLink;
    payment: TBolepixResultPayment;
    status: string;
    message: string;
    errors: TParceleCartStringArray;
  end;

  /// <summary>Objeto PixQrCodeRequestPaymentLink da API.</summary>
  TPixQrCodeRequestPaymentLink = record
    /// <summary>Data de expiracao (`AAAA-MM-DD`). Obrigatorio.</summary>
    expirationDate: string;
    /// <summary>Valor liquido da cobranca, em centavos. Obrigatorio.</summary>
    valueLiquid: Integer;
    orders: TOrderInputArray;
  end;

  /// <summary>Objeto PixQrCodeRequest da API.</summary>
  TPixQrCodeRequest = record
    /// <summary>Obrigatorio.</summary>
    paymentLink: TPixQrCodeRequestPaymentLink;
  end;

  /// <summary>Objeto PixQrCodeResultPixQrCodeQrcode da API.</summary>
  TPixQrCodeResultPixQrCodeQrcode = record
    /// <summary>Imagem do QR Code em base64.</summary>
    base64: string;
  end;

  /// <summary>Objeto PixQrCodeResultPixQrCode da API.</summary>
  TPixQrCodeResultPixQrCode = record
    /// <summary>Codigo Pix copia e cola.</summary>
    emv: string;
    qrcode: TPixQrCodeResultPixQrCodeQrcode;
  end;

  /// <summary>Objeto PixQrCodeResult da API.</summary>
  TPixQrCodeResult = record
    status: string;
    message: string;
    errors: TParceleCartStringArray;
    idPaymentLink: string;
    pixQrCode: TPixQrCodeResultPixQrCode;
  end;

  /// <summary>Objeto CreditCardChargeRequestPayment da API.</summary>
  TCreditCardChargeRequestPayment = record
    /// <summary>Valores em CreditCardChargeRequestPaymentPaymentMethod_*. Obrigatorio. Padrao da API: CREDIT_CARD (NewXxx ja preenche).</summary>
    paymentMethod: string;
    /// <summary>Numero de parcelas. Obrigatorio. Padrao da API: 18 (o SDK nao preenche).</summary>
    installment: Integer;
    /// <summary>Opcional. Quem paga a taxa do cartao nesta cobranca: `CUSTOMER` (repassa: o cartao e cobrado com a taxa por cima e o estabelecimento recebe o valor do servico) ou `ESTABLISHMENT` (absorve: o cartao e cobrado no valor do servico e o estabelecimento recebe descontada a taxa). Com o campo, `paymentLink.valueBrute` e o valor do servico. **Sem o campo**, vale o calculo de sempre: `valueBrute` e o valor cobrado no cartao, a cobranca nasce com `valueBrute` menos a taxa da parcela e o pagador paga a taxa. Valores em CreditCardChargeRequestPaymentFeePayer_*.</summary>
    feePayer: string;
  end;

  /// <summary>Objeto CreditCardChargeRequestPaymentLink da API.</summary>
  TCreditCardChargeRequestPaymentLink = record
    /// <summary>Valor bruto da cobranca, em centavos. Obrigatorio.</summary>
    valueBrute: Integer;
    /// <summary>Obrigatorio.</summary>
    orders: TOrderInputArray;
    /// <summary>Data de expiracao (`AAAA-MM-DD`). Obrigatorio.</summary>
    expirationDate: string;
  end;

  /// <summary>Objeto CreditCardChargeRequest da API.</summary>
  TCreditCardChargeRequest = record
    /// <summary>Dados do pagador. Obrigatorio.</summary>
    customer: TCustomer;
    /// <summary>Obrigatorio.</summary>
    payment: TCreditCardChargeRequestPayment;
    /// <summary>Dados do cartao de credito. Obrigatorio.</summary>
    cardInfo: TCardInfo;
    /// <summary>Obrigatorio.</summary>
    paymentLink: TCreditCardChargeRequestPaymentLink;
  end;

  /// <summary>Objeto CreditCardChargeResult da API.</summary>
  TCreditCardChargeResult = record
    idPaymentLink: string;
    /// <summary>Status da cobranca. Valores em CreditCardChargeResultStatus_*.</summary>
    status: string;
    /// <summary>Mensagem amigavel de status.</summary>
    message: string;
    /// <summary>So quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobranca. Valores em CreditCardChargeResultFeePayer_*.</summary>
    feePayer: string;
  end;

  /// <summary>Objeto OrderUpsertRequest da API.</summary>
  TOrderUpsertRequest = record
    /// <summary>Identificador da venda ou do link de pagamento. Obrigatorio.</summary>
    idTypeAllocated: string;
    /// <summary>Alvo da associacao de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda). Valores em TypeAllocated_*. Obrigatorio.</summary>
    typeAllocated: string;
    orders: TOrderInputArray;
  end;

  /// <summary>Objeto SaleListNode da API.</summary>
  TSaleListNode = record
    id: string;
    /// <summary>Data da venda. Pode vir `null` em vendas antigas sem data registrada. Pode vir nulo (fica vazio).</summary>
    dateOfSale: string;
    /// <summary>Pode vir nulo (fica vazio).</summary>
    dateOfReceivables: string;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido, em reais.</summary>
    valueLiquid: Currency;
    /// <summary>True quando valueBrute tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueBrute: Boolean;
    /// <summary>Valor bruto, em reais.</summary>
    valueBrute: Currency;
    brand: string;
    /// <summary>True quando installment tem valor (veio na resposta ou deve ser enviado).</summary>
    HasInstallment: Boolean;
    installment: Integer;
    typeOfPayment: string;
    /// <summary>Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento). Valores em TypeOfSale_*.</summary>
    typeOfSale: string;
    /// <summary>Numero do cartao mascarado.</summary>
    cardNumber: string;
    cardHolder: string;
    /// <summary>Status da venda. Valores em SaleStatus_*.</summary>
    status: string;
    orders: TOrderInputArray;
    createdAt: string;
  end;

  /// <summary>Objeto SaleListResponseEdge da API.</summary>
  TSaleListResponseEdge = record
    cursor: string;
    node: TSaleListNode;
  end;

  /// <summary>Lista de TSaleListResponseEdge.</summary>
  TSaleListResponseEdgeArray = array of TSaleListResponseEdge;

  /// <summary>Objeto SaleListResponse da API.</summary>
  TSaleListResponse = record
    /// <summary>Metadados de paginacao (formato relay).</summary>
    pageInfo: TPageInfo;
    edges: TSaleListResponseEdgeArray;
  end;

  /// <summary>Objeto SaleDetail da API.</summary>
  TSaleDetail = record
    id: string;
    /// <summary>Data da venda. Pode vir `null` em vendas antigas sem data registrada. Pode vir nulo (fica vazio).</summary>
    dateOfSale: string;
    /// <summary>True quando valueLiquid tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueLiquid: Boolean;
    /// <summary>Valor liquido, em reais.</summary>
    valueLiquid: Currency;
    /// <summary>True quando valueBrute tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValueBrute: Boolean;
    /// <summary>Valor bruto, em reais.</summary>
    valueBrute: Currency;
    /// <summary>Status da venda. Valores em SaleStatus_*.</summary>
    status: string;
    typeOfPayment: string;
    /// <summary>True quando installment tem valor (veio na resposta ou deve ser enviado).</summary>
    HasInstallment: Boolean;
    installment: Integer;
    /// <summary>Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento). Valores em TypeOfSale_*.</summary>
    typeOfSale: string;
    /// <summary>Taxa da transacao.</summary>
    fee_tr: string;
    /// <summary>Numero do cartao mascarado.</summary>
    cardNumber: string;
    cardHolder: string;
    brand: string;
    establishmentName: string;
    /// <summary>Comprovante da via do cliente.</summary>
    clientReceipt: string;
    /// <summary>Comprovante da via do estabelecimento.</summary>
    merchantReceipt: string;
    debtorName: string;
    debtorTaxId: string;
    debtorBankName: string;
    /// <summary>Identificador end-to-end da transacao Pix. Pode vir nulo (fica vazio).</summary>
    endToEnd: string;
    orders: TOrderInputArray;
  end;

  /// <summary>Objeto ReceivableDailyCardReceivable da API.</summary>
  TReceivableDailyCardReceivable = record
    /// <summary>Valor de credito a receber, formatado em reais.</summary>
    creditValue: string;
    /// <summary>Valor de debito a receber, formatado em reais.</summary>
    debitValue: string;
    brand: string;
  end;

  /// <summary>Lista de TReceivableDailyCardReceivable.</summary>
  TReceivableDailyCardReceivableArray = array of TReceivableDailyCardReceivable;

  /// <summary>Objeto ReceivableDaily da API.</summary>
  TReceivableDaily = record
    cardReceivables: TReceivableDailyCardReceivableArray;
    /// <summary>Total de Pix a receber, formatado em reais.</summary>
    pixReceivables: string;
  end;

  /// <summary>Item de ReceivableMonthly: Um item por dia do mes.</summary>
  TReceivableMonthlyItem = record
    /// <summary>Data do dia.</summary>
    day: string;
    /// <summary>Valor a receber no dia, formatado em reais.</summary>
    value: string;
  end;

  /// <summary>Lista de TReceivableMonthlyItem.</summary>
  TReceivableMonthly = array of TReceivableMonthlyItem;

  /// <summary>Objeto FeeSimulationRequest da API.</summary>
  TFeeSimulationRequest = record
    /// <summary>True quando value tem valor (veio na resposta ou deve ser enviado).</summary>
    HasValue: Boolean;
    /// <summary>Valor a simular, em centavos.</summary>
    value: Integer;
    /// <summary>Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos). Valores em TypeOut_*. Obrigatorio.</summary>
    typeOut: string;
    /// <summary>Opcional. Quem paga a taxa do cartao de credito na simulacao: `CUSTOMER` (repassa: `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount` igual ao valor). **Sem o campo**, a simulacao repassa, como sempre (o mesmo que `CUSTOMER`). Valores em FeeSimulationRequestFeePayer_*.</summary>
    feePayer: string;
  end;

  /// <summary>Objeto FeeSimulationCondition da API.</summary>
  TFeeSimulationCondition = record
    /// <summary>True quando installment_amount tem valor (veio na resposta ou deve ser enviado).</summary>
    HasInstallment_amount: Boolean;
    /// <summary>Valor de cada parcela.</summary>
    installment_amount: Currency;
    /// <summary>True quando original_amount tem valor (veio na resposta ou deve ser enviado).</summary>
    HasOriginal_amount: Boolean;
    /// <summary>Valor original informado.</summary>
    original_amount: Currency;
    /// <summary>True quando installment tem valor (veio na resposta ou deve ser enviado).</summary>
    HasInstallment: Boolean;
    /// <summary>Numero de parcelas da condicao.</summary>
    installment: Integer;
    /// <summary>True quando total_amount tem valor (veio na resposta ou deve ser enviado).</summary>
    HasTotal_amount: Boolean;
    /// <summary>Valor total da transacao com taxas.</summary>
    total_amount: Currency;
    /// <summary>True quando total_effective_cost tem valor (veio na resposta ou deve ser enviado).</summary>
    HasTotal_effective_cost: Boolean;
    /// <summary>Custo Efetivo Total (CET) da condicao.</summary>
    total_effective_cost: Currency;
  end;

  /// <summary>Lista de TFeeSimulationCondition.</summary>
  TFeeSimulationConditionArray = array of TFeeSimulationCondition;

  /// <summary>Objeto FeeSimulationResult da API.</summary>
  TFeeSimulationResult = record
    /// <summary>Condicoes de credito, de 1 ate o maximo de parcelas permitido.</summary>
    CREDIT_CARD: TFeeSimulationConditionArray;
    DEBIT: TFeeSimulationCondition;
    PIX: TFeeSimulationCondition;
  end;

  /// <summary>Filtros de PaymentLinks.List (mesmos nomes da documentacao).</summary>
  TListPaymentLinksParams = record
    /// <summary>Orientacao da ordenacao. Valores em OrderOrientation_*.</summary>
    orderOrientation: string;
    /// <summary>Campo de ordenacao. Valores em ListPaymentLinksParamsOrderField_*. Padrao da API: createdAt (o SDK nao preenche).</summary>
    orderField: string;
    /// <summary>True quando page deve ir na consulta.</summary>
    HasPage: Boolean;
    /// <summary>Numero da pagina. Padrao da API: 1 (o SDK nao preenche).</summary>
    page: Integer;
    /// <summary>True quando limit deve ir na consulta.</summary>
    HasLimit: Boolean;
    /// <summary>Registros por pagina. Padrao da API: 10 (o SDK nao preenche).</summary>
    limit: Integer;
    /// <summary>Qual data usar no filtro do periodo: vencimento, criacao, ultima atualizacao ou pagamento. Valores em DateType_*. Obrigatorio.</summary>
    dateType: string;
    /// <summary>Data inicial do periodo, no formato `AAAA-MM-DD`. Obrigatorio.</summary>
    startDate: string;
    /// <summary>Data final do periodo, no formato `AAAA-MM-DD`. Obrigatorio.</summary>
    endDate: string;
    /// <summary>Hora inicial do periodo, no formato `HH:mm:ss`. Obrigatorio.</summary>
    startTime: string;
    /// <summary>Hora final do periodo, no formato `HH:mm:ss`. Obrigatorio.</summary>
    endTime: string;
    /// <summary>Filtra por numero de pedido (`orderIds`).</summary>
    order: string;
    /// <summary>Filtra por status do link. Valores em PaymentLinkStatus_*.</summary>
    status: string;
  end;

  /// <summary>Filtros de Sales.List (mesmos nomes da documentacao).</summary>
  TListSalesParams = record
    /// <summary>Orientacao da ordenacao. Valores em OrderOrientation_*.</summary>
    orderOrientation: string;
    /// <summary>Campo de ordenacao. Valores em ListSalesParamsOrderField_*.</summary>
    orderField: string;
    /// <summary>True quando page deve ir na consulta.</summary>
    HasPage: Boolean;
    /// <summary>Numero da pagina. Padrao da API: 1 (o SDK nao preenche).</summary>
    page: Integer;
    /// <summary>True quando limit deve ir na consulta.</summary>
    HasLimit: Boolean;
    /// <summary>Registros por pagina. Padrao da API: 20 (o SDK nao preenche).</summary>
    limit: Integer;
    /// <summary>Data inicial do periodo, no formato `AAAA-MM-DD`. Obrigatorio.</summary>
    startDate: string;
    /// <summary>Data final do periodo, no formato `AAAA-MM-DD`. Obrigatorio.</summary>
    endDate: string;
    /// <summary>Hora inicial do periodo, no formato `HH:mm:ss`. Obrigatorio.</summary>
    startTime: string;
    /// <summary>Hora final do periodo, no formato `HH:mm:ss`. Obrigatorio.</summary>
    endTime: string;
    /// <summary>Filtra por status da venda. Valores em SaleStatus_*.</summary>
    status: string;
    /// <summary>Filtra por numero de pedido.</summary>
    order: string;
    /// <summary>Tipo de pagamento. Valores em ListSalesParamsTypeOfPayment_*.</summary>
    typeOfPayment: string;
    /// <summary>Canal da venda. Valores em TypeOfSale_*.</summary>
    typeOfSale: string;
    /// <summary>True quando installment deve ir na consulta.</summary>
    HasInstallment: Boolean;
    /// <summary>Numero de parcelas.</summary>
    installment: Integer;
    /// <summary>Valor liquido minimo, em centavos.</summary>
    minValueLiquid: string;
    /// <summary>Valor liquido maximo, em centavos.</summary>
    maxValueLiquid: string;
    /// <summary>Valor bruto minimo, em centavos.</summary>
    minValueBrute: string;
    /// <summary>Valor bruto maximo, em centavos.</summary>
    maxValueBrute: string;
    /// <summary>Bandeira do cartao. Valores em Brand_*.</summary>
    brand: string;
  end;

{ TApiError }

function NewApiError: TApiError;
function ApiErrorToJson(const AValue: TApiError): TParceleCartJson;
function JsonToApiError(AJson: TParceleCartJson): TApiError;

{ TMessageResponse }

function NewMessageResponse: TMessageResponse;
function MessageResponseToJson(const AValue: TMessageResponse): TParceleCartJson;
function JsonToMessageResponse(AJson: TParceleCartJson): TMessageResponse;

{ TPageInfo }

function NewPageInfo: TPageInfo;
function PageInfoToJson(const AValue: TPageInfo): TParceleCartJson;
function JsonToPageInfo(AJson: TParceleCartJson): TPageInfo;

{ TOrderInput }

function NewOrderInput: TOrderInput;
function OrderInputToJson(const AValue: TOrderInput): TParceleCartJson;
function JsonToOrderInput(AJson: TParceleCartJson): TOrderInput;

{ TOrder }

function NewOrder: TOrder;
function OrderToJson(const AValue: TOrder): TParceleCartJson;
function JsonToOrder(AJson: TParceleCartJson): TOrder;

{ TAddress }

function NewAddress: TAddress;
function AddressToJson(const AValue: TAddress): TParceleCartJson;
function JsonToAddress(AJson: TParceleCartJson): TAddress;

{ TCustomer }

function NewCustomer: TCustomer;
function CustomerToJson(const AValue: TCustomer): TParceleCartJson;
function JsonToCustomer(AJson: TParceleCartJson): TCustomer;

{ TCardInfo }

function NewCardInfo: TCardInfo;
function CardInfoToJson(const AValue: TCardInfo): TParceleCartJson;
function JsonToCardInfo(AJson: TParceleCartJson): TCardInfo;

{ TEmailNotificationEmail }

function NewEmailNotificationEmail: TEmailNotificationEmail;
function EmailNotificationEmailToJson(const AValue: TEmailNotificationEmail): TParceleCartJson;
function JsonToEmailNotificationEmail(AJson: TParceleCartJson): TEmailNotificationEmail;

{ TEmailNotification }

function NewEmailNotification: TEmailNotification;
function EmailNotificationToJson(const AValue: TEmailNotification): TParceleCartJson;
function JsonToEmailNotification(AJson: TParceleCartJson): TEmailNotification;

{ TQrCode }

function NewQrCode: TQrCode;
function QrCodeToJson(const AValue: TQrCode): TParceleCartJson;
function JsonToQrCode(AJson: TParceleCartJson): TQrCode;

{ TAuthLoginRequest }

function NewAuthLoginRequest: TAuthLoginRequest;
function AuthLoginRequestToJson(const AValue: TAuthLoginRequest): TParceleCartJson;
function JsonToAuthLoginRequest(AJson: TParceleCartJson): TAuthLoginRequest;

{ TAuthLoginResponse }

function NewAuthLoginResponse: TAuthLoginResponse;
function AuthLoginResponseToJson(const AValue: TAuthLoginResponse): TParceleCartJson;
function JsonToAuthLoginResponse(AJson: TParceleCartJson): TAuthLoginResponse;

{ TRefreshTokenRequest }

function NewRefreshTokenRequest: TRefreshTokenRequest;
function RefreshTokenRequestToJson(const AValue: TRefreshTokenRequest): TParceleCartJson;
function JsonToRefreshTokenRequest(AJson: TParceleCartJson): TRefreshTokenRequest;

{ TRefreshTokenResponse }

function NewRefreshTokenResponse: TRefreshTokenResponse;
function RefreshTokenResponseToJson(const AValue: TRefreshTokenResponse): TParceleCartJson;
function JsonToRefreshTokenResponse(AJson: TParceleCartJson): TRefreshTokenResponse;

{ TPaymentLinkRequest }

function NewPaymentLinkRequest: TPaymentLinkRequest;
function PaymentLinkRequestToJson(const AValue: TPaymentLinkRequest): TParceleCartJson;
function JsonToPaymentLinkRequest(AJson: TParceleCartJson): TPaymentLinkRequest;

{ TPaymentLink }

function NewPaymentLink: TPaymentLink;
function PaymentLinkToJson(const AValue: TPaymentLink): TParceleCartJson;
function JsonToPaymentLink(AJson: TParceleCartJson): TPaymentLink;

{ TPaymentLinkPaymentAttempt }

function NewPaymentLinkPaymentAttempt: TPaymentLinkPaymentAttempt;
function PaymentLinkPaymentAttemptToJson(const AValue: TPaymentLinkPaymentAttempt): TParceleCartJson;
function JsonToPaymentLinkPaymentAttempt(AJson: TParceleCartJson): TPaymentLinkPaymentAttempt;

{ TPaymentLinkDetail }

function NewPaymentLinkDetail: TPaymentLinkDetail;
function PaymentLinkDetailToJson(const AValue: TPaymentLinkDetail): TParceleCartJson;
function JsonToPaymentLinkDetail(AJson: TParceleCartJson): TPaymentLinkDetail;

{ TPaymentLinkListNodePayment }

function NewPaymentLinkListNodePayment: TPaymentLinkListNodePayment;
function PaymentLinkListNodePaymentToJson(const AValue: TPaymentLinkListNodePayment): TParceleCartJson;
function JsonToPaymentLinkListNodePayment(AJson: TParceleCartJson): TPaymentLinkListNodePayment;

{ TPaymentLinkListNode }

function NewPaymentLinkListNode: TPaymentLinkListNode;
function PaymentLinkListNodeToJson(const AValue: TPaymentLinkListNode): TParceleCartJson;
function JsonToPaymentLinkListNode(AJson: TParceleCartJson): TPaymentLinkListNode;

{ TPaymentLinkListResponseEdge }

function NewPaymentLinkListResponseEdge: TPaymentLinkListResponseEdge;
function PaymentLinkListResponseEdgeToJson(const AValue: TPaymentLinkListResponseEdge): TParceleCartJson;
function JsonToPaymentLinkListResponseEdge(AJson: TParceleCartJson): TPaymentLinkListResponseEdge;

{ TPaymentLinkListResponse }

function NewPaymentLinkListResponse: TPaymentLinkListResponse;
function PaymentLinkListResponseToJson(const AValue: TPaymentLinkListResponse): TParceleCartJson;
function JsonToPaymentLinkListResponse(AJson: TParceleCartJson): TPaymentLinkListResponse;

{ TReceiptPdfContentItem }

function NewReceiptPdfContentItem: TReceiptPdfContentItem;
function ReceiptPdfContentItemToJson(const AValue: TReceiptPdfContentItem): TParceleCartJson;
function JsonToReceiptPdfContentItem(AJson: TParceleCartJson): TReceiptPdfContentItem;

{ TReceiptPdfDataHeader }

function NewReceiptPdfDataHeader: TReceiptPdfDataHeader;
function ReceiptPdfDataHeaderToJson(const AValue: TReceiptPdfDataHeader): TParceleCartJson;
function JsonToReceiptPdfDataHeader(AJson: TParceleCartJson): TReceiptPdfDataHeader;

{ TReceiptPdfDataBodyItem }

function NewReceiptPdfDataBodyItem: TReceiptPdfDataBodyItem;
function ReceiptPdfDataBodyItemToJson(const AValue: TReceiptPdfDataBodyItem): TParceleCartJson;
function JsonToReceiptPdfDataBodyItem(AJson: TParceleCartJson): TReceiptPdfDataBodyItem;

{ TReceiptPdfData }

function NewReceiptPdfData: TReceiptPdfData;
function ReceiptPdfDataToJson(const AValue: TReceiptPdfData): TParceleCartJson;
function JsonToReceiptPdfData(AJson: TParceleCartJson): TReceiptPdfData;

{ TReceiptPdf }

function NewReceiptPdf: TReceiptPdf;
function ReceiptPdfToJson(const AValue: TReceiptPdf): TParceleCartJson;
function JsonToReceiptPdf(AJson: TParceleCartJson): TReceiptPdf;

{ TBoletoPixRequestPayment }

function NewBoletoPixRequestPayment: TBoletoPixRequestPayment;
function BoletoPixRequestPaymentToJson(const AValue: TBoletoPixRequestPayment): TParceleCartJson;
function JsonToBoletoPixRequestPayment(AJson: TParceleCartJson): TBoletoPixRequestPayment;

{ TBoletoPixRequest }

function NewBoletoPixRequest: TBoletoPixRequest;
function BoletoPixRequestToJson(const AValue: TBoletoPixRequest): TParceleCartJson;
function JsonToBoletoPixRequest(AJson: TParceleCartJson): TBoletoPixRequest;

{ TBolepixResultPaymentLinkChargeDocument }

function NewBolepixResultPaymentLinkChargeDocument: TBolepixResultPaymentLinkChargeDocument;
function BolepixResultPaymentLinkChargeDocumentToJson(const AValue: TBolepixResultPaymentLinkChargeDocument): TParceleCartJson;
function JsonToBolepixResultPaymentLinkChargeDocument(AJson: TParceleCartJson): TBolepixResultPaymentLinkChargeDocument;

{ TBolepixResultPaymentLinkImageBase64QrCode }

function NewBolepixResultPaymentLinkImageBase64QrCode: TBolepixResultPaymentLinkImageBase64QrCode;
function BolepixResultPaymentLinkImageBase64QrCodeToJson(const AValue: TBolepixResultPaymentLinkImageBase64QrCode): TParceleCartJson;
function JsonToBolepixResultPaymentLinkImageBase64QrCode(AJson: TParceleCartJson): TBolepixResultPaymentLinkImageBase64QrCode;

{ TBolepixResultPaymentLinkImageBase64 }

function NewBolepixResultPaymentLinkImageBase64: TBolepixResultPaymentLinkImageBase64;
function BolepixResultPaymentLinkImageBase64ToJson(const AValue: TBolepixResultPaymentLinkImageBase64): TParceleCartJson;
function JsonToBolepixResultPaymentLinkImageBase64(AJson: TParceleCartJson): TBolepixResultPaymentLinkImageBase64;

{ TBolepixResultPaymentLink }

function NewBolepixResultPaymentLink: TBolepixResultPaymentLink;
function BolepixResultPaymentLinkToJson(const AValue: TBolepixResultPaymentLink): TParceleCartJson;
function JsonToBolepixResultPaymentLink(AJson: TParceleCartJson): TBolepixResultPaymentLink;

{ TBolepixResultPaymentDebtor }

function NewBolepixResultPaymentDebtor: TBolepixResultPaymentDebtor;
function BolepixResultPaymentDebtorToJson(const AValue: TBolepixResultPaymentDebtor): TParceleCartJson;
function JsonToBolepixResultPaymentDebtor(AJson: TParceleCartJson): TBolepixResultPaymentDebtor;

{ TBolepixResultPaymentReceiver }

function NewBolepixResultPaymentReceiver: TBolepixResultPaymentReceiver;
function BolepixResultPaymentReceiverToJson(const AValue: TBolepixResultPaymentReceiver): TParceleCartJson;
function JsonToBolepixResultPaymentReceiver(AJson: TParceleCartJson): TBolepixResultPaymentReceiver;

{ TBolepixResultPaymentPix }

function NewBolepixResultPaymentPix: TBolepixResultPaymentPix;
function BolepixResultPaymentPixToJson(const AValue: TBolepixResultPaymentPix): TParceleCartJson;
function JsonToBolepixResultPaymentPix(AJson: TParceleCartJson): TBolepixResultPaymentPix;

{ TBolepixResultPaymentBoleto }

function NewBolepixResultPaymentBoleto: TBolepixResultPaymentBoleto;
function BolepixResultPaymentBoletoToJson(const AValue: TBolepixResultPaymentBoleto): TParceleCartJson;
function JsonToBolepixResultPaymentBoleto(AJson: TParceleCartJson): TBolepixResultPaymentBoleto;

{ TBolepixResultPayment }

function NewBolepixResultPayment: TBolepixResultPayment;
function BolepixResultPaymentToJson(const AValue: TBolepixResultPayment): TParceleCartJson;
function JsonToBolepixResultPayment(AJson: TParceleCartJson): TBolepixResultPayment;

{ TBolepixResult }

function NewBolepixResult: TBolepixResult;
function BolepixResultToJson(const AValue: TBolepixResult): TParceleCartJson;
function JsonToBolepixResult(AJson: TParceleCartJson): TBolepixResult;

{ TPixQrCodeRequestPaymentLink }

function NewPixQrCodeRequestPaymentLink: TPixQrCodeRequestPaymentLink;
function PixQrCodeRequestPaymentLinkToJson(const AValue: TPixQrCodeRequestPaymentLink): TParceleCartJson;
function JsonToPixQrCodeRequestPaymentLink(AJson: TParceleCartJson): TPixQrCodeRequestPaymentLink;

{ TPixQrCodeRequest }

function NewPixQrCodeRequest: TPixQrCodeRequest;
function PixQrCodeRequestToJson(const AValue: TPixQrCodeRequest): TParceleCartJson;
function JsonToPixQrCodeRequest(AJson: TParceleCartJson): TPixQrCodeRequest;

{ TPixQrCodeResultPixQrCodeQrcode }

function NewPixQrCodeResultPixQrCodeQrcode: TPixQrCodeResultPixQrCodeQrcode;
function PixQrCodeResultPixQrCodeQrcodeToJson(const AValue: TPixQrCodeResultPixQrCodeQrcode): TParceleCartJson;
function JsonToPixQrCodeResultPixQrCodeQrcode(AJson: TParceleCartJson): TPixQrCodeResultPixQrCodeQrcode;

{ TPixQrCodeResultPixQrCode }

function NewPixQrCodeResultPixQrCode: TPixQrCodeResultPixQrCode;
function PixQrCodeResultPixQrCodeToJson(const AValue: TPixQrCodeResultPixQrCode): TParceleCartJson;
function JsonToPixQrCodeResultPixQrCode(AJson: TParceleCartJson): TPixQrCodeResultPixQrCode;

{ TPixQrCodeResult }

function NewPixQrCodeResult: TPixQrCodeResult;
function PixQrCodeResultToJson(const AValue: TPixQrCodeResult): TParceleCartJson;
function JsonToPixQrCodeResult(AJson: TParceleCartJson): TPixQrCodeResult;

{ TCreditCardChargeRequestPayment }

function NewCreditCardChargeRequestPayment: TCreditCardChargeRequestPayment;
function CreditCardChargeRequestPaymentToJson(const AValue: TCreditCardChargeRequestPayment): TParceleCartJson;
function JsonToCreditCardChargeRequestPayment(AJson: TParceleCartJson): TCreditCardChargeRequestPayment;

{ TCreditCardChargeRequestPaymentLink }

function NewCreditCardChargeRequestPaymentLink: TCreditCardChargeRequestPaymentLink;
function CreditCardChargeRequestPaymentLinkToJson(const AValue: TCreditCardChargeRequestPaymentLink): TParceleCartJson;
function JsonToCreditCardChargeRequestPaymentLink(AJson: TParceleCartJson): TCreditCardChargeRequestPaymentLink;

{ TCreditCardChargeRequest }

function NewCreditCardChargeRequest: TCreditCardChargeRequest;
function CreditCardChargeRequestToJson(const AValue: TCreditCardChargeRequest): TParceleCartJson;
function JsonToCreditCardChargeRequest(AJson: TParceleCartJson): TCreditCardChargeRequest;

{ TCreditCardChargeResult }

function NewCreditCardChargeResult: TCreditCardChargeResult;
function CreditCardChargeResultToJson(const AValue: TCreditCardChargeResult): TParceleCartJson;
function JsonToCreditCardChargeResult(AJson: TParceleCartJson): TCreditCardChargeResult;

{ TOrderUpsertRequest }

function NewOrderUpsertRequest: TOrderUpsertRequest;
function OrderUpsertRequestToJson(const AValue: TOrderUpsertRequest): TParceleCartJson;
function JsonToOrderUpsertRequest(AJson: TParceleCartJson): TOrderUpsertRequest;

{ TSaleListNode }

function NewSaleListNode: TSaleListNode;
function SaleListNodeToJson(const AValue: TSaleListNode): TParceleCartJson;
function JsonToSaleListNode(AJson: TParceleCartJson): TSaleListNode;

{ TSaleListResponseEdge }

function NewSaleListResponseEdge: TSaleListResponseEdge;
function SaleListResponseEdgeToJson(const AValue: TSaleListResponseEdge): TParceleCartJson;
function JsonToSaleListResponseEdge(AJson: TParceleCartJson): TSaleListResponseEdge;

{ TSaleListResponse }

function NewSaleListResponse: TSaleListResponse;
function SaleListResponseToJson(const AValue: TSaleListResponse): TParceleCartJson;
function JsonToSaleListResponse(AJson: TParceleCartJson): TSaleListResponse;

{ TSaleDetail }

function NewSaleDetail: TSaleDetail;
function SaleDetailToJson(const AValue: TSaleDetail): TParceleCartJson;
function JsonToSaleDetail(AJson: TParceleCartJson): TSaleDetail;

{ TReceivableDailyCardReceivable }

function NewReceivableDailyCardReceivable: TReceivableDailyCardReceivable;
function ReceivableDailyCardReceivableToJson(const AValue: TReceivableDailyCardReceivable): TParceleCartJson;
function JsonToReceivableDailyCardReceivable(AJson: TParceleCartJson): TReceivableDailyCardReceivable;

{ TReceivableDaily }

function NewReceivableDaily: TReceivableDaily;
function ReceivableDailyToJson(const AValue: TReceivableDaily): TParceleCartJson;
function JsonToReceivableDaily(AJson: TParceleCartJson): TReceivableDaily;

{ TReceivableMonthlyItem }

function NewReceivableMonthlyItem: TReceivableMonthlyItem;
function ReceivableMonthlyItemToJson(const AValue: TReceivableMonthlyItem): TParceleCartJson;
function JsonToReceivableMonthlyItem(AJson: TParceleCartJson): TReceivableMonthlyItem;

{ TFeeSimulationRequest }

function NewFeeSimulationRequest: TFeeSimulationRequest;
function FeeSimulationRequestToJson(const AValue: TFeeSimulationRequest): TParceleCartJson;
function JsonToFeeSimulationRequest(AJson: TParceleCartJson): TFeeSimulationRequest;

{ TFeeSimulationCondition }

function NewFeeSimulationCondition: TFeeSimulationCondition;
function FeeSimulationConditionToJson(const AValue: TFeeSimulationCondition): TParceleCartJson;
function JsonToFeeSimulationCondition(AJson: TParceleCartJson): TFeeSimulationCondition;

{ TFeeSimulationResult }

function NewFeeSimulationResult: TFeeSimulationResult;
function FeeSimulationResultToJson(const AValue: TFeeSimulationResult): TParceleCartJson;
function JsonToFeeSimulationResult(AJson: TParceleCartJson): TFeeSimulationResult;

{ Listas }

function OrderInputArrayToJson(const AValue: TOrderInputArray): TParceleCartJson;
function JsonToOrderInputArray(AJson: TParceleCartJson): TOrderInputArray;
function OrderArrayToJson(const AValue: TOrderArray): TParceleCartJson;
function JsonToOrderArray(AJson: TParceleCartJson): TOrderArray;
function PaymentLinkPaymentAttemptArrayToJson(const AValue: TPaymentLinkPaymentAttemptArray): TParceleCartJson;
function JsonToPaymentLinkPaymentAttemptArray(AJson: TParceleCartJson): TPaymentLinkPaymentAttemptArray;
function PaymentLinkListNodePaymentArrayToJson(const AValue: TPaymentLinkListNodePaymentArray): TParceleCartJson;
function JsonToPaymentLinkListNodePaymentArray(AJson: TParceleCartJson): TPaymentLinkListNodePaymentArray;
function PaymentLinkListResponseEdgeArrayToJson(const AValue: TPaymentLinkListResponseEdgeArray): TParceleCartJson;
function JsonToPaymentLinkListResponseEdgeArray(AJson: TParceleCartJson): TPaymentLinkListResponseEdgeArray;
function ReceiptPdfContentItemArrayToJson(const AValue: TReceiptPdfContentItemArray): TParceleCartJson;
function JsonToReceiptPdfContentItemArray(AJson: TParceleCartJson): TReceiptPdfContentItemArray;
function ReceiptPdfDataBodyItemArrayToJson(const AValue: TReceiptPdfDataBodyItemArray): TParceleCartJson;
function JsonToReceiptPdfDataBodyItemArray(AJson: TParceleCartJson): TReceiptPdfDataBodyItemArray;
function SaleListResponseEdgeArrayToJson(const AValue: TSaleListResponseEdgeArray): TParceleCartJson;
function JsonToSaleListResponseEdgeArray(AJson: TParceleCartJson): TSaleListResponseEdgeArray;
function ReceivableDailyCardReceivableArrayToJson(const AValue: TReceivableDailyCardReceivableArray): TParceleCartJson;
function JsonToReceivableDailyCardReceivableArray(AJson: TParceleCartJson): TReceivableDailyCardReceivableArray;
function ReceivableMonthlyToJson(const AValue: TReceivableMonthly): TParceleCartJson;
function JsonToReceivableMonthly(AJson: TParceleCartJson): TReceivableMonthly;
function FeeSimulationConditionArrayToJson(const AValue: TFeeSimulationConditionArray): TParceleCartJson;
function JsonToFeeSimulationConditionArray(AJson: TParceleCartJson): TFeeSimulationConditionArray;

{ Filtros de consulta }

function NewListPaymentLinksParams: TListPaymentLinksParams;
function ListPaymentLinksParamsToQuery(const AValue: TListPaymentLinksParams): string;

function NewListSalesParams: TListSalesParams;
function ListSalesParamsToQuery(const AValue: TListSalesParams): string;

implementation

{ TApiError }

function NewApiError: TApiError;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ApiErrorToJson(const AValue: TApiError): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutStringArray(Result, 'message', AValue.message);
    JsonPutInteger(Result, 'statusCode', AValue.HasStatusCode, AValue.statusCode);
    JsonPutString(Result, 'path', AValue.path);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToApiError(AJson: TParceleCartJson): TApiError;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.message := JsonGetStringArray(AJson, 'message');
  Result.HasStatusCode := JsonGetInteger(AJson, 'statusCode', Result.statusCode);
  Result.path := JsonGetString(AJson, 'path');
end;

{ TMessageResponse }

function NewMessageResponse: TMessageResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function MessageResponseToJson(const AValue: TMessageResponse): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'message', AValue.message);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToMessageResponse(AJson: TParceleCartJson): TMessageResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.message := JsonGetString(AJson, 'message');
end;

{ TPageInfo }

function NewPageInfo: TPageInfo;
begin
  FillChar(Result, SizeOf(Result), 0);
end;

function PageInfoToJson(const AValue: TPageInfo): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutInteger(Result, 'totalPages', AValue.HasTotalPages, AValue.totalPages);
    JsonPutInteger(Result, 'totalItems', AValue.HasTotalItems, AValue.totalItems);
    JsonPutInteger(Result, 'itemsPerPage', AValue.HasItemsPerPage, AValue.itemsPerPage);
    JsonPutInteger(Result, 'currentPage', AValue.HasCurrentPage, AValue.currentPage);
    JsonPutBoolean(Result, 'hasPreviousPage', AValue.HasHasPreviousPage, AValue.hasPreviousPage);
    JsonPutBoolean(Result, 'hasNextPage', AValue.HasHasNextPage, AValue.hasNextPage);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPageInfo(AJson: TParceleCartJson): TPageInfo;
begin
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.HasTotalPages := JsonGetInteger(AJson, 'totalPages', Result.totalPages);
  Result.HasTotalItems := JsonGetInteger(AJson, 'totalItems', Result.totalItems);
  Result.HasItemsPerPage := JsonGetInteger(AJson, 'itemsPerPage', Result.itemsPerPage);
  Result.HasCurrentPage := JsonGetInteger(AJson, 'currentPage', Result.currentPage);
  Result.HasHasPreviousPage := JsonGetBoolean(AJson, 'hasPreviousPage', Result.hasPreviousPage);
  Result.HasHasNextPage := JsonGetBoolean(AJson, 'hasNextPage', Result.hasNextPage);
end;

{ TOrderInput }

function NewOrderInput: TOrderInput;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function OrderInputToJson(const AValue: TOrderInput): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutStringArray(Result, 'orderIds', AValue.orderIds);
    JsonPutString(Result, 'type', AValue.type_);
    JsonPutString(Result, 'description', AValue.description);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToOrderInput(AJson: TParceleCartJson): TOrderInput;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.orderIds := JsonGetStringArray(AJson, 'orderIds');
  Result.type_ := JsonGetString(AJson, 'type');
  Result.description := JsonGetString(AJson, 'description');
end;

{ TOrder }

function NewOrder: TOrder;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function OrderToJson(const AValue: TOrder): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutStringArray(Result, 'orderIds', AValue.orderIds);
    JsonPutString(Result, 'type', AValue.type_);
    JsonPutString(Result, 'description', AValue.description);
    JsonPutString(Result, 'id', AValue.id);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToOrder(AJson: TParceleCartJson): TOrder;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.orderIds := JsonGetStringArray(AJson, 'orderIds');
  Result.type_ := JsonGetString(AJson, 'type');
  Result.description := JsonGetString(AJson, 'description');
  Result.id := JsonGetString(AJson, 'id');
end;

{ TAddress }

function NewAddress: TAddress;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function AddressToJson(const AValue: TAddress): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'postalCode', AValue.postalCode);
    JsonPutString(Result, 'street', AValue.street);
    JsonPutString(Result, 'number', AValue.number);
    JsonPutString(Result, 'complement', AValue.complement);
    JsonPutString(Result, 'neighborhood', AValue.neighborhood);
    JsonPutString(Result, 'city', AValue.city);
    JsonPutString(Result, 'state', AValue.state);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToAddress(AJson: TParceleCartJson): TAddress;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.postalCode := JsonGetString(AJson, 'postalCode');
  Result.street := JsonGetString(AJson, 'street');
  Result.number := JsonGetString(AJson, 'number');
  Result.complement := JsonGetString(AJson, 'complement');
  Result.neighborhood := JsonGetString(AJson, 'neighborhood');
  Result.city := JsonGetString(AJson, 'city');
  Result.state := JsonGetString(AJson, 'state');
end;

{ TCustomer }

function NewCustomer: TCustomer;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function CustomerToJson(const AValue: TCustomer): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'name', AValue.name);
    JsonPutString(Result, 'email', AValue.email);
    JsonPutString(Result, 'document', AValue.document);
    JsonPutString(Result, 'ip', AValue.ip);
    JsonPutValue(Result, 'address', AddressToJson(AValue.address));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCustomer(AJson: TParceleCartJson): TCustomer;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.name := JsonGetString(AJson, 'name');
  Result.email := JsonGetString(AJson, 'email');
  Result.document := JsonGetString(AJson, 'document');
  Result.ip := JsonGetString(AJson, 'ip');
  Result.address := JsonToAddress(JsonMember(AJson, 'address'));
end;

{ TCardInfo }

function NewCardInfo: TCardInfo;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function CardInfoToJson(const AValue: TCardInfo): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'number', AValue.number);
    JsonPutString(Result, 'holderName', AValue.holderName);
    JsonPutInteger(Result, 'month', True, AValue.month);
    JsonPutInteger(Result, 'year', True, AValue.year);
    JsonPutString(Result, 'cvv', AValue.cvv);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCardInfo(AJson: TParceleCartJson): TCardInfo;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.number := JsonGetString(AJson, 'number');
  Result.holderName := JsonGetString(AJson, 'holderName');
  JsonGetInteger(AJson, 'month', Result.month);
  JsonGetInteger(AJson, 'year', Result.year);
  Result.cvv := JsonGetString(AJson, 'cvv');
end;

{ TEmailNotificationEmail }

function NewEmailNotificationEmail: TEmailNotificationEmail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function EmailNotificationEmailToJson(const AValue: TEmailNotificationEmail): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutStringArray(Result, 'to', AValue.to_);
    JsonPutStringArray(Result, 'cc', AValue.cc);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToEmailNotificationEmail(AJson: TParceleCartJson): TEmailNotificationEmail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.to_ := JsonGetStringArray(AJson, 'to');
  Result.cc := JsonGetStringArray(AJson, 'cc');
end;

{ TEmailNotification }

function NewEmailNotification: TEmailNotification;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function EmailNotificationToJson(const AValue: TEmailNotification): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'email', EmailNotificationEmailToJson(AValue.email));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToEmailNotification(AJson: TParceleCartJson): TEmailNotification;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.email := JsonToEmailNotificationEmail(JsonMember(AJson, 'email'));
end;

{ TQrCode }

function NewQrCode: TQrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function QrCodeToJson(const AValue: TQrCode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'paymentUrl', AValue.paymentUrl);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToQrCode(AJson: TParceleCartJson): TQrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.paymentUrl := JsonGetString(AJson, 'paymentUrl');
end;

{ TAuthLoginRequest }

function NewAuthLoginRequest: TAuthLoginRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function AuthLoginRequestToJson(const AValue: TAuthLoginRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'clientId', AValue.clientId);
    JsonPutString(Result, 'clientSecret', AValue.clientSecret);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToAuthLoginRequest(AJson: TParceleCartJson): TAuthLoginRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.clientId := JsonGetString(AJson, 'clientId');
  Result.clientSecret := JsonGetString(AJson, 'clientSecret');
end;

{ TAuthLoginResponse }

function NewAuthLoginResponse: TAuthLoginResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function AuthLoginResponseToJson(const AValue: TAuthLoginResponse): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'token', AValue.token);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToAuthLoginResponse(AJson: TParceleCartJson): TAuthLoginResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.token := JsonGetString(AJson, 'token');
end;

{ TRefreshTokenRequest }

function NewRefreshTokenRequest: TRefreshTokenRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function RefreshTokenRequestToJson(const AValue: TRefreshTokenRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'token', AValue.token);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToRefreshTokenRequest(AJson: TParceleCartJson): TRefreshTokenRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.token := JsonGetString(AJson, 'token');
end;

{ TRefreshTokenResponse }

function NewRefreshTokenResponse: TRefreshTokenResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function RefreshTokenResponseToJson(const AValue: TRefreshTokenResponse): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'newToken', AValue.newToken);
    JsonPutString(Result, 'message', AValue.message);
    JsonPutBoolean(Result, 'isValidRequest', AValue.HasIsValidRequest, AValue.isValidRequest);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToRefreshTokenResponse(AJson: TParceleCartJson): TRefreshTokenResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.newToken := JsonGetString(AJson, 'newToken');
  Result.message := JsonGetString(AJson, 'message');
  Result.HasIsValidRequest := JsonGetBoolean(AJson, 'isValidRequest', Result.isValidRequest);
end;

{ TPaymentLinkRequest }

function NewPaymentLinkRequest: TPaymentLinkRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkRequestToJson(const AValue: TPaymentLinkRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutCurrency(Result, 'valueLiquid', True, AValue.valueLiquid);
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutStringArray(Result, 'availableLinkMethods', AValue.availableLinkMethods);
    JsonPutString(Result, 'urlRedirect', AValue.urlRedirect);
    JsonPutValue(Result, 'notifications', EmailNotificationToJson(AValue.notifications));
    JsonPutString(Result, 'additionalInfo', AValue.additionalInfo);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkRequest(AJson: TParceleCartJson): TPaymentLinkRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  Result.availableLinkMethods := JsonGetStringArray(AJson, 'availableLinkMethods');
  Result.urlRedirect := JsonGetString(AJson, 'urlRedirect');
  Result.notifications := JsonToEmailNotification(JsonMember(AJson, 'notifications'));
  Result.additionalInfo := JsonGetString(AJson, 'additionalInfo');
end;

{ TPaymentLink }

function NewPaymentLink: TPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkToJson(const AValue: TPaymentLink): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id', AValue.id);
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutString(Result, 'paymentUrl', AValue.paymentUrl);
    JsonPutString(Result, 'availableLinkMethods', AValue.availableLinkMethods);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'urlRedirect', AValue.urlRedirect);
    JsonPutValue(Result, 'qrCode', QrCodeToJson(AValue.qrCode));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLink(AJson: TParceleCartJson): TPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id := JsonGetString(AJson, 'id');
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  Result.paymentUrl := JsonGetString(AJson, 'paymentUrl');
  Result.availableLinkMethods := JsonGetString(AJson, 'availableLinkMethods');
  Result.status := JsonGetString(AJson, 'status');
  Result.urlRedirect := JsonGetString(AJson, 'urlRedirect');
  Result.qrCode := JsonToQrCode(JsonMember(AJson, 'qrCode'));
end;

{ TPaymentLinkPaymentAttempt }

function NewPaymentLinkPaymentAttempt: TPaymentLinkPaymentAttempt;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkPaymentAttemptToJson(const AValue: TPaymentLinkPaymentAttempt): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id_sale', AValue.id_sale);
    JsonPutString(Result, 'type', AValue.type_);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'createdAt', AValue.createdAt);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkPaymentAttempt(AJson: TParceleCartJson): TPaymentLinkPaymentAttempt;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id_sale := JsonGetString(AJson, 'id_sale');
  Result.type_ := JsonGetString(AJson, 'type');
  Result.status := JsonGetString(AJson, 'status');
  Result.createdAt := JsonGetString(AJson, 'createdAt');
end;

{ TPaymentLinkDetail }

function NewPaymentLinkDetail: TPaymentLinkDetail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkDetailToJson(const AValue: TPaymentLinkDetail): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id', AValue.id);
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutString(Result, 'paymentDate', AValue.paymentDate);
    JsonPutString(Result, 'paymentUrl', AValue.paymentUrl);
    JsonPutString(Result, 'availableLinkMethods', AValue.availableLinkMethods);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'pixRedirectUrl', AValue.pixRedirectUrl);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutValue(Result, 'payments', PaymentLinkPaymentAttemptArrayToJson(AValue.payments));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkDetail(AJson: TParceleCartJson): TPaymentLinkDetail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id := JsonGetString(AJson, 'id');
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  Result.paymentDate := JsonGetString(AJson, 'paymentDate');
  Result.paymentUrl := JsonGetString(AJson, 'paymentUrl');
  Result.availableLinkMethods := JsonGetString(AJson, 'availableLinkMethods');
  Result.status := JsonGetString(AJson, 'status');
  Result.pixRedirectUrl := JsonGetString(AJson, 'pixRedirectUrl');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  Result.payments := JsonToPaymentLinkPaymentAttemptArray(JsonMember(AJson, 'payments'));
end;

{ TPaymentLinkListNodePayment }

function NewPaymentLinkListNodePayment: TPaymentLinkListNodePayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkListNodePaymentToJson(const AValue: TPaymentLinkListNodePayment): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'type', AValue.type_);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'createdAt', AValue.createdAt);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListNodePayment(AJson: TParceleCartJson): TPaymentLinkListNodePayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.type_ := JsonGetString(AJson, 'type');
  Result.status := JsonGetString(AJson, 'status');
  Result.createdAt := JsonGetString(AJson, 'createdAt');
end;

{ TPaymentLinkListNode }

function NewPaymentLinkListNode: TPaymentLinkListNode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkListNodeToJson(const AValue: TPaymentLinkListNode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id', AValue.id);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutString(Result, 'paymentDate', AValue.paymentDate);
    JsonPutString(Result, 'paymentUrl', AValue.paymentUrl);
    JsonPutString(Result, 'availableLinkMethods', AValue.availableLinkMethods);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'pixRedirectUrl', AValue.pixRedirectUrl);
    JsonPutValue(Result, 'payments', PaymentLinkListNodePaymentArrayToJson(AValue.payments));
    JsonPutString(Result, 'dateTimePtBr', AValue.dateTimePtBr);
    JsonPutString(Result, 'createdAt', AValue.createdAt);
    JsonPutString(Result, 'updatedAt', AValue.updatedAt);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListNode(AJson: TParceleCartJson): TPaymentLinkListNode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id := JsonGetString(AJson, 'id');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  Result.paymentDate := JsonGetString(AJson, 'paymentDate');
  Result.paymentUrl := JsonGetString(AJson, 'paymentUrl');
  Result.availableLinkMethods := JsonGetString(AJson, 'availableLinkMethods');
  Result.status := JsonGetString(AJson, 'status');
  Result.pixRedirectUrl := JsonGetString(AJson, 'pixRedirectUrl');
  Result.payments := JsonToPaymentLinkListNodePaymentArray(JsonMember(AJson, 'payments'));
  Result.dateTimePtBr := JsonGetString(AJson, 'dateTimePtBr');
  Result.createdAt := JsonGetString(AJson, 'createdAt');
  Result.updatedAt := JsonGetString(AJson, 'updatedAt');
end;

{ TPaymentLinkListResponseEdge }

function NewPaymentLinkListResponseEdge: TPaymentLinkListResponseEdge;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkListResponseEdgeToJson(const AValue: TPaymentLinkListResponseEdge): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'cursor', AValue.cursor);
    JsonPutValue(Result, 'node', PaymentLinkListNodeToJson(AValue.node));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListResponseEdge(AJson: TParceleCartJson): TPaymentLinkListResponseEdge;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.cursor := JsonGetString(AJson, 'cursor');
  Result.node := JsonToPaymentLinkListNode(JsonMember(AJson, 'node'));
end;

{ TPaymentLinkListResponse }

function NewPaymentLinkListResponse: TPaymentLinkListResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PaymentLinkListResponseToJson(const AValue: TPaymentLinkListResponse): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'pageInfo', PageInfoToJson(AValue.pageInfo));
    JsonPutValue(Result, 'edges', PaymentLinkListResponseEdgeArrayToJson(AValue.edges));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListResponse(AJson: TParceleCartJson): TPaymentLinkListResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.pageInfo := JsonToPageInfo(JsonMember(AJson, 'pageInfo'));
  Result.edges := JsonToPaymentLinkListResponseEdgeArray(JsonMember(AJson, 'edges'));
end;

{ TReceiptPdfContentItem }

function NewReceiptPdfContentItem: TReceiptPdfContentItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceiptPdfContentItemToJson(const AValue: TReceiptPdfContentItem): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'key', AValue.key);
    JsonPutString(Result, 'value', AValue.value);
    JsonPutBoolean(Result, 'isLarge', AValue.HasIsLarge, AValue.isLarge);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfContentItem(AJson: TParceleCartJson): TReceiptPdfContentItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.key := JsonGetString(AJson, 'key');
  Result.value := JsonGetString(AJson, 'value');
  Result.HasIsLarge := JsonGetBoolean(AJson, 'isLarge', Result.isLarge);
end;

{ TReceiptPdfDataHeader }

function NewReceiptPdfDataHeader: TReceiptPdfDataHeader;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceiptPdfDataHeaderToJson(const AValue: TReceiptPdfDataHeader): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'imageBase64', AValue.imageBase64);
    JsonPutString(Result, 'title', AValue.title);
    JsonPutString(Result, 'description', AValue.description);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfDataHeader(AJson: TParceleCartJson): TReceiptPdfDataHeader;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.imageBase64 := JsonGetString(AJson, 'imageBase64');
  Result.title := JsonGetString(AJson, 'title');
  Result.description := JsonGetString(AJson, 'description');
end;

{ TReceiptPdfDataBodyItem }

function NewReceiptPdfDataBodyItem: TReceiptPdfDataBodyItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceiptPdfDataBodyItemToJson(const AValue: TReceiptPdfDataBodyItem): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'title', AValue.title);
    JsonPutValue(Result, 'content', ReceiptPdfContentItemArrayToJson(AValue.content));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfDataBodyItem(AJson: TParceleCartJson): TReceiptPdfDataBodyItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.title := JsonGetString(AJson, 'title');
  Result.content := JsonToReceiptPdfContentItemArray(JsonMember(AJson, 'content'));
end;

{ TReceiptPdfData }

function NewReceiptPdfData: TReceiptPdfData;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceiptPdfDataToJson(const AValue: TReceiptPdfData): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'header', ReceiptPdfDataHeaderToJson(AValue.header));
    JsonPutValue(Result, 'body', ReceiptPdfDataBodyItemArrayToJson(AValue.body));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfData(AJson: TParceleCartJson): TReceiptPdfData;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.header := JsonToReceiptPdfDataHeader(JsonMember(AJson, 'header'));
  Result.body := JsonToReceiptPdfDataBodyItemArray(JsonMember(AJson, 'body'));
end;

{ TReceiptPdf }

function NewReceiptPdf: TReceiptPdf;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceiptPdfToJson(const AValue: TReceiptPdf): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'urlPdf', AValue.urlPdf);
    JsonPutValue(Result, 'data', ReceiptPdfDataToJson(AValue.data));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdf(AJson: TParceleCartJson): TReceiptPdf;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.urlPdf := JsonGetString(AJson, 'urlPdf');
  Result.data := JsonToReceiptPdfData(JsonMember(AJson, 'data'));
end;

{ TBoletoPixRequestPayment }

function NewBoletoPixRequestPayment: TBoletoPixRequestPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  { Padroes da API (openapi.json). }
  Result.showPixOnPDF := True;
  Result.showDocument := True;
  Result.showImagesBase64 := True;
end;

function BoletoPixRequestPaymentToJson(const AValue: TBoletoPixRequestPayment): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'dueDate', AValue.dueDate);
    JsonPutInteger(Result, 'valueLiquid', True, AValue.valueLiquid);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutBoolean(Result, 'showPixOnPDF', True, AValue.showPixOnPDF);
    JsonPutBoolean(Result, 'showDocument', True, AValue.showDocument);
    JsonPutBoolean(Result, 'showImagesBase64', True, AValue.showImagesBase64);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBoletoPixRequestPayment(AJson: TParceleCartJson): TBoletoPixRequestPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.dueDate := JsonGetString(AJson, 'dueDate');
  JsonGetInteger(AJson, 'valueLiquid', Result.valueLiquid);
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  JsonGetBoolean(AJson, 'showPixOnPDF', Result.showPixOnPDF);
  JsonGetBoolean(AJson, 'showDocument', Result.showDocument);
  JsonGetBoolean(AJson, 'showImagesBase64', Result.showImagesBase64);
end;

{ TBoletoPixRequest }

function NewBoletoPixRequest: TBoletoPixRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  { Padroes da API (openapi.json). }
  Result.payment := NewBoletoPixRequestPayment;
end;

function BoletoPixRequestToJson(const AValue: TBoletoPixRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'customer', CustomerToJson(AValue.customer));
    JsonPutValue(Result, 'payment', BoletoPixRequestPaymentToJson(AValue.payment));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBoletoPixRequest(AJson: TParceleCartJson): TBoletoPixRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.customer := JsonToCustomer(JsonMember(AJson, 'customer'));
  Result.payment := JsonToBoletoPixRequestPayment(JsonMember(AJson, 'payment'));
end;

{ TBolepixResultPaymentLinkChargeDocument }

function NewBolepixResultPaymentLinkChargeDocument: TBolepixResultPaymentLinkChargeDocument;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentLinkChargeDocumentToJson(const AValue: TBolepixResultPaymentLinkChargeDocument): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'urlPdf', AValue.urlPdf);
    JsonPutString(Result, 'urlImage', AValue.urlImage);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentLinkChargeDocument(AJson: TParceleCartJson): TBolepixResultPaymentLinkChargeDocument;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.urlPdf := JsonGetString(AJson, 'urlPdf');
  Result.urlImage := JsonGetString(AJson, 'urlImage');
end;

{ TBolepixResultPaymentLinkImageBase64QrCode }

function NewBolepixResultPaymentLinkImageBase64QrCode: TBolepixResultPaymentLinkImageBase64QrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentLinkImageBase64QrCodeToJson(const AValue: TBolepixResultPaymentLinkImageBase64QrCode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'pix', AValue.pix);
    JsonPutString(Result, 'paymentLink', AValue.paymentLink);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentLinkImageBase64QrCode(AJson: TParceleCartJson): TBolepixResultPaymentLinkImageBase64QrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.pix := JsonGetString(AJson, 'pix');
  Result.paymentLink := JsonGetString(AJson, 'paymentLink');
end;

{ TBolepixResultPaymentLinkImageBase64 }

function NewBolepixResultPaymentLinkImageBase64: TBolepixResultPaymentLinkImageBase64;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentLinkImageBase64ToJson(const AValue: TBolepixResultPaymentLinkImageBase64): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'boleto', AValue.boleto);
    JsonPutValue(Result, 'qrCode', BolepixResultPaymentLinkImageBase64QrCodeToJson(AValue.qrCode));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentLinkImageBase64(AJson: TParceleCartJson): TBolepixResultPaymentLinkImageBase64;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.boleto := JsonGetString(AJson, 'boleto');
  Result.qrCode := JsonToBolepixResultPaymentLinkImageBase64QrCode(JsonMember(AJson, 'qrCode'));
end;

{ TBolepixResultPaymentLink }

function NewBolepixResultPaymentLink: TBolepixResultPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentLinkToJson(const AValue: TBolepixResultPaymentLink): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'idPayment', AValue.idPayment);
    JsonPutString(Result, 'paymentLinkId', AValue.paymentLinkId);
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutString(Result, 'paymentDate', AValue.paymentDate);
    JsonPutString(Result, 'paymentUrl', AValue.paymentUrl);
    JsonPutValue(Result, 'chargeDocument', BolepixResultPaymentLinkChargeDocumentToJson(AValue.chargeDocument));
    JsonPutValue(Result, 'imageBase64', BolepixResultPaymentLinkImageBase64ToJson(AValue.imageBase64));
    JsonPutValue(Result, 'orders', OrderArrayToJson(AValue.orders));
    JsonPutString(Result, 'dateTimePtBr', AValue.dateTimePtBr);
    JsonPutString(Result, 'status', AValue.status);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentLink(AJson: TParceleCartJson): TBolepixResultPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.idPayment := JsonGetString(AJson, 'idPayment');
  Result.paymentLinkId := JsonGetString(AJson, 'paymentLinkId');
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  Result.paymentDate := JsonGetString(AJson, 'paymentDate');
  Result.paymentUrl := JsonGetString(AJson, 'paymentUrl');
  Result.chargeDocument := JsonToBolepixResultPaymentLinkChargeDocument(JsonMember(AJson, 'chargeDocument'));
  Result.imageBase64 := JsonToBolepixResultPaymentLinkImageBase64(JsonMember(AJson, 'imageBase64'));
  Result.orders := JsonToOrderArray(JsonMember(AJson, 'orders'));
  Result.dateTimePtBr := JsonGetString(AJson, 'dateTimePtBr');
  Result.status := JsonGetString(AJson, 'status');
end;

{ TBolepixResultPaymentDebtor }

function NewBolepixResultPaymentDebtor: TBolepixResultPaymentDebtor;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentDebtorToJson(const AValue: TBolepixResultPaymentDebtor): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'postalCode', AValue.postalCode);
    JsonPutString(Result, 'name', AValue.name);
    JsonPutString(Result, 'document', AValue.document);
    JsonPutString(Result, 'publicArea', AValue.publicArea);
    JsonPutString(Result, 'number', AValue.number);
    JsonPutString(Result, 'complement', AValue.complement);
    JsonPutString(Result, 'neighborhood', AValue.neighborhood);
    JsonPutString(Result, 'city', AValue.city);
    JsonPutString(Result, 'state', AValue.state);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentDebtor(AJson: TParceleCartJson): TBolepixResultPaymentDebtor;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.postalCode := JsonGetString(AJson, 'postalCode');
  Result.name := JsonGetString(AJson, 'name');
  Result.document := JsonGetString(AJson, 'document');
  Result.publicArea := JsonGetString(AJson, 'publicArea');
  Result.number := JsonGetString(AJson, 'number');
  Result.complement := JsonGetString(AJson, 'complement');
  Result.neighborhood := JsonGetString(AJson, 'neighborhood');
  Result.city := JsonGetString(AJson, 'city');
  Result.state := JsonGetString(AJson, 'state');
end;

{ TBolepixResultPaymentReceiver }

function NewBolepixResultPaymentReceiver: TBolepixResultPaymentReceiver;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentReceiverToJson(const AValue: TBolepixResultPaymentReceiver): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'account', AValue.account);
    JsonPutString(Result, 'document', AValue.document);
    JsonPutString(Result, 'name', AValue.name);
    JsonPutString(Result, 'postalCode', AValue.postalCode);
    JsonPutString(Result, 'publicArea', AValue.publicArea);
    JsonPutString(Result, 'city', AValue.city);
    JsonPutString(Result, 'state', AValue.state);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentReceiver(AJson: TParceleCartJson): TBolepixResultPaymentReceiver;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.account := JsonGetString(AJson, 'account');
  Result.document := JsonGetString(AJson, 'document');
  Result.name := JsonGetString(AJson, 'name');
  Result.postalCode := JsonGetString(AJson, 'postalCode');
  Result.publicArea := JsonGetString(AJson, 'publicArea');
  Result.city := JsonGetString(AJson, 'city');
  Result.state := JsonGetString(AJson, 'state');
end;

{ TBolepixResultPaymentPix }

function NewBolepixResultPaymentPix: TBolepixResultPaymentPix;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentPixToJson(const AValue: TBolepixResultPaymentPix): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'transactionId', AValue.transactionId);
    JsonPutString(Result, 'transactionIdentification', AValue.transactionIdentification);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'key', AValue.key);
    JsonPutString(Result, 'emv', AValue.emv);
    JsonPutCurrency(Result, 'amount', AValue.HasAmount, AValue.amount);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentPix(AJson: TParceleCartJson): TBolepixResultPaymentPix;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.transactionId := JsonGetString(AJson, 'transactionId');
  Result.transactionIdentification := JsonGetString(AJson, 'transactionIdentification');
  Result.status := JsonGetString(AJson, 'status');
  Result.key := JsonGetString(AJson, 'key');
  Result.emv := JsonGetString(AJson, 'emv');
  Result.HasAmount := JsonGetCurrency(AJson, 'amount', Result.amount);
end;

{ TBolepixResultPaymentBoleto }

function NewBolepixResultPaymentBoleto: TBolepixResultPaymentBoleto;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentBoletoToJson(const AValue: TBolepixResultPaymentBoleto): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'transactionId', AValue.transactionId);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'bankEmissor', AValue.bankEmissor);
    JsonPutString(Result, 'bankLine', AValue.bankLine);
    JsonPutString(Result, 'bankNumber', AValue.bankNumber);
    JsonPutString(Result, 'bankAgency', AValue.bankAgency);
    JsonPutString(Result, 'bankAccount', AValue.bankAccount);
    JsonPutString(Result, 'barCode', AValue.barCode);
    JsonPutString(Result, 'bankAssignor', AValue.bankAssignor);
    JsonPutCurrency(Result, 'amount', AValue.HasAmount, AValue.amount);
    JsonPutStringArray(Result, 'boletoInstructions', AValue.boletoInstructions);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPaymentBoleto(AJson: TParceleCartJson): TBolepixResultPaymentBoleto;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.transactionId := JsonGetString(AJson, 'transactionId');
  Result.status := JsonGetString(AJson, 'status');
  Result.bankEmissor := JsonGetString(AJson, 'bankEmissor');
  Result.bankLine := JsonGetString(AJson, 'bankLine');
  Result.bankNumber := JsonGetString(AJson, 'bankNumber');
  Result.bankAgency := JsonGetString(AJson, 'bankAgency');
  Result.bankAccount := JsonGetString(AJson, 'bankAccount');
  Result.barCode := JsonGetString(AJson, 'barCode');
  Result.bankAssignor := JsonGetString(AJson, 'bankAssignor');
  Result.HasAmount := JsonGetCurrency(AJson, 'amount', Result.amount);
  Result.boletoInstructions := JsonGetStringArray(AJson, 'boletoInstructions');
end;

{ TBolepixResultPayment }

function NewBolepixResultPayment: TBolepixResultPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultPaymentToJson(const AValue: TBolepixResultPayment): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'debtor', BolepixResultPaymentDebtorToJson(AValue.debtor));
    JsonPutValue(Result, 'receiver', BolepixResultPaymentReceiverToJson(AValue.receiver));
    JsonPutValue(Result, 'pix', BolepixResultPaymentPixToJson(AValue.pix));
    JsonPutValue(Result, 'boleto', BolepixResultPaymentBoletoToJson(AValue.boleto));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResultPayment(AJson: TParceleCartJson): TBolepixResultPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.debtor := JsonToBolepixResultPaymentDebtor(JsonMember(AJson, 'debtor'));
  Result.receiver := JsonToBolepixResultPaymentReceiver(JsonMember(AJson, 'receiver'));
  Result.pix := JsonToBolepixResultPaymentPix(JsonMember(AJson, 'pix'));
  Result.boleto := JsonToBolepixResultPaymentBoleto(JsonMember(AJson, 'boleto'));
end;

{ TBolepixResult }

function NewBolepixResult: TBolepixResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function BolepixResultToJson(const AValue: TBolepixResult): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'paymentLink', BolepixResultPaymentLinkToJson(AValue.paymentLink));
    JsonPutValue(Result, 'payment', BolepixResultPaymentToJson(AValue.payment));
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'message', AValue.message);
    JsonPutStringArray(Result, 'errors', AValue.errors);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToBolepixResult(AJson: TParceleCartJson): TBolepixResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.paymentLink := JsonToBolepixResultPaymentLink(JsonMember(AJson, 'paymentLink'));
  Result.payment := JsonToBolepixResultPayment(JsonMember(AJson, 'payment'));
  Result.status := JsonGetString(AJson, 'status');
  Result.message := JsonGetString(AJson, 'message');
  Result.errors := JsonGetStringArray(AJson, 'errors');
end;

{ TPixQrCodeRequestPaymentLink }

function NewPixQrCodeRequestPaymentLink: TPixQrCodeRequestPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PixQrCodeRequestPaymentLinkToJson(const AValue: TPixQrCodeRequestPaymentLink): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
    JsonPutInteger(Result, 'valueLiquid', True, AValue.valueLiquid);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPixQrCodeRequestPaymentLink(AJson: TParceleCartJson): TPixQrCodeRequestPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
  JsonGetInteger(AJson, 'valueLiquid', Result.valueLiquid);
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
end;

{ TPixQrCodeRequest }

function NewPixQrCodeRequest: TPixQrCodeRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PixQrCodeRequestToJson(const AValue: TPixQrCodeRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'paymentLink', PixQrCodeRequestPaymentLinkToJson(AValue.paymentLink));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPixQrCodeRequest(AJson: TParceleCartJson): TPixQrCodeRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.paymentLink := JsonToPixQrCodeRequestPaymentLink(JsonMember(AJson, 'paymentLink'));
end;

{ TPixQrCodeResultPixQrCodeQrcode }

function NewPixQrCodeResultPixQrCodeQrcode: TPixQrCodeResultPixQrCodeQrcode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PixQrCodeResultPixQrCodeQrcodeToJson(const AValue: TPixQrCodeResultPixQrCodeQrcode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'base64', AValue.base64);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPixQrCodeResultPixQrCodeQrcode(AJson: TParceleCartJson): TPixQrCodeResultPixQrCodeQrcode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.base64 := JsonGetString(AJson, 'base64');
end;

{ TPixQrCodeResultPixQrCode }

function NewPixQrCodeResultPixQrCode: TPixQrCodeResultPixQrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PixQrCodeResultPixQrCodeToJson(const AValue: TPixQrCodeResultPixQrCode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'emv', AValue.emv);
    JsonPutValue(Result, 'qrcode', PixQrCodeResultPixQrCodeQrcodeToJson(AValue.qrcode));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPixQrCodeResultPixQrCode(AJson: TParceleCartJson): TPixQrCodeResultPixQrCode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.emv := JsonGetString(AJson, 'emv');
  Result.qrcode := JsonToPixQrCodeResultPixQrCodeQrcode(JsonMember(AJson, 'qrcode'));
end;

{ TPixQrCodeResult }

function NewPixQrCodeResult: TPixQrCodeResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function PixQrCodeResultToJson(const AValue: TPixQrCodeResult): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'message', AValue.message);
    JsonPutStringArray(Result, 'errors', AValue.errors);
    JsonPutString(Result, 'idPaymentLink', AValue.idPaymentLink);
    JsonPutValue(Result, 'pixQrCode', PixQrCodeResultPixQrCodeToJson(AValue.pixQrCode));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPixQrCodeResult(AJson: TParceleCartJson): TPixQrCodeResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.status := JsonGetString(AJson, 'status');
  Result.message := JsonGetString(AJson, 'message');
  Result.errors := JsonGetStringArray(AJson, 'errors');
  Result.idPaymentLink := JsonGetString(AJson, 'idPaymentLink');
  Result.pixQrCode := JsonToPixQrCodeResultPixQrCode(JsonMember(AJson, 'pixQrCode'));
end;

{ TCreditCardChargeRequestPayment }

function NewCreditCardChargeRequestPayment: TCreditCardChargeRequestPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  { Padroes da API (openapi.json). }
  Result.paymentMethod := CreditCardChargeRequestPaymentPaymentMethod_CREDIT_CARD;
end;

function CreditCardChargeRequestPaymentToJson(const AValue: TCreditCardChargeRequestPayment): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'paymentMethod', AValue.paymentMethod);
    JsonPutInteger(Result, 'installment', True, AValue.installment);
    JsonPutString(Result, 'feePayer', AValue.feePayer);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCreditCardChargeRequestPayment(AJson: TParceleCartJson): TCreditCardChargeRequestPayment;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.paymentMethod := JsonGetString(AJson, 'paymentMethod');
  JsonGetInteger(AJson, 'installment', Result.installment);
  Result.feePayer := JsonGetString(AJson, 'feePayer');
end;

{ TCreditCardChargeRequestPaymentLink }

function NewCreditCardChargeRequestPaymentLink: TCreditCardChargeRequestPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function CreditCardChargeRequestPaymentLinkToJson(const AValue: TCreditCardChargeRequestPaymentLink): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutInteger(Result, 'valueBrute', True, AValue.valueBrute);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutString(Result, 'expirationDate', AValue.expirationDate);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCreditCardChargeRequestPaymentLink(AJson: TParceleCartJson): TCreditCardChargeRequestPaymentLink;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  JsonGetInteger(AJson, 'valueBrute', Result.valueBrute);
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  Result.expirationDate := JsonGetString(AJson, 'expirationDate');
end;

{ TCreditCardChargeRequest }

function NewCreditCardChargeRequest: TCreditCardChargeRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  { Padroes da API (openapi.json). }
  Result.payment := NewCreditCardChargeRequestPayment;
end;

function CreditCardChargeRequestToJson(const AValue: TCreditCardChargeRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'customer', CustomerToJson(AValue.customer));
    JsonPutValue(Result, 'payment', CreditCardChargeRequestPaymentToJson(AValue.payment));
    JsonPutValue(Result, 'cardInfo', CardInfoToJson(AValue.cardInfo));
    JsonPutValue(Result, 'paymentLink', CreditCardChargeRequestPaymentLinkToJson(AValue.paymentLink));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCreditCardChargeRequest(AJson: TParceleCartJson): TCreditCardChargeRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.customer := JsonToCustomer(JsonMember(AJson, 'customer'));
  Result.payment := JsonToCreditCardChargeRequestPayment(JsonMember(AJson, 'payment'));
  Result.cardInfo := JsonToCardInfo(JsonMember(AJson, 'cardInfo'));
  Result.paymentLink := JsonToCreditCardChargeRequestPaymentLink(JsonMember(AJson, 'paymentLink'));
end;

{ TCreditCardChargeResult }

function NewCreditCardChargeResult: TCreditCardChargeResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function CreditCardChargeResultToJson(const AValue: TCreditCardChargeResult): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'idPaymentLink', AValue.idPaymentLink);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'message', AValue.message);
    JsonPutString(Result, 'feePayer', AValue.feePayer);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToCreditCardChargeResult(AJson: TParceleCartJson): TCreditCardChargeResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.idPaymentLink := JsonGetString(AJson, 'idPaymentLink');
  Result.status := JsonGetString(AJson, 'status');
  Result.message := JsonGetString(AJson, 'message');
  Result.feePayer := JsonGetString(AJson, 'feePayer');
end;

{ TOrderUpsertRequest }

function NewOrderUpsertRequest: TOrderUpsertRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function OrderUpsertRequestToJson(const AValue: TOrderUpsertRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'idTypeAllocated', AValue.idTypeAllocated);
    JsonPutString(Result, 'typeAllocated', AValue.typeAllocated);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToOrderUpsertRequest(AJson: TParceleCartJson): TOrderUpsertRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.idTypeAllocated := JsonGetString(AJson, 'idTypeAllocated');
  Result.typeAllocated := JsonGetString(AJson, 'typeAllocated');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
end;

{ TSaleListNode }

function NewSaleListNode: TSaleListNode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function SaleListNodeToJson(const AValue: TSaleListNode): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id', AValue.id);
    JsonPutString(Result, 'dateOfSale', AValue.dateOfSale);
    JsonPutString(Result, 'dateOfReceivables', AValue.dateOfReceivables);
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutCurrency(Result, 'valueBrute', AValue.HasValueBrute, AValue.valueBrute);
    JsonPutString(Result, 'brand', AValue.brand);
    JsonPutInteger(Result, 'installment', AValue.HasInstallment, AValue.installment);
    JsonPutString(Result, 'typeOfPayment', AValue.typeOfPayment);
    JsonPutString(Result, 'typeOfSale', AValue.typeOfSale);
    JsonPutString(Result, 'cardNumber', AValue.cardNumber);
    JsonPutString(Result, 'cardHolder', AValue.cardHolder);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
    JsonPutString(Result, 'createdAt', AValue.createdAt);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToSaleListNode(AJson: TParceleCartJson): TSaleListNode;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id := JsonGetString(AJson, 'id');
  Result.dateOfSale := JsonGetString(AJson, 'dateOfSale');
  Result.dateOfReceivables := JsonGetString(AJson, 'dateOfReceivables');
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.HasValueBrute := JsonGetCurrency(AJson, 'valueBrute', Result.valueBrute);
  Result.brand := JsonGetString(AJson, 'brand');
  Result.HasInstallment := JsonGetInteger(AJson, 'installment', Result.installment);
  Result.typeOfPayment := JsonGetString(AJson, 'typeOfPayment');
  Result.typeOfSale := JsonGetString(AJson, 'typeOfSale');
  Result.cardNumber := JsonGetString(AJson, 'cardNumber');
  Result.cardHolder := JsonGetString(AJson, 'cardHolder');
  Result.status := JsonGetString(AJson, 'status');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
  Result.createdAt := JsonGetString(AJson, 'createdAt');
end;

{ TSaleListResponseEdge }

function NewSaleListResponseEdge: TSaleListResponseEdge;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function SaleListResponseEdgeToJson(const AValue: TSaleListResponseEdge): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'cursor', AValue.cursor);
    JsonPutValue(Result, 'node', SaleListNodeToJson(AValue.node));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToSaleListResponseEdge(AJson: TParceleCartJson): TSaleListResponseEdge;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.cursor := JsonGetString(AJson, 'cursor');
  Result.node := JsonToSaleListNode(JsonMember(AJson, 'node'));
end;

{ TSaleListResponse }

function NewSaleListResponse: TSaleListResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function SaleListResponseToJson(const AValue: TSaleListResponse): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'pageInfo', PageInfoToJson(AValue.pageInfo));
    JsonPutValue(Result, 'edges', SaleListResponseEdgeArrayToJson(AValue.edges));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToSaleListResponse(AJson: TParceleCartJson): TSaleListResponse;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.pageInfo := JsonToPageInfo(JsonMember(AJson, 'pageInfo'));
  Result.edges := JsonToSaleListResponseEdgeArray(JsonMember(AJson, 'edges'));
end;

{ TSaleDetail }

function NewSaleDetail: TSaleDetail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function SaleDetailToJson(const AValue: TSaleDetail): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'id', AValue.id);
    JsonPutString(Result, 'dateOfSale', AValue.dateOfSale);
    JsonPutCurrency(Result, 'valueLiquid', AValue.HasValueLiquid, AValue.valueLiquid);
    JsonPutCurrency(Result, 'valueBrute', AValue.HasValueBrute, AValue.valueBrute);
    JsonPutString(Result, 'status', AValue.status);
    JsonPutString(Result, 'typeOfPayment', AValue.typeOfPayment);
    JsonPutInteger(Result, 'installment', AValue.HasInstallment, AValue.installment);
    JsonPutString(Result, 'typeOfSale', AValue.typeOfSale);
    JsonPutString(Result, 'fee_tr', AValue.fee_tr);
    JsonPutString(Result, 'cardNumber', AValue.cardNumber);
    JsonPutString(Result, 'cardHolder', AValue.cardHolder);
    JsonPutString(Result, 'brand', AValue.brand);
    JsonPutString(Result, 'establishmentName', AValue.establishmentName);
    JsonPutString(Result, 'clientReceipt', AValue.clientReceipt);
    JsonPutString(Result, 'merchantReceipt', AValue.merchantReceipt);
    JsonPutString(Result, 'debtorName', AValue.debtorName);
    JsonPutString(Result, 'debtorTaxId', AValue.debtorTaxId);
    JsonPutString(Result, 'debtorBankName', AValue.debtorBankName);
    JsonPutString(Result, 'endToEnd', AValue.endToEnd);
    JsonPutValue(Result, 'orders', OrderInputArrayToJson(AValue.orders));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToSaleDetail(AJson: TParceleCartJson): TSaleDetail;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.id := JsonGetString(AJson, 'id');
  Result.dateOfSale := JsonGetString(AJson, 'dateOfSale');
  Result.HasValueLiquid := JsonGetCurrency(AJson, 'valueLiquid', Result.valueLiquid);
  Result.HasValueBrute := JsonGetCurrency(AJson, 'valueBrute', Result.valueBrute);
  Result.status := JsonGetString(AJson, 'status');
  Result.typeOfPayment := JsonGetString(AJson, 'typeOfPayment');
  Result.HasInstallment := JsonGetInteger(AJson, 'installment', Result.installment);
  Result.typeOfSale := JsonGetString(AJson, 'typeOfSale');
  Result.fee_tr := JsonGetString(AJson, 'fee_tr');
  Result.cardNumber := JsonGetString(AJson, 'cardNumber');
  Result.cardHolder := JsonGetString(AJson, 'cardHolder');
  Result.brand := JsonGetString(AJson, 'brand');
  Result.establishmentName := JsonGetString(AJson, 'establishmentName');
  Result.clientReceipt := JsonGetString(AJson, 'clientReceipt');
  Result.merchantReceipt := JsonGetString(AJson, 'merchantReceipt');
  Result.debtorName := JsonGetString(AJson, 'debtorName');
  Result.debtorTaxId := JsonGetString(AJson, 'debtorTaxId');
  Result.debtorBankName := JsonGetString(AJson, 'debtorBankName');
  Result.endToEnd := JsonGetString(AJson, 'endToEnd');
  Result.orders := JsonToOrderInputArray(JsonMember(AJson, 'orders'));
end;

{ TReceivableDailyCardReceivable }

function NewReceivableDailyCardReceivable: TReceivableDailyCardReceivable;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceivableDailyCardReceivableToJson(const AValue: TReceivableDailyCardReceivable): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'creditValue', AValue.creditValue);
    JsonPutString(Result, 'debitValue', AValue.debitValue);
    JsonPutString(Result, 'brand', AValue.brand);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceivableDailyCardReceivable(AJson: TParceleCartJson): TReceivableDailyCardReceivable;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.creditValue := JsonGetString(AJson, 'creditValue');
  Result.debitValue := JsonGetString(AJson, 'debitValue');
  Result.brand := JsonGetString(AJson, 'brand');
end;

{ TReceivableDaily }

function NewReceivableDaily: TReceivableDaily;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceivableDailyToJson(const AValue: TReceivableDaily): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'cardReceivables', ReceivableDailyCardReceivableArrayToJson(AValue.cardReceivables));
    JsonPutString(Result, 'pixReceivables', AValue.pixReceivables);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceivableDaily(AJson: TParceleCartJson): TReceivableDaily;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.cardReceivables := JsonToReceivableDailyCardReceivableArray(JsonMember(AJson, 'cardReceivables'));
  Result.pixReceivables := JsonGetString(AJson, 'pixReceivables');
end;

{ TReceivableMonthlyItem }

function NewReceivableMonthlyItem: TReceivableMonthlyItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ReceivableMonthlyItemToJson(const AValue: TReceivableMonthlyItem): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutString(Result, 'day', AValue.day);
    JsonPutString(Result, 'value', AValue.value);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceivableMonthlyItem(AJson: TParceleCartJson): TReceivableMonthlyItem;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.day := JsonGetString(AJson, 'day');
  Result.value := JsonGetString(AJson, 'value');
end;

{ TFeeSimulationRequest }

function NewFeeSimulationRequest: TFeeSimulationRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function FeeSimulationRequestToJson(const AValue: TFeeSimulationRequest): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutInteger(Result, 'value', AValue.HasValue, AValue.value);
    JsonPutString(Result, 'typeOut', AValue.typeOut);
    JsonPutString(Result, 'feePayer', AValue.feePayer);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToFeeSimulationRequest(AJson: TParceleCartJson): TFeeSimulationRequest;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.HasValue := JsonGetInteger(AJson, 'value', Result.value);
  Result.typeOut := JsonGetString(AJson, 'typeOut');
  Result.feePayer := JsonGetString(AJson, 'feePayer');
end;

{ TFeeSimulationCondition }

function NewFeeSimulationCondition: TFeeSimulationCondition;
begin
  FillChar(Result, SizeOf(Result), 0);
end;

function FeeSimulationConditionToJson(const AValue: TFeeSimulationCondition): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutCurrency(Result, 'installment_amount', AValue.HasInstallment_amount, AValue.installment_amount);
    JsonPutCurrency(Result, 'original_amount', AValue.HasOriginal_amount, AValue.original_amount);
    JsonPutInteger(Result, 'installment', AValue.HasInstallment, AValue.installment);
    JsonPutCurrency(Result, 'total_amount', AValue.HasTotal_amount, AValue.total_amount);
    JsonPutCurrency(Result, 'total_effective_cost', AValue.HasTotal_effective_cost, AValue.total_effective_cost);
  except
    Result.Free;
    raise;
  end;
end;

function JsonToFeeSimulationCondition(AJson: TParceleCartJson): TFeeSimulationCondition;
begin
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.HasInstallment_amount := JsonGetCurrency(AJson, 'installment_amount', Result.installment_amount);
  Result.HasOriginal_amount := JsonGetCurrency(AJson, 'original_amount', Result.original_amount);
  Result.HasInstallment := JsonGetInteger(AJson, 'installment', Result.installment);
  Result.HasTotal_amount := JsonGetCurrency(AJson, 'total_amount', Result.total_amount);
  Result.HasTotal_effective_cost := JsonGetCurrency(AJson, 'total_effective_cost', Result.total_effective_cost);
end;

{ TFeeSimulationResult }

function NewFeeSimulationResult: TFeeSimulationResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function FeeSimulationResultToJson(const AValue: TFeeSimulationResult): TParceleCartJson;
begin
  Result := JsonNewObject;
  try
    JsonPutValue(Result, 'CREDIT_CARD', FeeSimulationConditionArrayToJson(AValue.CREDIT_CARD));
    JsonPutValue(Result, 'DEBIT', FeeSimulationConditionToJson(AValue.DEBIT));
    JsonPutValue(Result, 'PIX', FeeSimulationConditionToJson(AValue.PIX));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToFeeSimulationResult(AJson: TParceleCartJson): TFeeSimulationResult;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
  if not JsonIsObject(AJson) then
    Exit;
  Result.CREDIT_CARD := JsonToFeeSimulationConditionArray(JsonMember(AJson, 'CREDIT_CARD'));
  Result.DEBIT := JsonToFeeSimulationCondition(JsonMember(AJson, 'DEBIT'));
  Result.PIX := JsonToFeeSimulationCondition(JsonMember(AJson, 'PIX'));
end;

{ Listas }

function OrderInputArrayToJson(const AValue: TOrderInputArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, OrderInputToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToOrderInputArray(AJson: TParceleCartJson): TOrderInputArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToOrderInput(JsonArrayItem(AJson, I));
end;

function OrderArrayToJson(const AValue: TOrderArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, OrderToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToOrderArray(AJson: TParceleCartJson): TOrderArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToOrder(JsonArrayItem(AJson, I));
end;

function PaymentLinkPaymentAttemptArrayToJson(const AValue: TPaymentLinkPaymentAttemptArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, PaymentLinkPaymentAttemptToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkPaymentAttemptArray(AJson: TParceleCartJson): TPaymentLinkPaymentAttemptArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToPaymentLinkPaymentAttempt(JsonArrayItem(AJson, I));
end;

function PaymentLinkListNodePaymentArrayToJson(const AValue: TPaymentLinkListNodePaymentArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, PaymentLinkListNodePaymentToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListNodePaymentArray(AJson: TParceleCartJson): TPaymentLinkListNodePaymentArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToPaymentLinkListNodePayment(JsonArrayItem(AJson, I));
end;

function PaymentLinkListResponseEdgeArrayToJson(const AValue: TPaymentLinkListResponseEdgeArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, PaymentLinkListResponseEdgeToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToPaymentLinkListResponseEdgeArray(AJson: TParceleCartJson): TPaymentLinkListResponseEdgeArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToPaymentLinkListResponseEdge(JsonArrayItem(AJson, I));
end;

function ReceiptPdfContentItemArrayToJson(const AValue: TReceiptPdfContentItemArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, ReceiptPdfContentItemToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfContentItemArray(AJson: TParceleCartJson): TReceiptPdfContentItemArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToReceiptPdfContentItem(JsonArrayItem(AJson, I));
end;

function ReceiptPdfDataBodyItemArrayToJson(const AValue: TReceiptPdfDataBodyItemArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, ReceiptPdfDataBodyItemToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceiptPdfDataBodyItemArray(AJson: TParceleCartJson): TReceiptPdfDataBodyItemArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToReceiptPdfDataBodyItem(JsonArrayItem(AJson, I));
end;

function SaleListResponseEdgeArrayToJson(const AValue: TSaleListResponseEdgeArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, SaleListResponseEdgeToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToSaleListResponseEdgeArray(AJson: TParceleCartJson): TSaleListResponseEdgeArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToSaleListResponseEdge(JsonArrayItem(AJson, I));
end;

function ReceivableDailyCardReceivableArrayToJson(const AValue: TReceivableDailyCardReceivableArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, ReceivableDailyCardReceivableToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceivableDailyCardReceivableArray(AJson: TParceleCartJson): TReceivableDailyCardReceivableArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToReceivableDailyCardReceivable(JsonArrayItem(AJson, I));
end;

function ReceivableMonthlyToJson(const AValue: TReceivableMonthly): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, ReceivableMonthlyItemToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToReceivableMonthly(AJson: TParceleCartJson): TReceivableMonthly;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToReceivableMonthlyItem(JsonArrayItem(AJson, I));
end;

function FeeSimulationConditionArrayToJson(const AValue: TFeeSimulationConditionArray): TParceleCartJson;
var
  I: Integer;
begin
  Result := JsonNewArray;
  try
    for I := 0 to High(AValue) do
      JsonAppendValue(Result, FeeSimulationConditionToJson(AValue[I]));
  except
    Result.Free;
    raise;
  end;
end;

function JsonToFeeSimulationConditionArray(AJson: TParceleCartJson): TFeeSimulationConditionArray;
var
  I: Integer;
begin
  Result := nil;
  SetLength(Result, JsonArrayCount(AJson));
  for I := 0 to High(Result) do
    Result[I] := JsonToFeeSimulationCondition(JsonArrayItem(AJson, I));
end;

{ Filtros de consulta }

function NewListPaymentLinksParams: TListPaymentLinksParams;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ListPaymentLinksParamsToQuery(const AValue: TListPaymentLinksParams): string;
begin
  Result := '';
  ParceleCartQueryAdd(Result, 'orderOrientation', AValue.orderOrientation);
  ParceleCartQueryAdd(Result, 'orderField', AValue.orderField);
  if AValue.HasPage then
    ParceleCartQueryAdd(Result, 'page', ParceleCartIntToText(AValue.page));
  if AValue.HasLimit then
    ParceleCartQueryAdd(Result, 'limit', ParceleCartIntToText(AValue.limit));
  ParceleCartQueryAdd(Result, 'dateType', AValue.dateType);
  ParceleCartQueryAdd(Result, 'startDate', AValue.startDate);
  ParceleCartQueryAdd(Result, 'endDate', AValue.endDate);
  ParceleCartQueryAdd(Result, 'startTime', AValue.startTime);
  ParceleCartQueryAdd(Result, 'endTime', AValue.endTime);
  ParceleCartQueryAdd(Result, 'order', AValue.order);
  ParceleCartQueryAdd(Result, 'status', AValue.status);
end;

function NewListSalesParams: TListSalesParams;
begin
  Finalize(Result);
  FillChar(Result, SizeOf(Result), 0);
end;

function ListSalesParamsToQuery(const AValue: TListSalesParams): string;
begin
  Result := '';
  ParceleCartQueryAdd(Result, 'orderOrientation', AValue.orderOrientation);
  ParceleCartQueryAdd(Result, 'orderField', AValue.orderField);
  if AValue.HasPage then
    ParceleCartQueryAdd(Result, 'page', ParceleCartIntToText(AValue.page));
  if AValue.HasLimit then
    ParceleCartQueryAdd(Result, 'limit', ParceleCartIntToText(AValue.limit));
  ParceleCartQueryAdd(Result, 'startDate', AValue.startDate);
  ParceleCartQueryAdd(Result, 'endDate', AValue.endDate);
  ParceleCartQueryAdd(Result, 'startTime', AValue.startTime);
  ParceleCartQueryAdd(Result, 'endTime', AValue.endTime);
  ParceleCartQueryAdd(Result, 'status', AValue.status);
  ParceleCartQueryAdd(Result, 'order', AValue.order);
  ParceleCartQueryAdd(Result, 'typeOfPayment', AValue.typeOfPayment);
  ParceleCartQueryAdd(Result, 'typeOfSale', AValue.typeOfSale);
  if AValue.HasInstallment then
    ParceleCartQueryAdd(Result, 'installment', ParceleCartIntToText(AValue.installment));
  ParceleCartQueryAdd(Result, 'minValueLiquid', AValue.minValueLiquid);
  ParceleCartQueryAdd(Result, 'maxValueLiquid', AValue.maxValueLiquid);
  ParceleCartQueryAdd(Result, 'minValueBrute', AValue.minValueBrute);
  ParceleCartQueryAdd(Result, 'maxValueBrute', AValue.maxValueBrute);
  ParceleCartQueryAdd(Result, 'brand', AValue.brand);
end;

end.
