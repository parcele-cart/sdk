"""Pedidos associados a links de pagamento ou vendas."""

from .._http import Requester
from ..types import OrderUpsertRequest


class Orders:
    """Pedidos associados a links de pagamento ou vendas."""

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def upsert(self, body: OrderUpsertRequest) -> None:
        """Adiciona ou atualiza pedidos de um link ou de uma venda (``POST /v1/order``).

        A API não devolve corpo; o método devolve ``None``.
        """
        self._http.request("POST", "/v1/order", body=body)
