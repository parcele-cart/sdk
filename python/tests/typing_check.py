"""Teste de tipos (U18): este arquivo não roda, só é conferido pelo mypy.

    mypy --strict --warn-unused-ignores src/parcelecart tests/typing_check.py

Cada ``# type: ignore[<código>]`` prova que o mypy recusa um envio ou um uso
errado (o equivalente ao ``@ts-expect-error`` do TypeScript). Se a tipagem
ficar frouxa, a linha deixa de dar erro, o ``ignore`` sobra e o
``--warn-unused-ignores`` quebra a conferência.
"""

from typing import List, Optional

from parcelecart import (
    BadRequestError,
    CreditCardChargeRequest,
    CreditCardChargeResult,
    FeeSimulationResult,
    ListPaymentLinksParams,
    ParceleCart,
    ParceleCartError,
    PaymentLink,
    PaymentLinkDetail,
    PaymentLinkRequest,
    PaymentLinkStatus,
    ReceivableMonthly,
)
from parcelecart.types import OrderInput, PixQrCodeResult


def envio(parcelecart: ParceleCart) -> None:
    # Envio certo passa.
    parcelecart.payment_links.create(
        {
            "valueLiquid": 15075,
            "expirationDate": "2026-12-31",
            "orders": [{"orderIds": ["PEDIDO-1"]}],
            "availableLinkMethods": ["CARD", "PIX_QR_CODE"],
        }
    )

    # Falta `orders`, que é obrigatório.
    parcelecart.payment_links.create({"valueLiquid": 100, "expirationDate": "2026-12-31"})  # type: ignore[typeddict-item]

    # Valor em texto: a API espera número (centavos).
    parcelecart.payment_links.create({"valueLiquid": "100", "expirationDate": "2026-12-31", "orders": []})  # type: ignore[typeddict-item]

    # Método de pagamento que não existe.
    parcelecart.payment_links.create(
        {
            "valueLiquid": 100,
            "expirationDate": "2026-12-31",
            "orders": [],
            "availableLinkMethods": ["DINHEIRO"],  # type: ignore[list-item]
        }
    )

    # Campo que não existe no contrato.
    parcelecart.payment_links.create({"valueLiquid": 100, "expirationDate": "2026-12-31", "orders": [], "desconto": 10})  # type: ignore[typeddict-unknown-key]

    # Chave com outro nome (snake_case): o SDK não renomeia nada.
    parcelecart.payment_links.create({"value_liquid": 100, "expirationDate": "2026-12-31", "orders": []})  # type: ignore[typeddict-unknown-key, typeddict-item]

    # Pedido sem `orderIds`, que é obrigatório.
    order: OrderInput = {"description": "sem códigos"}  # type: ignore[typeddict-item]
    del order

    card: CreditCardChargeRequest = {
        "customer": {"name": "Cliente", "email": "cliente@exemplo.com", "document": "00000000000"},
        # Esta rota só aceita CREDIT_CARD.
        "payment": {"paymentMethod": "PIX", "installment": 1},  # type: ignore[typeddict-item]
        "cardInfo": {"number": "4111111111111111", "holderName": "CLIENTE", "month": 12, "year": 2030, "cvv": "123"},
        "paymentLink": {"valueBrute": 100, "orders": [], "expirationDate": "2026-12-31"},
    }
    del card

    # Cartão sem o CVV.
    parcelecart.charges.pay_with_credit_card(
        {
            "customer": {"name": "Cliente", "email": "cliente@exemplo.com", "document": "00000000000"},
            "payment": {"paymentMethod": "CREDIT_CARD", "installment": 1},
            "cardInfo": {"number": "4111111111111111", "holderName": "CLIENTE", "month": 12, "year": 2030},  # type: ignore[typeddict-item]
            "paymentLink": {"valueBrute": 100, "orders": [], "expirationDate": "2026-12-31"},
        }
    )

    # A listagem exige o período e o tipo de data.
    parcelecart.payment_links.list({"startDate": "2026-09-01"})  # type: ignore[typeddict-item]

    # Filtro opcional aceita None (fica fora da URL), mas não um status que não existe.
    params: ListPaymentLinksParams = {
        "dateType": "CREATION",
        "startDate": "2026-09-01",
        "endDate": "2026-09-30",
        "startTime": "00:00:00",
        "endTime": "23:59:59",
        "status": None,
    }
    params["status"] = "APROVADO"  # type: ignore[typeddict-item]
    parcelecart.payment_links.list(params)

    # Alvo inválido: só PAYMENTS ou SALES.
    parcelecart.orders.upsert({"idTypeAllocated": "link-1", "typeAllocated": "LINK", "orders": []})  # type: ignore[typeddict-item]

    # typeOut é obrigatório.
    parcelecart.simulator.consult_payment_fees({"value": 10000})  # type: ignore[typeddict-item]

    # Recebíveis: número inteiro ou texto, nunca float.
    parcelecart.receivables.get_daily(2026, 9, 2)
    parcelecart.receivables.get_monthly("2026", "09")
    parcelecart.receivables.get_monthly(2026.0, 9)  # type: ignore[arg-type]

    # Id do link é texto.
    parcelecart.payment_links.get(123)  # type: ignore[arg-type]

    # Ambiente: só 'sandbox' ou 'production'.
    ParceleCart(client_id="a", client_secret="b", environment="prod")  # type: ignore[arg-type]

    # As opções do cliente são só por nome.
    ParceleCart("a", "b", "sandbox")  # type: ignore[misc]


