"""Erros: classes por status, mensagens da API e dados sensíveis fora dos erros (U08, U09, U16)."""

import pickle
import pprint
import traceback
from decimal import Decimal

import pytest

from parcelecart import (
    BadRequestError,
    NotFoundError,
    ParceleCartConnectionError,
    ParceleCartError,
)
from support import (
    LOGIN,
    SECRET,
    FakeTransport,
    card_request,
    fixture,
    json_response,
    make_client,
    text_response,
)


def test_u08_400_becomes_bad_request_error_with_api_messages() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(400, fixture("error-400"))])
    with pytest.raises(BadRequestError) as caught:
        make_client(transport).payment_links.create({"valueLiquid": 0, "expirationDate": "x", "orders": []})

    error = caught.value
    assert isinstance(error, ParceleCartError)
    assert error.status == 400
    assert error.messages == fixture("error-400")["message"]
    assert error.path == "/v1/payment-link"
    assert error.body == fixture("error-400")
    assert str(error) == (
        "ParceleCart respondeu 400: valueLiquid deve ser maior que zero; "
        "expirationDate deve estar no formato AAAA-MM-DD"
    )


def test_u08_accepts_plain_text_message_and_non_json_body() -> None:
    upsert = {"idTypeAllocated": "x", "typeAllocated": "PAYMENTS", "orders": []}
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(500, {"message": "Erro interno"}),
            text_response(500, "<html>Bad Gateway</html>"),
        ]
    )
    parcelecart = make_client(transport, max_retries=0)

    with pytest.raises(ParceleCartError) as first:
        parcelecart.orders.upsert(upsert)
    with pytest.raises(ParceleCartError) as second:
        parcelecart.orders.upsert(upsert)

    assert type(first.value) is ParceleCartError
    assert first.value.messages == ["Erro interno"]
    assert str(first.value) == "ParceleCart respondeu 500: Erro interno"
    assert second.value.status == 500
    assert second.value.messages == ["<html>Bad Gateway</html>"]


def test_u08_2xx_that_is_not_json_raises_parcelecart_error_without_the_body() -> None:
    transport = FakeTransport([json_response(200, LOGIN), text_response(200, "ok-texto-solto")])
    with pytest.raises(ParceleCartError, match="corpo que não é JSON") as caught:
        make_client(transport).sales.get("venda-1")
    assert caught.value.status == 200
    assert caught.value.body is None
    assert caught.value.messages == []
    for dump in _dumps(caught.value):
        assert "ok-texto-solto" not in dump


def test_u16_login_answering_2xx_text_does_not_leak_the_token() -> None:
    leaked = f"token={LOGIN['token']}"
    transport = FakeTransport([text_response(200, leaked)])
    with pytest.raises(ParceleCartError, match="corpo que não é JSON") as caught:
        make_client(transport).sales.get("venda-1")
    assert caught.value.body is None
    for dump in _dumps(caught.value):
        assert LOGIN["token"] not in dump


def test_u08_error_without_messages_has_short_message() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(500)])
    with pytest.raises(ParceleCartError) as caught:
        make_client(transport, max_retries=0).sales.get("venda-1")
    assert str(caught.value) == "ParceleCart respondeu 500"
    assert caught.value.messages == []


def test_u08_errors_survive_pickle() -> None:
    error = BadRequestError("ParceleCart respondeu 400: x", status=400, messages=["x"], path="/v1/x", body={"a": 1})
    copy = pickle.loads(pickle.dumps(error))
    assert type(copy) is BadRequestError
    assert (copy.status, copy.messages, copy.path, copy.body, str(copy)) == (400, ["x"], "/v1/x", {"a": 1}, str(error))


def test_u09_404_becomes_not_found_error() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(404, fixture("error-404"))])
    with pytest.raises(NotFoundError) as caught:
        make_client(transport).payment_links.get("inexistente")
    assert caught.value.status == 404
    assert caught.value.messages == ["Link de pagamento não encontrado"]


