# Arquivo gerado por scripts/generate_types.py a partir de openapi/openapi.json.
# Não edite à mão: rode `python scripts/generate_types.py`.
"""Tipos do que se envia e do que se recebe da API da ParceleCart.

Gerados a partir do contrato público (``openapi/openapi.json``). As chaves são
as mesmas da API (``valueLiquid``, ``expirationDate``...). Valores enviados em
centavos onde a documentação diz centavos; datas como texto ``AAAA-MM-DD``.

Respostas: campos que a documentação não garante aparecem como opcionais.
Use ``resposta.get("campo")`` ou confira com ``"campo" in resposta``.
"""
from typing import List, Literal, Optional, TypedDict

__all__ = [
    "ApiError",
    "MessageResponse",
    "PageInfo",
    "OrderOrientation",
    "DateType",
    "LinkMethod",
    "PaymentLinkStatus",
    "SaleStatus",
    "PaymentInstrument",
    "TypeOfSale",
    "Brand",
    "TypeOut",
    "TypeAllocated",
    "OrderInput",
    "Order",
    "Address",
    "Customer",
    "CardInfo",
    "EmailNotificationEmail",
    "EmailNotification",
    "QrCode",
    "AuthLoginRequest",
    "AuthLoginResponse",
    "RefreshTokenRequest",
    "RefreshTokenResponse",
    "PaymentLinkRequest",
    "PaymentLink",
    "PaymentLinkPaymentAttempt",
    "PaymentLinkDetail",
    "PaymentLinkListNodePayment",
    "PaymentLinkListNode",
    "PaymentLinkListResponseEdge",
    "PaymentLinkListResponse",
    "ReceiptPdfContentItem",
    "ReceiptPdfDataHeader",
    "ReceiptPdfDataBodyItem",
    "ReceiptPdfData",
    "ReceiptPdf",
    "BoletoPixRequestPayment",
    "BoletoPixRequest",
    "BolepixResultPaymentLinkChargeDocument",
    "BolepixResultPaymentLinkImageBase64QrCode",
    "BolepixResultPaymentLinkImageBase64",
    "BolepixResultPaymentLink",
    "BolepixResultPaymentDebtor",
    "BolepixResultPaymentReceiver",
    "BolepixResultPaymentPix",
    "BolepixResultPaymentBoleto",
    "BolepixResultPayment",
    "BolepixResult",
    "PixQrCodeRequestPaymentLink",
    "PixQrCodeRequest",
    "PixQrCodeResultPixQrCodeQrcode",
    "PixQrCodeResultPixQrCode",
    "PixQrCodeResult",
    "CreditCardChargeRequestPaymentPaymentMethod",
    "CreditCardChargeRequestPaymentFeePayer",
    "CreditCardChargeRequestPayment",
    "CreditCardChargeRequestPaymentLink",
    "CreditCardChargeRequest",
    "CreditCardChargeResultStatus",
    "CreditCardChargeResultFeePayer",
    "CreditCardChargeResult",
    "OrderUpsertRequest",
    "SaleListNode",
    "SaleListResponseEdge",
    "SaleListResponse",
    "SaleDetail",
    "ReceivableDailyCardReceivable",
    "ReceivableDaily",
    "ReceivableMonthlyItem",
    "ReceivableMonthly",
    "FeeSimulationRequestFeePayer",
    "FeeSimulationRequest",
    "FeeSimulationCondition",
    "FeeSimulationResult",
    "ListPaymentLinksParamsOrderField",
    "ListPaymentLinksParams",
    "ListSalesParamsOrderField",
    "ListSalesParamsTypeOfPayment",
    "ListSalesParams",
]


class ApiError(TypedDict, total=False):
    """Envelope de erro padrão da API ParceleCart."""
    message: List[str]
    """Lista de mensagens que descrevem o erro."""
    statusCode: int
    """Código HTTP do erro."""
    path: str
    """Rota interna que gerou o erro."""


