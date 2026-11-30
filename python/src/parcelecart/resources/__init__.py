"""Recursos da API, um por grupo de rotas."""

from .auth import Auth
from .charges import Charges
from .orders import Orders
from .payment_links import PaymentLinks
from .receivables import Receivables
from .sales import Sales
from .simulator import Simulator

__all__ = ["Auth", "Charges", "Orders", "PaymentLinks", "Receivables", "Sales", "Simulator"]
