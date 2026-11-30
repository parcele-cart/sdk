"""Simulador de taxas."""

from typing import cast

from .._http import Requester
from ..types import FeeSimulationRequest, FeeSimulationResult


class Simulator:
    """Simulador de taxas."""

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def consult_payment_fees(self, body: FeeSimulationRequest) -> FeeSimulationResult:
        """Simula as condições de pagamento de um valor (``POST /v1/simulator/consult-payment-fees``).

        Devolve crédito por parcela, débito e Pix. ``value`` em centavos.
        """
        return cast(
            FeeSimulationResult,
            self._http.request("POST", "/v1/simulator/consult-payment-fees", body=body),
        )
