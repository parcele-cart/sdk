"""Vendas (cartão, Pix e boleto) do estabelecimento."""

from typing import cast

from .._http import Requester, path_segment
from ..types import ListSalesParams, SaleDetail, SaleListResponse


class Sales:
    """Vendas (cartão, Pix e boleto) do estabelecimento."""

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def list(self, params: ListSalesParams) -> SaleListResponse:
        """Lista as vendas de um período (``GET /v1/sale/list``).

        As chaves de ``params`` são as da documentação; valores ``None`` ficam fora da URL.
        """
        return cast(SaleListResponse, self._http.request("GET", "/v1/sale/list", query=params))

    def get(self, sale_id: str) -> SaleDetail:
        """Consulta uma venda (``GET /v1/sale/{id}``)."""
        segment = path_segment(sale_id, "o id da venda")
        return cast(SaleDetail, self._http.request("GET", f"/v1/sale/{segment}"))
