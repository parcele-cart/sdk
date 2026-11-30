"""Recebíveis (valores a receber) por dia ou por mês."""

from typing import Union, cast

from .._http import Requester, path_segment, two_digits
from ..types import ReceivableDaily, ReceivableMonthly


class Receivables:
    """Recebíveis (valores a receber) por dia ou por mês.

    Ano, mês e dia aceitam número ou texto: número ganha dois dígitos
    (``9`` vira ``"09"``) e texto passa como veio.
    """

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def get_daily(
        self, year: Union[int, str], month: Union[int, str], day: Union[int, str]
    ) -> ReceivableDaily:
        """Recebíveis de um dia (``GET /v1/receivable/date/{year}/{month}/{day}``).

        ``get_daily(2026, 9, 2)`` consulta ``/v1/receivable/date/2026/09/02``.
        """
        y = path_segment(year, "o ano")
        m = path_segment(two_digits(month), "o mês")
        d = path_segment(two_digits(day), "o dia")
        return cast(ReceivableDaily, self._http.request("GET", f"/v1/receivable/date/{y}/{m}/{d}"))

    def get_monthly(self, year: Union[int, str], month: Union[int, str]) -> ReceivableMonthly:
        """Recebíveis do mês, um item por dia (``GET /v1/receivable/{year}/{month}``).

        ``get_monthly(2026, 9)`` consulta ``/v1/receivable/2026/09``.
        """
        y = path_segment(year, "o ano")
        m = path_segment(two_digits(month), "o mês")
        return cast(ReceivableMonthly, self._http.request("GET", f"/v1/receivable/{y}/{m}"))