class MessageResponse(TypedDict, total=False):
    message: str
    """Mensagem amigável de retorno."""


class PageInfo(TypedDict, total=False):
    """Metadados de paginação (formato relay)."""
    totalPages: int
    totalItems: int
    itemsPerPage: int
    currentPage: int
    hasPreviousPage: bool
    hasNextPage: bool


OrderOrientation = Literal["ASC", "DESC"]
"""Orientação da ordenação."""


DateType = Literal["DUE_DATE", "CREATION", "UPDATE", "PAYMENT_DATE"]
"""
Data de referência do filtro: `DUE_DATE` (vencimento), `CREATION` (criação), `UPDATE` (última
atualização), `PAYMENT_DATE` (pagamento).
"""


LinkMethod = Literal["CARD", "PIX_QR_CODE", "BOLETO"]
"""Método de pagamento disponível no checkout."""


PaymentLinkStatus = Literal[
    "PENDENTE",
    "PROCESSANDO",
    "PAGO",
    "EXPIRADO",
    "CANCELADO",
    "ESTORNADA",
]
"""Status do link de pagamento."""


SaleStatus = Literal["PENDENTE", "CONFIRMADA", "DESFEITA", "NEGADA", "ESTORNADA"]
"""Status da venda."""


PaymentInstrument = Literal["CARD", "PIX", "BOLETO"]
"""Instrumento usado na tentativa de pagamento."""


TypeOfSale = Literal["POS", "LINK"]
"""Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento)."""


Brand = Literal[
    "VISA",
    "MASTERCARD",
    "MAESTRO",
    "ELO CREDITO",
    "VISA ELECTRON",
    "ELO DÉBITO",
    "AMEX",
    "HIPERCARD",
]
"""Bandeira do cartão."""


TypeOut = Literal["PRICE", "CENTS"]
"""Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos)."""


TypeAllocated = Literal["PAYMENTS", "SALES"]
"""Alvo da associação de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda)."""


class _OrderInputRequired(TypedDict):
    orderIds: List[str]
    """Códigos de identificação do pedido."""


class OrderInput(_OrderInputRequired, total=False):
    """Pedido associado a uma cobrança ou venda."""
    type: str
    """Tipo do pedido (livre)."""
    description: str
    """Descrição do pedido."""


class Order(OrderInput, total=False):
    id: str
    """Identificador interno do pedido."""


class Address(TypedDict, total=False):
    """Endereço do pagador. Se enviado, todos os campos são obrigatórios."""
    postalCode: str
    """CEP (apenas números)."""
    street: str
    """Logradouro."""
    number: str
    """Número."""
    complement: str
    """Complemento."""
    neighborhood: str
    """Bairro."""
    city: str
    """Cidade."""
    state: str
    """UF."""


class _CustomerRequired(TypedDict):
    name: str
    """Nome completo do pagador."""
    email: str
    """E-mail do pagador."""
    document: str
    """CPF ou CNPJ do pagador (apenas números)."""


class Customer(_CustomerRequired, total=False):
    """Dados do pagador."""
    ip: str
    """IP de origem da requisição."""
    address: Address


class CardInfo(TypedDict):
    """Dados do cartão de crédito."""
    number: str
    """Número do cartão (apenas números)."""
    holderName: str
    """Nome impresso no cartão."""
    month: int
    """Mês de validade (MM)."""
    year: int
    """Ano de validade (AAAA)."""
    cvv: str
    """Código de segurança."""


class EmailNotificationEmail(TypedDict, total=False):
    to: List[str]
    """Destinatários."""
    cc: List[str]
    """Cópias."""


class EmailNotification(TypedDict, total=False):
    """Notificação por e-mail do link de pagamento."""
    email: EmailNotificationEmail


class QrCode(TypedDict, total=False):
    paymentUrl: str
    """Imagem do QR Code em base64 apontando para a URL do checkout."""


