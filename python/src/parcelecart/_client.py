"""O cliente da API da ParceleCart."""

import math
from typing import Literal, Mapping, Optional

from ._errors import AuthenticationError
from ._http import Requester, Sender
from ._token import TokenManager
from ._transport import Transport, UrllibTransport
from .resources import Auth, Charges, Orders, PaymentLinks, Receivables, Sales, Simulator

__all__ = ["ENVIRONMENT_URLS", "Environment", "ParceleCart"]

Environment = Literal["sandbox", "production"]
"""Ambiente da API: ``"sandbox"`` para testar, ``"production"`` para valer."""

ENVIRONMENT_URLS: Mapping[str, str] = {
    "sandbox": "https://api-sandbox.parcelecart.com.br",
    "production": "https://api.parcelecart.com.br",
}
"""Endereço de cada ambiente."""


class ParceleCart:
    """Cliente da API da ParceleCart.

    Exemplo::

        import os
        from parcelecart import ParceleCart

        parcelecart = ParceleCart(
            client_id=os.environ["PARCELECART_CLIENT_ID"],
            client_secret=os.environ["PARCELECART_CLIENT_SECRET"],
            environment="sandbox",
        )
        link = parcelecart.payment_links.create({...})

    O login acontece na primeira chamada e o token é renovado sozinho. Crie o
    cliente uma vez e reaproveite (pode ser usado por várias threads).

    Args:
        client_id: credencial do integrador.
        client_secret: segredo do integrador. Fica só em memória; nunca vai
            para log, erro ou ``repr``.
        environment: ``"sandbox"`` ou ``"production"``. Obrigatório, a não
            ser que ``base_url`` seja informado.
        base_url: endereço da API no lugar do ``environment`` (testes,
            homologação interna).
        timeout: tempo máximo de cada requisição, em segundos. Padrão: 30.
        max_retries: quantas vezes repetir uma consulta (``GET``) em falha de
            rede, 429, 502, 503 ou 504. Padrão: 2. ``POST`` nunca é repetido.
        transport: transporte HTTP (padrão: :class:`UrllibTransport`, da
            biblioteca padrão). Útil em testes.

    Raises:
        ValueError: opção faltando ou inválida.
        TypeError: opção com o tipo errado.
    """

    auth: Auth
    """Autenticação manual (opcional: o cliente já cuida do token)."""
    payment_links: PaymentLinks
    """Links de pagamento."""
    charges: Charges
    """Cobranças: cartão de crédito, Pix QR Code e Bolepix."""
    orders: Orders
    """Pedidos."""
    sales: Sales
    """Vendas."""
    receivables: Receivables
    """Recebíveis."""
    simulator: Simulator
    """Simulador de taxas."""

    def __init__(
        self,
        *,
        client_id: str,
        client_secret: str,
        environment: Optional[Environment] = None,
        base_url: Optional[str] = None,
        timeout: float = 30.0,
        max_retries: int = 2,
        transport: Optional[Transport] = None,
    ) -> None:
        _require_text(client_id, "client_id")
        _require_text(client_secret, "client_secret")
        self._base_url = _resolve_base_url(environment, base_url)

        if isinstance(timeout, bool) or not isinstance(timeout, (int, float)):
            raise TypeError("timeout deve ser um número (segundos).")
        if not math.isfinite(timeout) or timeout <= 0:
            raise ValueError("timeout deve ser maior que zero (segundos).")
        if isinstance(max_retries, bool) or not isinstance(max_retries, int) or max_retries < 0:
            raise ValueError("max_retries deve ser um inteiro maior ou igual a zero.")
        if transport is None:
            transport = UrllibTransport()
        elif not callable(getattr(transport, "send", None)):
            raise TypeError("transport deve ter o método send(request).")

        sender = Sender(self._base_url, float(timeout), max_retries, transport)

        # O segredo fica só neste fechamento: não vira atributo do cliente.
        def login() -> str:
            response = sender.send(
                "POST", "/v1/auth/login", body={"clientId": client_id, "clientSecret": client_secret}
            )
            token = response.get("token") if isinstance(response, dict) else None
            if not isinstance(token, str) or not token:
                raise AuthenticationError("ParceleCart não devolveu o token no login", status=200)
            return token

        requester = Requester(sender, TokenManager(login))
        self.auth = Auth(requester)
        self.payment_links = PaymentLinks(requester)
        self.charges = Charges(requester)
        self.orders = Orders(requester)
        self.sales = Sales(requester)
        self.receivables = Receivables(requester)
        self.simulator = Simulator(requester)

    @property
    def base_url(self) -> str:
        """Endereço da API usado por este cliente."""
        return self._base_url

    def __repr__(self) -> str:
        return f"ParceleCart(base_url={self._base_url!r})"


def _require_text(value: object, name: str) -> None:
    if value is None or (isinstance(value, str) and not value.strip()):
        raise ValueError(f"Informe o {name}.")
    if not isinstance(value, str):
        raise TypeError(f"{name} deve ser texto (str).")


def _resolve_base_url(environment: Optional[str], base_url: Optional[str]) -> str:
    if base_url is not None:
        if not isinstance(base_url, str) or not base_url.startswith(("http://", "https://")):
            raise ValueError("base_url deve começar com http:// ou https://.")
        return base_url.rstrip("/")
    if environment is None:
        raise ValueError("Informe o environment: 'sandbox' ou 'production'.")
    url = ENVIRONMENT_URLS.get(environment) if isinstance(environment, str) else None
    if url is None:
        raise ValueError("environment inválido: use 'sandbox' ou 'production'.")
    return url
