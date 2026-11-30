"""Cenários contra a API de verdade (sandbox ou release-v2), E01–E18.

Catálogo e regras: ``../../../scenarios/README.md``. Ficam fora do ``pytest``
padrão; rodar com::

    PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... PARCELECART_ENVIRONMENT=sandbox \\
      .venv/bin/pytest -m e2e

Sem as variáveis de ambiente, tudo aparece como pulado e nada é chamado.

Segurança:
- Produção é recusada, a não ser com ``PARCELECART_E2E_ALLOW_PRODUCTION=1``; mesmo
  assim só rodam os cenários marcados "Produção: sim" no catálogo.
- Cartão (E16, E17) e Bolepix (E18) só com ``PARCELECART_E2E_CARD=1`` /
  ``PARCELECART_E2E_BOLEPIX=1``, e nunca em produção.
- Todo pedido leva o prefixo ``SDK-E2E-PYTHON-<aaaaMMddHHmmss>``.
- Todo link criado é cancelado no fim, mesmo se um cenário falhar.
"""

import os
import re
import warnings
from datetime import datetime, timedelta, timezone, tzinfo
from typing import Any, Dict, Iterator, Optional, Set, cast

import pytest
from e2e_guard import is_production

from parcelecart import (
    AuthenticationError,
    BadRequestError,
    CreditCardChargeRequest,
    NotFoundError,
    ParceleCart,
    ParceleCartError,
    PaymentLinkRequest,
)

# ------------------------------------------------------------ configuração

ENV = os.environ
CLIENT_ID = ENV.get("PARCELECART_CLIENT_ID", "")
CLIENT_SECRET = ENV.get("PARCELECART_CLIENT_SECRET", "")
BASE_URL = ENV.get("PARCELECART_BASE_URL", "")
ENVIRONMENT = ENV.get("PARCELECART_ENVIRONMENT", "")
TARGET: Dict[str, Any] = {"base_url": BASE_URL} if BASE_URL else {"environment": ENVIRONMENT}

CONFIGURED = bool(CLIENT_ID and CLIENT_SECRET and (BASE_URL or ENVIRONMENT))
IS_PRODUCTION = is_production(ENVIRONMENT, BASE_URL)
PRODUCTION_BLOCKED = IS_PRODUCTION and ENV.get("PARCELECART_E2E_ALLOW_PRODUCTION") != "1"

ENABLED = CONFIGURED and not PRODUCTION_BLOCKED
"""Cenários que podem rodar no ambiente escolhido."""
OUTSIDE_PRODUCTION = ENABLED and not IS_PRODUCTION
"""Cenários que geram cobrança no banco ou no cartão: nunca em produção."""
CARD_ENABLED = OUTSIDE_PRODUCTION and ENV.get("PARCELECART_E2E_CARD") == "1"
BOLEPIX_ENABLED = OUTSIDE_PRODUCTION and ENV.get("PARCELECART_E2E_BOLEPIX") == "1"

if not CONFIGURED:
    SKIP_REASON = (
        "[cenários] Pulados: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e "
        "PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL)."
    )
elif PRODUCTION_BLOCKED:
    SKIP_REASON = (
        "[cenários] Produção recusada. Para rodar os cenários seguros em produção: "
        "PARCELECART_E2E_ALLOW_PRODUCTION=1."
    )
else:
    SKIP_REASON = ""

pytestmark = [pytest.mark.e2e, pytest.mark.skipif(not ENABLED, reason=SKIP_REASON)]

only_outside_production = pytest.mark.skipif(not OUTSIDE_PRODUCTION, reason="Nunca em produção.")
only_with_card = pytest.mark.skipif(
    not CARD_ENABLED, reason="Cartão desligado: PARCELECART_E2E_CARD=1 (nunca em produção)."
)
only_with_bolepix = pytest.mark.skipif(
    not BOLEPIX_ENABLED, reason="Bolepix desligado: PARCELECART_E2E_BOLEPIX=1 (nunca em produção)."
)


def _sao_paulo() -> tzinfo:
    """Fuso de São Paulo; sem base de fusos (Windows sem ``tzdata``), UTC-3 fixo (sem horário de verão)."""
    try:
        from zoneinfo import ZoneInfo

        return ZoneInfo("America/Sao_Paulo")
    except (ImportError, KeyError):
        return timezone(timedelta(hours=-3))


# "Hoje" e "amanhã" no fuso de São Paulo, no formato AAAA-MM-DD.
_NOW = datetime.now(_sao_paulo())
TODAY = _NOW.date().isoformat()
TOMORROW = (_NOW + timedelta(days=1)).date().isoformat()
WEEK_AGO = (_NOW - timedelta(days=7)).date().isoformat()
YEAR, MONTH, DAY = TODAY.split("-")