class AuthLoginRequest(TypedDict):
    clientId: str
    """ID de identificação do estabelecimento, gerado no Portal de Vendas."""
    clientSecret: str
    """Chave secreta de identificação do estabelecimento, gerada no Portal de Vendas."""


class AuthLoginResponse(TypedDict, total=False):
    token: str
    """Token de acesso JWT. Validade de 240 minutos."""


class RefreshTokenRequest(TypedDict):
    token: str
    """Token de acesso atual."""


class RefreshTokenResponse(TypedDict, total=False):
    newToken: str
    """Token de acesso (novo, ou o mesmo se ainda estiver válido)."""
    message: str
    """Mensagem amigável de retorno."""
    isValidRequest: bool
    """Indica se a requisição foi válida."""


class _PaymentLinkRequestRequired(TypedDict):
    valueLiquid: float
    """Valor líquido da cobrança, em centavos."""
    expirationDate: str
    """Data de expiração do link, no formato `AAAA-MM-DD`."""
    orders: List[OrderInput]
    """Pedidos associados à cobrança."""


class PaymentLinkRequest(_PaymentLinkRequestRequired, total=False):
    availableLinkMethods: List[LinkMethod]
    """
    Métodos de pagamento liberados no checkout. Se omitido, todos os métodos habilitados para o
    estabelecimento ficam disponíveis.
    """
    urlRedirect: str
    """URL para redirecionamento do cliente após o pagamento."""
    notifications: EmailNotification
    additionalInfo: str
    """Informação extra enviada na notificação ao cliente."""


class PaymentLink(TypedDict, total=False):
    """Link de pagamento criado."""
    id: str
    """Identificador do link de pagamento."""
    valueLiquid: float
    """Valor líquido da cobrança, em reais."""
    expirationDate: str
    """Data de expiração do link (`AAAA-MM-DD`)."""
    paymentUrl: str
    """URL pública do checkout."""
    availableLinkMethods: str
    """Métodos liberados, separados por vírgula (ex.: `CARD,PIX_QR_CODE,BOLETO`)."""
    status: PaymentLinkStatus
    urlRedirect: Optional[str]
    """URL de redirecionamento pós-pagamento."""
    qrCode: QrCode


class PaymentLinkPaymentAttempt(TypedDict, total=False):
    id_sale: Optional[str]
    """Identificador da venda gerada, quando o status é `PAGO`."""
    type: PaymentInstrument
    status: str
    """Status da tentativa de pagamento."""
    createdAt: str
    """Data e hora da tentativa."""


class PaymentLinkDetail(TypedDict, total=False):
    """Detalhes de um link de pagamento."""
    id: str
    valueLiquid: float
    """Valor líquido, em reais."""
    expirationDate: str
    paymentDate: Optional[str]
    """Data do pagamento, quando pago."""
    paymentUrl: str
    availableLinkMethods: str
    status: PaymentLinkStatus
    pixRedirectUrl: Optional[str]
    orders: List[OrderInput]
    payments: List[PaymentLinkPaymentAttempt]


class PaymentLinkListNodePayment(TypedDict, total=False):
    type: str
    """`CARD` ou `PIX`."""
    status: str
    createdAt: str


class PaymentLinkListNode(TypedDict, total=False):
    id: str
    orders: List[OrderInput]
    valueLiquid: float
    """Valor líquido, em reais."""
    expirationDate: str
    paymentDate: Optional[str]
    paymentUrl: str
    availableLinkMethods: str
    status: PaymentLinkStatus
    pixRedirectUrl: Optional[str]
    payments: List[PaymentLinkListNodePayment]
    dateTimePtBr: str
    """Data e hora no fuso de São Paulo (`AAAA-MM-DD HH:mm:ss`)."""
    createdAt: str
    updatedAt: str


class PaymentLinkListResponseEdge(TypedDict, total=False):
    cursor: str
    node: PaymentLinkListNode


class PaymentLinkListResponse(TypedDict, total=False):
    pageInfo: PageInfo
    edges: List[PaymentLinkListResponseEdge]


