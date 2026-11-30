"""Links de pagamento."""

from typing import cast

from .._http import Requester, path_segment
from ..types import (
    ListPaymentLinksParams,
    MessageResponse,
    PaymentLink,
    PaymentLinkDetail,
    PaymentLinkListResponse,
    PaymentLinkRequest,
    ReceiptPdf,
)

_LINK_ID = "o id do link de pagamento"


class PaymentLinks:
    """Links de pagamento: criar, listar, consultar, cancelar e baixar o comprovante."""

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def create(self, body: PaymentLinkRequest) -> PaymentLink:
        """Cria um link de pagamento (``POST /v1/payment-link``). ``valueLiquid`` em centavos."""
        return cast(PaymentLink, self._http.request("POST", "/v1/payment-link", body=body))

    def list(self, params: ListPaymentLinksParams) -> PaymentLinkListResponse:
        """Lista os links de pagamento de um período (``GET /v1/payment-link/list``).

        As chaves de ``params`` são as da documentação; valores ``None`` ficam fora da URL.
        """
        return cast(
            PaymentLinkListResponse,
            self._http.request("GET", "/v1/payment-link/list", query=params),
        )

    def get(self, payment_link_id: str) -> PaymentLinkDetail:
        """Consulta um link, com pedidos e tentativas (``GET /v1/payment-link/{idLinkPayment}``)."""
        segment = path_segment(payment_link_id, _LINK_ID)
        return cast(PaymentLinkDetail, self._http.request("GET", f"/v1/payment-link/{segment}"))

    def get_receipt_pdf(self, payment_link_id: str) -> ReceiptPdf:
        """Comprovante do link pago (``GET /v1/payment-link/receipt-pdf/{idPaymentLink}``)."""
        segment = path_segment(payment_link_id, _LINK_ID)
        return cast(ReceiptPdf, self._http.request("GET", f"/v1/payment-link/receipt-pdf/{segment}"))

    def cancel(self, payment_link_id: str) -> MessageResponse:
        """Cancela um link de pagamento pendente (``POST /v1/payment-link/cancel/{id}``)."""
        segment = path_segment(payment_link_id, _LINK_ID)
        return cast(MessageResponse, self._http.request("POST", f"/v1/payment-link/cancel/{segment}"))