RUN_TAG = "SDK-E2E-PYTHON-" + datetime.now(timezone.utc).strftime("%Y%m%d%H%M%S")
"""Prefixo dos pedidos desta rodada, para achar no banco (hora em UTC, como no Node)."""


class _State:
    """O que um cenário passa para o seguinte."""

    link_id: Optional[str] = None
    sale_id: Optional[str] = None
    paid_card_link_id: Optional[str] = None
    open_links: Set[str] = set()


STATE = _State()


@pytest.fixture(scope="module")
def parcelecart() -> Iterator[ParceleCart]:
    """Cliente dos cenários. No fim, cancela os links que ainda estiverem abertos."""
    client = ParceleCart(client_id=CLIENT_ID, client_secret=CLIENT_SECRET, **TARGET)
    try:
        yield client
    finally:
        for link_id in sorted(STATE.open_links):
            try:
                client.payment_links.cancel(link_id)
            except ParceleCartError as error:
                warnings.warn(f"[cenários] Não consegui cancelar o link {link_id}: {error}")
        STATE.open_links.clear()


def _require(value: Optional[str], scenario: str) -> str:
    if not value:
        pytest.skip(f"Depende do {scenario}.")
    return value


# ----------------------------------------------------------------- cenários


def test_e01_valid_login(parcelecart: ParceleCart) -> None:
    response = parcelecart.auth.login({"clientId": CLIENT_ID, "clientSecret": CLIENT_SECRET})
    token = response.get("token")
    assert isinstance(token, str)
    assert len(token.split(".")) == 3


def test_e02_invalid_login() -> None:
    wrong = ParceleCart(client_id=CLIENT_ID, client_secret="segredo-invalido-cenario-e02", **TARGET)
    with pytest.raises(AuthenticationError) as caught:
        wrong.sales.list({"startDate": TODAY, "endDate": TODAY, "startTime": "00:00:00", "endTime": "23:59:59"})
    assert caught.value.status == 401


def test_e03_fee_simulator(parcelecart: ParceleCart) -> None:
    fees = parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})
    assert len(fees.get("CREDIT_CARD", [])) >= 1
    assert fees.get("DEBIT") is not None
    assert fees.get("PIX") is not None


def test_e04_create_link(parcelecart: ParceleCart) -> None:
    link = parcelecart.payment_links.create(
        {
            "valueLiquid": 100,
            "expirationDate": TOMORROW,
            "orders": [{"orderIds": [f"{RUN_TAG}-E04"], "description": "Cenário E04 do SDK"}],
            "availableLinkMethods": ["PIX_QR_CODE", "CARD"],
        }
    )
    link_id = link.get("id")
    assert link_id
    STATE.link_id = link_id
    STATE.open_links.add(link_id)
    assert re.match(r"^https?://", link.get("paymentUrl", ""))
    assert link.get("status") == "PENDENTE"


def test_e05_get_link(parcelecart: ParceleCart) -> None:
    link_id = _require(STATE.link_id, "E04")
    detail = parcelecart.payment_links.get(link_id)
    assert detail.get("id") == link_id
    assert detail.get("status") == "PENDENTE"
    codes = [code for order in detail.get("orders", []) for code in order["orderIds"]]
    assert f"{RUN_TAG}-E04" in codes


def test_e06_list_links(parcelecart: ParceleCart) -> None:
    link_id = _require(STATE.link_id, "E04")
    page = parcelecart.payment_links.list(
        {
            "dateType": "CREATION",
            "startDate": TODAY,
            "endDate": TODAY,
            "startTime": "00:00:00",
            "endTime": "23:59:59",
            "orderField": "createdAt",
            "orderOrientation": "DESC",
            "limit": 50,
        }
    )
    assert page.get("pageInfo") is not None
    ids = [edge.get("node", {}).get("id") for edge in page.get("edges", [])]
    assert link_id in ids


def test_e07_upsert_order(parcelecart: ParceleCart) -> None:
    link_id = _require(STATE.link_id, "E04")
    parcelecart.orders.upsert(
        {
            "idTypeAllocated": link_id,
            "typeAllocated": "PAYMENTS",
            "orders": [{"orderIds": [f"{RUN_TAG}-E07"], "description": "Cenário E07 do SDK"}],
        }
    )
    detail = parcelecart.payment_links.get(link_id)
    codes = [code for order in detail.get("orders", []) for code in order["orderIds"]]
    assert f"{RUN_TAG}-E07" in codes


def test_e08_cancel_link(parcelecart: ParceleCart) -> None:
    link_id = _require(STATE.link_id, "E04")
    result = parcelecart.payment_links.cancel(link_id)
    assert result.get("message")
    STATE.open_links.discard(link_id)
    detail = parcelecart.payment_links.get(link_id)
    assert detail.get("status") == "CANCELADO"


