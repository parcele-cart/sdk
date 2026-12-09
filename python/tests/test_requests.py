"""Montagem das requisições: consulta, caminho, recebíveis e pedidos (U13–U15, U17)."""

import urllib.parse
from typing import Any, Callable, List

import pytest

from support import BASE, LOGIN, FakeTransport, card_request, fixture, json_response, make_client


def test_u13_query_params_keep_api_names_and_drop_empty_values() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, fixture("payment-link-list"))])
    page = make_client(transport).payment_links.list(
        {
            "dateType": "CREATION",
            "startDate": "2026-09-01",
            "endDate": "2026-09-30",
            "startTime": "00:00:00",
            "endTime": "23:59:59",
            "page": 2,
            "status": None,
            "order": "",
        }
    )

    assert page["edges"][0]["node"]["status"] == "PENDENTE"
    url = urllib.parse.urlsplit(transport.calls[1].url)
    assert transport.calls[1].method == "GET"
    assert url.path == "/v1/payment-link/list"
    assert dict(urllib.parse.parse_qsl(url.query)) == {
        "dateType": "CREATION",
        "startDate": "2026-09-01",
        "endDate": "2026-09-30",
        "startTime": "00:00:00",
        "endTime": "23:59:59",
        "page": "2",
    }
    assert transport.calls[1].raw_body is None
    assert "Content-Type" not in transport.calls[1].headers


def test_u13_sales_list_encodes_accented_values() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {"pageInfo": {}, "edges": []})])
    make_client(transport).sales.list(
        {
            "startDate": "2026-09-01",
            "endDate": "2026-09-30",
            "startTime": "00:00:00",
            "endTime": "23:59:59",
            "typeOfPayment": "Crédito à Vista",
            "brand": "ELO DÉBITO",
            "installment": 3,
        }
    )
    query = dict(urllib.parse.parse_qsl(urllib.parse.urlsplit(transport.calls[1].url).query))
    assert query["typeOfPayment"] == "Crédito à Vista"
    assert query["brand"] == "ELO DÉBITO"
    assert query["installment"] == "3"


def test_u13_path_params_are_url_encoded() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {}), json_response(200, {})])
    parcelecart = make_client(transport)
    parcelecart.payment_links.get("a/b c")
    parcelecart.payment_links.get_receipt_pdf(" link?1 ")

    assert transport.calls[1].url == f"{BASE}/v1/payment-link/a%2Fb%20c"
    assert transport.calls[2].url == f"{BASE}/v1/payment-link/receipt-pdf/link%3F1"


def test_u13_cancel_sends_no_body_nor_content_type() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, fixture("payment-link-cancel"))])
    result = make_client(transport).payment_links.cancel("link-1")

    assert "cancelado" in result["message"]
    call = transport.calls[1]
    assert (call.method, call.url) == ("POST", f"{BASE}/v1/payment-link/cancel/link-1")
    assert call.raw_body is None
    assert "Content-Type" not in call.headers


@pytest.mark.parametrize(
    ("method", "args", "expected"),
    [
        ("create_boleto_pix", ({"customer": {}, "payment": {}},), "/v1/payment-link/add-payment-boleto-pix"),
        ("generate_pix_qr_code", ({"paymentLink": {}},), "/v1/payment/pix-qrcode/generate"),
        ("pay_with_credit_card", ({"customer": {}},), "/v1/payment/credit-card/pay"),
    ],
)
def test_u13_charges_routes(method: str, args: tuple, expected: str) -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {})])
    getattr(make_client(transport).charges, method)(*args)
    assert (transport.calls[1].method, transport.calls[1].path) == ("POST", expected)
    assert transport.calls[1].body == args[0]


def test_u13_sales_get_and_simulator_routes() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {"id": "v-1"}), json_response(200, {})])
    parcelecart = make_client(transport)
    sale = parcelecart.sales.get("v-1")
    parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})

    assert sale["id"] == "v-1"
    assert (transport.calls[1].method, transport.calls[1].path) == ("GET", "/v1/sale/v-1")
    assert (transport.calls[2].method, transport.calls[2].path) == ("POST", "/v1/simulator/consult-payment-fees")
    assert transport.calls[2].body == {"value": 10000, "typeOut": "CENTS"}


def test_u14_receivables_numbers_get_two_digits_text_passes_as_is() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {}), json_response(200, [])])
    parcelecart = make_client(transport)
    parcelecart.receivables.get_daily(2026, 9, 2)
    parcelecart.receivables.get_monthly("2026", "11")

    assert transport.calls[1].url == f"{BASE}/v1/receivable/date/2026/09/02"
    assert transport.calls[2].url == f"{BASE}/v1/receivable/2026/11"