class ReceiptPdfContentItem(TypedDict, total=False):
    key: str
    """Rótulo do campo."""
    value: str
    """Valor do campo."""
    isLarge: bool
    """Indica se o campo deve receber destaque visual."""


class ReceiptPdfDataHeader(TypedDict, total=False):
    imageBase64: str
    """Logo do estabelecimento em base64."""
    title: str
    description: str


class ReceiptPdfDataBodyItem(TypedDict, total=False):
    title: str
    content: List[ReceiptPdfContentItem]


class ReceiptPdfData(TypedDict, total=False):
    header: ReceiptPdfDataHeader
    body: List[ReceiptPdfDataBodyItem]


class ReceiptPdf(TypedDict, total=False):
    urlPdf: Optional[str]
    """URL temporária para download do PDF do comprovante."""
    data: ReceiptPdfData


class _BoletoPixRequestPaymentRequired(TypedDict):
    dueDate: str
    """
    Data de vencimento do boleto (`AAAA-MM-DD`). É ajustada para até dois dias úteis antes da
    expiração do link.
    """
    valueLiquid: int
    """Valor líquido da cobrança, em centavos. Mínimo de R$ 5,00 para boleto."""
    showPixOnPDF: bool
    """Renderiza o Pix QR Code no PDF do boleto (Bolepix)."""
    showDocument: bool
    """Gera o PDF do boleto em URL dinâmica."""
    showImagesBase64: bool
    """Retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64."""


class BoletoPixRequestPayment(_BoletoPixRequestPaymentRequired, total=False):
    orders: List[OrderInput]


class BoletoPixRequest(TypedDict):
    customer: Customer
    payment: BoletoPixRequestPayment


class BolepixResultPaymentLinkChargeDocument(TypedDict, total=False):
    urlPdf: str
    urlImage: str


class BolepixResultPaymentLinkImageBase64QrCode(TypedDict, total=False):
    pix: str
    """QR Code Pix em base64."""
    paymentLink: str
    """QR Code do link de pagamento em base64."""


class BolepixResultPaymentLinkImageBase64(TypedDict, total=False):
    boleto: str
    """Imagem do boleto em base64."""
    qrCode: BolepixResultPaymentLinkImageBase64QrCode


class BolepixResultPaymentLink(TypedDict, total=False):
    idPayment: str
    paymentLinkId: str
    valueLiquid: float
    """Valor líquido, em reais."""
    expirationDate: str
    paymentDate: Optional[str]
    paymentUrl: str
    chargeDocument: BolepixResultPaymentLinkChargeDocument
    imageBase64: BolepixResultPaymentLinkImageBase64
    orders: List[Order]
    dateTimePtBr: str
    status: str


class BolepixResultPaymentDebtor(TypedDict, total=False):
    postalCode: str
    name: str
    document: str
    publicArea: str
    number: str
    complement: Optional[str]
    neighborhood: str
    city: str
    state: str


class BolepixResultPaymentReceiver(TypedDict, total=False):
    account: str
    document: str
    name: str
    postalCode: str
    publicArea: str
    city: str
    state: str


class BolepixResultPaymentPix(TypedDict, total=False):
    transactionId: str
    transactionIdentification: str
    status: str
    key: str
    emv: str
    """Código Pix copia e cola."""
    amount: float


class BolepixResultPaymentBoleto(TypedDict, total=False):
    transactionId: str
    status: str
    bankEmissor: str
    bankLine: str
    """Linha digitável."""
    bankNumber: str
    bankAgency: str
    bankAccount: str
    barCode: str
    """Código de barras."""
    bankAssignor: str
    amount: float
    boletoInstructions: List[str]


class BolepixResultPayment(TypedDict, total=False):
    debtor: BolepixResultPaymentDebtor
    receiver: BolepixResultPaymentReceiver
    pix: BolepixResultPaymentPix
    boleto: BolepixResultPaymentBoleto