def test_e09_missing_link(parcelecart: ParceleCart) -> None:
    with pytest.raises(NotFoundError) as caught:
        parcelecart.payment_links.get("00000000-0000-4000-8000-000000000000")
    assert caught.value.status == 404


def test_e10_invalid_data(parcelecart: ParceleCart) -> None:
    invalid = cast(PaymentLinkRequest, {"valueLiquid": 100, "expirationDate": "data-invalida"})
    with pytest.raises(BadRequestError) as caught:
        parcelecart.payment_links.create(invalid)
    assert len(caught.value.messages) >= 1


@only_outside_production
def test_e11_pix_qr_code(parcelecart: ParceleCart) -> None:
    pix = parcelecart.charges.generate_pix_qr_code(
        {
            "paymentLink": {
                "expirationDate": TOMORROW,
                "valueLiquid": 100,
                "orders": [{"orderIds": [f"{RUN_TAG}-E11"]}],
            }
        }
    )
    link_id = pix.get("idPaymentLink")
    if link_id:
        STATE.open_links.add(link_id)
    assert link_id
    assert pix.get("pixQrCode", {}).get("emv")


def test_e12_list_sales(parcelecart: ParceleCart) -> None:
    page = parcelecart.sales.list(
        {"startDate": WEEK_AGO, "endDate": TODAY, "startTime": "00:00:00", "endTime": "23:59:59", "limit": 5}
    )
    assert page.get("pageInfo") is not None
    edges = page.get("edges", [])
    STATE.sale_id = edges[0].get("node", {}).get("id") if edges else None


def test_e13_get_sale(parcelecart: ParceleCart) -> None:
    sale_id = _require(STATE.sale_id, "E12 (nenhuma venda nos últimos 7 dias)")
    sale = parcelecart.sales.get(sale_id)
    assert sale.get("id") == sale_id


def test_e14_monthly_receivables(parcelecart: ParceleCart) -> None:
    days = parcelecart.receivables.get_monthly(YEAR, MONTH)
    assert isinstance(days, list)


def test_e15_daily_receivables(parcelecart: ParceleCart) -> None:
    receivables = parcelecart.receivables.get_daily(YEAR, MONTH, DAY)
    assert isinstance(receivables, dict)


@only_with_card
def test_e16_credit_card_charge(parcelecart: ParceleCart) -> None:
    request: CreditCardChargeRequest = {
        "customer": {
            "name": "Cliente Teste SDK",
            "email": "sdk-e2e@example.com",
            "document": ENV.get("PARCELECART_E2E_DOCUMENT", ""),
        },
        "payment": {"paymentMethod": "CREDIT_CARD", "installment": 1},
        "cardInfo": {
            "number": ENV.get("PARCELECART_E2E_CARD_NUMBER", ""),
            "holderName": ENV.get("PARCELECART_E2E_CARD_HOLDER", "CLIENTE TESTE"),
            "month": int(ENV.get("PARCELECART_E2E_CARD_MONTH", "12")),
            "year": int(ENV.get("PARCELECART_E2E_CARD_YEAR", str(_NOW.year + 2))),
            "cvv": ENV.get("PARCELECART_E2E_CARD_CVV", ""),
        },
        "paymentLink": {"valueBrute": 100, "orders": [{"orderIds": [f"{RUN_TAG}-E16"]}], "expirationDate": TOMORROW},
    }
    result = parcelecart.charges.pay_with_credit_card(request)
    link_id = result.get("idPaymentLink")
    if result.get("status") == "PAGO":
        STATE.paid_card_link_id = link_id
    elif link_id:
        STATE.open_links.add(link_id)
    assert link_id
    assert result.get("status") in ("PENDENTE", "PROCESSANDO", "PAGO", "CANCELADO", "ESTORNADO")


@only_with_card
def test_e17_receipt(parcelecart: ParceleCart) -> None:
    link_id = _require(STATE.paid_card_link_id, "E16 (cobrança paga)")
    receipt = parcelecart.payment_links.get_receipt_pdf(link_id)
    assert re.match(r"^https?://", receipt.get("urlPdf") or "")


@only_with_bolepix
def test_e18_bolepix(parcelecart: ParceleCart) -> None:
    result = parcelecart.charges.create_boleto_pix(
        {
            "customer": {
                "name": "Cliente Teste SDK",
                "email": "sdk-e2e@example.com",
                "document": ENV.get("PARCELECART_E2E_DOCUMENT", ""),
            },
            "payment": {
                "dueDate": TOMORROW,
                "valueLiquid": 500,
                "orders": [{"orderIds": [f"{RUN_TAG}-E18"]}],
                "showPixOnPDF": True,
                "showDocument": True,
                "showImagesBase64": False,
            },
        }
    )
    link_id = result.get("paymentLink", {}).get("paymentLinkId")
    if link_id:
        STATE.open_links.add(link_id)
    assert link_id