def _dumps(error: BaseException) -> list:
    return [
        str(error),
        repr(error),
        repr(error.args),
        pprint.pformat(vars(error)),
        "".join(traceback.format_exception(type(error), error, error.__traceback__)),
    ]


@pytest.mark.parametrize(
    "responses",
    [
        pytest.param([json_response(200, LOGIN), json_response(400, fixture("error-400"))], id="400"),
        pytest.param([json_response(200, LOGIN), json_response(503, {"message": "indisponível"})], id="503"),
        pytest.param([json_response(200, LOGIN), ConnectionError("rede fora")], id="rede"),
    ],
)
def test_u16_card_number_cvv_and_secret_never_appear_in_the_error(responses: list) -> None:
    transport = FakeTransport(responses)
    with pytest.raises(ParceleCartError) as caught:
        make_client(transport).charges.pay_with_credit_card(card_request())

    for dump in _dumps(caught.value):
        assert "4111111111111111" not in dump
        assert "CLIENTE TESTE" not in dump
        assert SECRET not in dump
        assert LOGIN["token"] not in dump
    for dump in _dumps(caught.value)[:4]:  # o traceback tem números de linha; o CVV é conferido no resto
        assert "123" not in dump


def test_u16_secret_and_token_do_not_appear_when_inspecting_the_client() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, fixture("payment-link-cancel"))])
    parcelecart = make_client(transport)
    parcelecart.payment_links.cancel("a")

    dumps = [repr(parcelecart), str(parcelecart), pprint.pformat(vars(parcelecart))]
    for resource in vars(parcelecart).values():
        dumps.append(repr(resource))
    dumps.append(repr(parcelecart.payment_links._http))
    dumps.append(repr(parcelecart.payment_links._http._tokens))
    for dump in dumps:
        assert SECRET not in dump
        assert LOGIN["token"] not in dump


def test_u16_request_repr_hides_headers_and_body() -> None:
    transport = FakeTransport([json_response(200, LOGIN), ConnectionError("rede fora")])
    with pytest.raises(ParceleCartConnectionError):
        make_client(transport).charges.pay_with_credit_card(card_request())

    from parcelecart import HttpRequest

    request = HttpRequest(
        method="POST",
        url="https://api.teste.local/v1/payment/credit-card/pay",
        headers={"Authorization": f"Bearer {LOGIN['token']}"},
        body=b'{"cardInfo":{"number":"4111111111111111"}}',
        timeout=30.0,
    )
    assert LOGIN["token"] not in repr(request)
    assert "4111111111111111" not in repr(request)


def test_u16_lone_surrogate_in_card_data_is_sent_as_ascii_json() -> None:
    request = card_request()
    request["cardInfo"]["holderName"] = "CLIENTE \ud800 TESTE"  # caractere inválido em UTF-8
    transport = FakeTransport([json_response(200, LOGIN), json_response(201, fixture("credit-card-pay"))])
    result = make_client(transport).charges.pay_with_credit_card(request)

    assert result["status"] == "PAGO"
    raw = transport.calls[1].raw_body or b""
    assert raw.isascii()
    assert transport.calls[1].body["cardInfo"]["holderName"] == "CLIENTE \ud800 TESTE"


@pytest.mark.parametrize(
    ("bad_value", "error_type"),
    [(Decimal("100.00"), TypeError), (float("nan"), ValueError), ({1, 2}, TypeError)],
)
def test_u16_body_that_is_not_json_fails_without_the_card_data(bad_value: object, error_type: type) -> None:
    request = card_request()
    request["paymentLink"]["valueBrute"] = bad_value
    transport = FakeTransport([json_response(200, LOGIN)])
    with pytest.raises(error_type, match="O corpo da requisição não pode ser enviado como JSON") as caught:
        make_client(transport).charges.pay_with_credit_card(request)

    assert caught.value.__cause__ is None and caught.value.__suppress_context__  # raise ... from None
    for dump in _dumps(caught.value):
        assert "4111111111111111" not in dump
        assert "CLIENTE TESTE" not in dump
    assert len(transport.calls) == 1  # só o login; a cobrança nem saiu
