"""Exemplo: login e criação de um link de pagamento.

Rodar (de dentro de ``python/``, com o SDK instalado ou com ``PYTHONPATH=src``)::

    PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... python examples/criar_link.py

Usa o sandbox; para outro endereço, defina PARCELECART_BASE_URL.
"""

import os
import sys

from parcelecart import AuthenticationError, BadRequestError, ParceleCart


def main() -> int:
    client_id = os.environ.get("PARCELECART_CLIENT_ID", "")
    client_secret = os.environ.get("PARCELECART_CLIENT_SECRET", "")
    base_url = os.environ.get("PARCELECART_BASE_URL")

    if base_url:
        parcelecart = ParceleCart(client_id=client_id, client_secret=client_secret, base_url=base_url)
    else:
        parcelecart = ParceleCart(client_id=client_id, client_secret=client_secret, environment="sandbox")

    try:
        # 1. Login: opcional. O SDK já faz sozinho na primeira chamada; aqui só para mostrar.
        token = parcelecart.auth.login({"clientId": client_id, "clientSecret": client_secret}).get("token", "")
        print("1. Login ok. Token começa com:", token[:12] + "…")

        # 2. Criar o link de pagamento (cobrança).
        link = parcelecart.payment_links.create(
            {
                "valueLiquid": 15075,  # R$ 150,75, em centavos
                "expirationDate": "2026-12-31",
                "orders": [{"orderIds": ["PEDIDO-123"], "description": "Exemplo do SDK"}],
                "availableLinkMethods": ["PIX_QR_CODE", "CARD"],
            }
        )

        print("2. Link criado:")
        print("   id:        ", link.get("id"))
        print("   status:    ", link.get("status"))
        print("   valor (R$):", link.get("valueLiquid"))
        print("   vence em:  ", link.get("expirationDate"))
        print("   pagar em:  ", link.get("paymentUrl"))
        return 0
    except AuthenticationError as error:
        print("Credenciais recusadas:", error.messages, file=sys.stderr)
    except BadRequestError as error:
        print("Dados recusados:", error.messages, file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