class BolepixResult(TypedDict, total=False):
    paymentLink: BolepixResultPaymentLink
    payment: BolepixResultPayment
    status: str
    message: str
    errors: List[str]


class _PixQrCodeRequestPaymentLinkRequired(TypedDict):
    expirationDate: str
    """Data de expiração (`AAAA-MM-DD`)."""
    valueLiquid: int
    """Valor líquido da cobrança, em centavos."""


class PixQrCodeRequestPaymentLink(_PixQrCodeRequestPaymentLinkRequired, total=False):
    orders: List[OrderInput]


class PixQrCodeRequest(TypedDict):
    paymentLink: PixQrCodeRequestPaymentLink


class PixQrCodeResultPixQrCodeQrcode(TypedDict, total=False):
    base64: str
    """Imagem do QR Code em base64."""


class PixQrCodeResultPixQrCode(TypedDict, total=False):
    emv: str
    """Código Pix copia e cola."""
    qrcode: PixQrCodeResultPixQrCodeQrcode


class PixQrCodeResult(TypedDict, total=False):
    status: str
    message: str
    errors: List[str]
    idPaymentLink: str
    pixQrCode: PixQrCodeResultPixQrCode


CreditCardChargeRequestPaymentPaymentMethod = Literal["CREDIT_CARD"]


CreditCardChargeRequestPaymentFeePayer = Literal["CUSTOMER", "ESTABLISHMENT"]
"""
Opcional. Quem paga a taxa do cartão nesta cobrança: `CUSTOMER` (repassa: o cartão é cobrado com a
taxa por cima e o estabelecimento recebe o valor do serviço) ou `ESTABLISHMENT` (absorve: o cartão
é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o campo,
`paymentLink.valueBrute` é o valor do serviço. **Sem o campo**, vale o cálculo de sempre:
`valueBrute` é o valor cobrado no cartão, a cobrança nasce com `valueBrute` menos a taxa da parcela
e o pagador paga a taxa.
"""


class _CreditCardChargeRequestPaymentRequired(TypedDict):
    paymentMethod: CreditCardChargeRequestPaymentPaymentMethod
    installment: int
    """Número de parcelas."""


class CreditCardChargeRequestPayment(_CreditCardChargeRequestPaymentRequired, total=False):
    feePayer: CreditCardChargeRequestPaymentFeePayer
    """
    Opcional. Quem paga a taxa do cartão nesta cobrança: `CUSTOMER` (repassa: o cartão é cobrado
    com a taxa por cima e o estabelecimento recebe o valor do serviço) ou `ESTABLISHMENT` (absorve:
    o cartão é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o
    campo, `paymentLink.valueBrute` é o valor do serviço. **Sem o campo**, vale o cálculo de
    sempre: `valueBrute` é o valor cobrado no cartão, a cobrança nasce com `valueBrute` menos a
    taxa da parcela e o pagador paga a taxa.
    """


class CreditCardChargeRequestPaymentLink(TypedDict):
    valueBrute: int
    """Valor bruto da cobrança, em centavos."""
    orders: List[OrderInput]
    expirationDate: str
    """Data de expiração (`AAAA-MM-DD`)."""


class CreditCardChargeRequest(TypedDict):
    customer: Customer
    payment: CreditCardChargeRequestPayment
    cardInfo: CardInfo
    paymentLink: CreditCardChargeRequestPaymentLink


CreditCardChargeResultStatus = Literal[
    "PENDENTE",
    "PROCESSANDO",
    "PAGO",
    "CANCELADO",
    "ESTORNADO",
]
"""Status da cobrança."""


CreditCardChargeResultFeePayer = Literal["CUSTOMER", "ESTABLISHMENT"]
"""Só quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobrança."""


class CreditCardChargeResult(TypedDict, total=False):
    idPaymentLink: str
    status: CreditCardChargeResultStatus
    """Status da cobrança."""
    message: str
    """Mensagem amigável de status."""
    feePayer: CreditCardChargeResultFeePayer
    """Só quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobrança."""