def test_u15_orders_upsert_sends_json_and_accepts_empty_body() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200)])
    body = {
        "idTypeAllocated": "link-1",
        "typeAllocated": "PAYMENTS",
        "orders": [{"orderIds": ["PEDIDO-1"], "description": "Pedido de teste"}],
    }
    result = make_client(transport).orders.upsert(body)

    assert result is None
    assert (transport.calls[1].method, transport.calls[1].path) == ("POST", "/v1/order")
    assert transport.calls[1].body == body
    assert transport.calls[1].headers["Content-Type"] == "application/json"


def test_u15_body_is_ascii_json_and_keeps_accents() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200)])
    orders = [{"orderIds": ["Pedido-ção"], "description": "Café"}]
    make_client(transport).orders.upsert({"idTypeAllocated": "x", "typeAllocated": "SALES", "orders": orders})

    raw = transport.calls[1].raw_body or b""
    assert raw.isascii()
    assert b"Pedido-\\u00e7\\u00e3o" in raw
    assert transport.calls[1].body["orders"] == orders


@pytest.mark.parametrize(
    ("call", "message"),
    [
        (lambda c: c.sales.get("  "), "Informe o id da venda."),
        (lambda c: c.payment_links.get(""), "Informe o id do link de pagamento."),
        (lambda c: c.payment_links.cancel(" "), "Informe o id do link de pagamento."),
        (lambda c: c.receivables.get_daily(2026, "", 1), "Informe o mês."),
    ],
)
def test_u17_empty_path_params_are_refused_before_calling_the_api(call: Callable[[Any], Any], message: str) -> None:
    transport = FakeTransport([])
    with pytest.raises(ValueError, match=message):
        call(make_client(transport))
    assert transport.calls == []


@pytest.mark.parametrize("segment", [".", "..", " .. ", " . "])
def test_u17_dot_segments_are_refused_so_ids_cannot_rewrite_the_route(segment: str) -> None:
    transport = FakeTransport([])
    parcelecart = make_client(transport)
    calls: List[Callable[[], Any]] = [
        lambda: parcelecart.payment_links.get(segment),
        lambda: parcelecart.payment_links.get_receipt_pdf(segment),
        lambda: parcelecart.payment_links.cancel(segment),
        lambda: parcelecart.sales.get(segment),
        lambda: parcelecart.receivables.get_daily(2026, segment, 1),
        lambda: parcelecart.receivables.get_monthly(segment, 9),
    ]
    for call in calls:
        with pytest.raises(ValueError, match=r"^Informe .*: '\.' e '\.\.' não são aceitos\.$"):
            call()
    assert transport.calls == []


def test_u13_ids_with_dots_inside_are_still_accepted() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, {}), json_response(200, {})])
    parcelecart = make_client(transport)
    parcelecart.sales.get("a..b")
    parcelecart.sales.get("...")
    assert [call.path for call in transport.calls[1:]] == ["/v1/sale/a..b", "/v1/sale/..."]


def test_u17_wrong_path_param_type_is_refused() -> None:
    transport = FakeTransport([])
    with pytest.raises(TypeError):
        make_client(transport).sales.get(None)
    with pytest.raises(TypeError):
        make_client(transport).receivables.get_monthly(2026.0, 9)
    assert transport.calls == []


def test_u15_fee_payer_is_optional_sent_as_given_and_left_out_without_it() -> None:
    paid = dict(fixture("credit-card-pay"), feePayer="ESTABLISHMENT")
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(200, paid),
            json_response(200, fixture("credit-card-pay")),
            json_response(200, {}),
            json_response(200, {}),
        ]
    )
    parcelecart = make_client(transport)
    request = card_request()
    request["payment"] = dict(request["payment"], feePayer="ESTABLISHMENT")
    result = parcelecart.charges.pay_with_credit_card(request)
    parcelecart.charges.pay_with_credit_card(card_request())
    parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS", "feePayer": "CUSTOMER"})
    parcelecart.simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})

    assert result["feePayer"] == "ESTABLISHMENT"
    assert transport.calls[1].body["payment"]["feePayer"] == "ESTABLISHMENT"
    assert "feePayer" not in transport.calls[2].body["payment"]
    assert transport.calls[3].body == {"value": 10000, "typeOut": "CENTS", "feePayer": "CUSTOMER"}
    assert "feePayer" not in transport.calls[4].body
