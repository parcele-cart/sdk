"""SDK oficial da API da ParceleCart para Python.

Links de pagamento, cobranças (cartão, Pix e Bolepix), pedidos, vendas,
recebíveis e simulador de taxas. Documentação da API:
https://docs.parcelecart.com.br

Exemplo::

    import os
    from parcelecart import ParceleCart

    parcelecart = ParceleCart(
        client_id=os.environ["PARCELECART_CLIENT_ID"],
        client_secret=os.environ["PARCELECART_CLIENT_SECRET"],
        environment="sandbox",
    )
    link = parcelecart.payment_links.create({
        "valueLiquid": 15075,  # R$ 150,75 em centavos
        "expirationDate": "2026-12-31",
        "orders": [{"orderIds": ["PEDIDO-123"]}],
    })
    print(link.get("paymentUrl"))

Os tipos de envio e de resposta ficam em :mod:`parcelecart.types` e também
podem ser importados daqui (``from parcelecart import PaymentLinkRequest``).
"""

from . import types
from ._client import ENVIRONMENT_URLS, Environment, ParceleCart
from ._errors import (
    AuthenticationError,
    BadRequestError,
    NotFoundError,
    ParceleCartConnectionError,
    ParceleCartError,
)
from ._transport import HttpRequest, HttpResponse, Transport, UrllibTransport
from ._version import VERSION
from .resources import Auth, Charges, Orders, PaymentLinks, Receivables, Sales, Simulator
from .types import *  # noqa: F401,F403  (tipos gerados de openapi.json)

__version__ = VERSION

__all__ = [
    "ENVIRONMENT_URLS",
    "VERSION",
    "Auth",
    "AuthenticationError",
    "BadRequestError",
    "Charges",
    "Environment",
    "HttpRequest",
    "HttpResponse",
    "NotFoundError",
    "Orders",
    "ParceleCart",
    "ParceleCartConnectionError",
    "ParceleCartError",
    "PaymentLinks",
    "Receivables",
    "Sales",
    "Simulator",
    "Transport",
    "UrllibTransport",
    "types",
]
__all__ += types.__all__