def resposta(parcelecart: ParceleCart, request: PaymentLinkRequest) -> None:
    link: PaymentLink = parcelecart.payment_links.create(request)

    # O status é uma lista fechada de valores.
    status: Optional[PaymentLinkStatus] = link.get("status")
    if status == "PAGO" or status == "CANCELADO":
        pass
    if link.get("status") == "APROVADO":  # type: ignore[comparison-overlap]
        pass

    # O id é texto, não número.
    link_id: int = link["id"]  # type: ignore[assignment]
    del link_id

    # A resposta é um dicionário com as chaves da API, não um objeto.
    link.paymentUrl  # type: ignore[attr-defined]

    # Chave que não existe na resposta.
    link["payment_url"]  # type: ignore[typeddict-item]

    detail: PaymentLinkDetail = parcelecart.payment_links.get("link-1")
    # Pedidos e tentativas vêm tipados.
    codes: List[str] = [code.upper() for order in detail.get("orders", []) for code in order["orderIds"]]
    del codes
    for attempt in detail.get("payments", []):
        kind: Optional[str] = attempt.get("type")
        del kind
    url: Optional[str] = detail.get("pixRedirectUrl")  # pode vir null
    del url

    charge: CreditCardChargeResult = parcelecart.charges.pay_with_credit_card({})  # type: ignore[typeddict-item]
    # Status de cobrança que não existe.
    if charge.get("status") == "RECUSADO":  # type: ignore[comparison-overlap]
        pass

    pix: PixQrCodeResult = parcelecart.charges.generate_pix_qr_code(
        {"paymentLink": {"expirationDate": "2026-12-31", "valueLiquid": 100}}
    )
    copia_e_cola: Optional[str] = pix.get("pixQrCode", {}).get("emv")
    del copia_e_cola

    month: ReceivableMonthly = parcelecart.receivables.get_monthly(2026, 12)
    lines: List[str] = [f"{day.get('day')}: {day.get('value')}" for day in month]
    del lines

    fees: FeeSimulationResult = parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})
    installments: List[Optional[int]] = [condition.get("installment") for condition in fees.get("CREDIT_CARD", [])]
    del installments

    # upsert não devolve nada.
    nothing = parcelecart.orders.upsert({"idTypeAllocated": "x", "typeAllocated": "SALES"})  # type: ignore[func-returns-value]
    del nothing


def erros(parcelecart: ParceleCart) -> None:
    try:
        parcelecart.sales.get("venda-1")
    except BadRequestError as error:
        messages: List[str] = error.messages
        status: int = error.status
        del messages, status
    except ParceleCartError as error:
        path: Optional[str] = error.path
        wrong: str = error.status  # type: ignore[assignment]
        del path, wrong