class _OrderUpsertRequestRequired(TypedDict):
    idTypeAllocated: str
    """Identificador da venda ou do link de pagamento."""
    typeAllocated: TypeAllocated


class OrderUpsertRequest(_OrderUpsertRequestRequired, total=False):
    orders: List[OrderInput]


class SaleListNode(TypedDict, total=False):
    id: str
    dateOfSale: Optional[str]
    """Data da venda. Pode vir `null` em vendas antigas sem data registrada."""
    dateOfReceivables: Optional[str]
    valueLiquid: float
    """Valor líquido, em reais."""
    valueBrute: float
    """Valor bruto, em reais."""
    brand: str
    installment: int
    typeOfPayment: str
    typeOfSale: TypeOfSale
    cardNumber: str
    """Número do cartão mascarado."""
    cardHolder: str
    status: SaleStatus
    orders: List[OrderInput]
    createdAt: str


class SaleListResponseEdge(TypedDict, total=False):
    cursor: str
    node: SaleListNode


class SaleListResponse(TypedDict, total=False):
    pageInfo: PageInfo
    edges: List[SaleListResponseEdge]


class SaleDetail(TypedDict, total=False):
    id: str
    dateOfSale: Optional[str]
    """Data da venda. Pode vir `null` em vendas antigas sem data registrada."""
    valueLiquid: float
    """Valor líquido, em reais."""
    valueBrute: float
    """Valor bruto, em reais."""
    status: SaleStatus
    typeOfPayment: str
    installment: int
    typeOfSale: TypeOfSale
    fee_tr: str
    """Taxa da transação."""
    cardNumber: str
    """Número do cartão mascarado."""
    cardHolder: str
    brand: str
    establishmentName: str
    clientReceipt: str
    """Comprovante da via do cliente."""
    merchantReceipt: str
    """Comprovante da via do estabelecimento."""
    debtorName: str
    debtorTaxId: str
    debtorBankName: str
    endToEnd: Optional[str]
    """Identificador end-to-end da transação Pix."""
    orders: List[OrderInput]


class ReceivableDailyCardReceivable(TypedDict, total=False):
    creditValue: str
    """Valor de crédito a receber, formatado em reais."""
    debitValue: str
    """Valor de débito a receber, formatado em reais."""
    brand: str


class ReceivableDaily(TypedDict, total=False):
    cardReceivables: List[ReceivableDailyCardReceivable]
    pixReceivables: str
    """Total de Pix a receber, formatado em reais."""


class ReceivableMonthlyItem(TypedDict, total=False):
    day: str
    """Data do dia."""
    value: str
    """Valor a receber no dia, formatado em reais."""


ReceivableMonthly = List[ReceivableMonthlyItem]
"""Um item por dia do mês."""


FeeSimulationRequestFeePayer = Literal["CUSTOMER", "ESTABLISHMENT"]
"""
Opcional. Quem paga a taxa do cartão de crédito na simulação: `CUSTOMER` (repassa: `total_amount`
com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount` igual ao valor). **Sem o
campo**, a simulação repassa, como sempre (o mesmo que `CUSTOMER`).
"""


class _FeeSimulationRequestRequired(TypedDict):
    typeOut: TypeOut


class FeeSimulationRequest(_FeeSimulationRequestRequired, total=False):
    value: int
    """Valor a simular, em centavos."""
    feePayer: FeeSimulationRequestFeePayer
    """
    Opcional. Quem paga a taxa do cartão de crédito na simulação: `CUSTOMER` (repassa:
    `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount` igual
    ao valor). **Sem o campo**, a simulação repassa, como sempre (o mesmo que `CUSTOMER`).
    """


class FeeSimulationCondition(TypedDict, total=False):
    installment_amount: float
    """Valor de cada parcela."""
    original_amount: float
    """Valor original informado."""
    installment: int
    """Número de parcelas da condição."""
    total_amount: float
    """Valor total da transação com taxas."""
    total_effective_cost: float
    """Custo Efetivo Total (CET) da condição."""


