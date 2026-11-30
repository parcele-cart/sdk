"""Cobranças: cartão de crédito, Pix QR Code e Bolepix."""

from typing import cast

from .._http import Requester
from ..types import (
    BolepixResult,
    BoletoPixRequest,
    CreditCardChargeRequest,
    CreditCardChargeResult,
    PixQrCodeRequest,
    PixQrCodeResult,
)


class Charges:
    """Cobranças: cartão de crédito, Pix QR Code e Bolepix.

    O resultado de negócio (aprovado, recusado, ``errors``) vem no corpo da
    resposta e é devolvido, não lançado. Erro só para resposta HTTP fora de 2xx.
    """

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def create_boleto_pix(self, body: BoletoPixRequest) -> BolepixResult:
        """Gera um Bolepix (boleto com Pix) (``POST /v1/payment-link/add-payment-boleto-pix``).

        ``payment.valueLiquid`` em centavos; mínimo de R$ 5,00.
        """
        return cast(
            BolepixResult,
            self._http.request("POST", "/v1/payment-link/add-payment-boleto-pix", body=body),
        )

    def generate_pix_qr_code(self, body: PixQrCodeRequest) -> PixQrCodeResult:
        """Cria o link e gera o Pix QR Code (``POST /v1/payment/pix-qrcode/generate``).

        ``paymentLink.valueLiquid`` em centavos.
        """
        return cast(
            PixQrCodeResult,
            self._http.request("POST", "/v1/payment/pix-qrcode/generate", body=body),
        )

    def pay_with_credit_card(self, body: CreditCardChargeRequest) -> CreditCardChargeResult:
        """Cria o link e cobra no cartão de crédito numa chamada só (``POST /v1/payment/credit-card/pay``).

        ``paymentLink.valueBrute`` em centavos.

        Recebe os dados do cartão: chame só do seu servidor. Esta chamada nunca
        é repetida automaticamente, para não cobrar duas vezes. Cartão recusado
        não é exceção: veja ``status`` e ``message`` no resultado.
        """
        return cast(
            CreditCardChargeResult,
            self._http.request("POST", "/v1/payment/credit-card/pay", body=body),
        )