class FeeSimulationResult(TypedDict, total=False):
    CREDIT_CARD: List[FeeSimulationCondition]
    """Condições de crédito, de 1 até o máximo de parcelas permitido."""
    DEBIT: FeeSimulationCondition
    PIX: FeeSimulationCondition


ListPaymentLinksParamsOrderField = Literal["id", "valueLiquid", "expirationDate", "createdAt"]
"""Campo de ordenação."""


class _ListPaymentLinksParamsRequired(TypedDict):
    dateType: DateType
    """
    Qual data usar no filtro do período: vencimento, criação, última atualização ou pagamento.
    """
    startDate: str
    """Data inicial do período, no formato `AAAA-MM-DD`."""
    endDate: str
    """Data final do período, no formato `AAAA-MM-DD`."""
    startTime: str
    """Hora inicial do período, no formato `HH:mm:ss`."""
    endTime: str
    """Hora final do período, no formato `HH:mm:ss`."""


class ListPaymentLinksParams(_ListPaymentLinksParamsRequired, total=False):
    """Parâmetros de consulta de `GET /v1/payment-link/list` (Listar links de pagamento)."""
    orderOrientation: Optional[OrderOrientation]
    """Orientação da ordenação."""
    orderField: Optional[ListPaymentLinksParamsOrderField]
    """Campo de ordenação."""
    page: Optional[int]
    """Número da página."""
    limit: Optional[int]
    """Registros por página."""
    order: Optional[str]
    """Filtra por número de pedido (`orderIds`)."""
    status: Optional[PaymentLinkStatus]
    """Filtra por status do link."""


ListSalesParamsOrderField = Literal[
    "id",
    "dateOfSale",
    "dateOfReceivables",
    "valueLiquid",
    "valueBrute",
    "brand",
    "installment",
    "typeOfPayment",
    "typeOfSale",
    "cardNumber",
    "cardHolder",
    "status",
]
"""Campo de ordenação."""


ListSalesParamsTypeOfPayment = Literal[
    "Crédito à Vista",
    "Débito",
    "Crédito Parcelado",
    "Cancelamento",
    "PIX",
]
"""Tipo de pagamento."""


class _ListSalesParamsRequired(TypedDict):
    startDate: str
    """Data inicial do período, no formato `AAAA-MM-DD`."""
    endDate: str
    """Data final do período, no formato `AAAA-MM-DD`."""
    startTime: str
    """Hora inicial do período, no formato `HH:mm:ss`."""
    endTime: str
    """Hora final do período, no formato `HH:mm:ss`."""


class ListSalesParams(_ListSalesParamsRequired, total=False):
    """Parâmetros de consulta de `GET /v1/sale/list` (Listar vendas)."""
    orderOrientation: Optional[OrderOrientation]
    """Orientação da ordenação."""
    orderField: Optional[ListSalesParamsOrderField]
    """Campo de ordenação."""
    page: Optional[int]
    """Número da página."""
    limit: Optional[int]
    """Registros por página."""
    status: Optional[SaleStatus]
    """Filtra por status da venda."""
    order: Optional[str]
    """Filtra por número de pedido."""
    typeOfPayment: Optional[ListSalesParamsTypeOfPayment]
    """Tipo de pagamento."""
    typeOfSale: Optional[TypeOfSale]
    """Canal da venda."""
    installment: Optional[int]
    """Número de parcelas."""
    minValueLiquid: Optional[str]
    """Valor líquido mínimo, em centavos."""
    maxValueLiquid: Optional[str]
    """Valor líquido máximo, em centavos."""
    minValueBrute: Optional[str]
    """Valor bruto mínimo, em centavos."""
    maxValueBrute: Optional[str]
    """Valor bruto máximo, em centavos."""
    brand: Optional[Brand]
    """Bandeira do cartão."""
