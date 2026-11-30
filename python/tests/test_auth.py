"""Autenticação: login automático, reaproveitamento, renovação e 401 (U01–U07)."""

import threading
import time
from concurrent.futures import ThreadPoolExecutor

import pytest

from parcelecart import VERSION, AuthenticationError, HttpResponse
from support import (
    BASE,
    CLIENT_ID,
    LOGIN,
    RENEWED,
    SECRET,
    Call,
    FakeTransport,
    card_request,
    fixture,
    json_response,
    make_client,
    make_jwt,
)


def test_u01_first_call_logs_in_and_sends_bearer() -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, fixture("payment-link-create"))])
    link = make_client(transport).payment_links.create(
        {"valueLiquid": 15075, "expirationDate": "2026-12-31", "orders": [{"orderIds": ["PEDIDO-123"]}]}
    )

    assert "/link/" in link["paymentUrl"]
    assert len(transport.calls) == 2
    login, create = transport.calls
    assert (login.method, login.url) == ("POST", f"{BASE}/v1/auth/login")
    assert login.body == {"clientId": CLIENT_ID, "clientSecret": SECRET}
    assert "Authorization" not in login.headers
    assert (create.method, create.url) == ("POST", f"{BASE}/v1/payment-link")
    assert create.headers["Authorization"] == f"Bearer {LOGIN['token']}"
    assert create.headers["User-Agent"] == f"parcelecart-sdk-python/{VERSION}"
    assert create.headers["Accept"] == "application/json"
    assert create.headers["Content-Type"] == "application/json"


def test_u01_auth_login_and_refresh_token_do_not_send_authorization() -> None:
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(200, {"newToken": RENEWED["token"], "message": "ok", "isValidRequest": True}),
        ]
    )
    parcelecart = make_client(transport)
    login = parcelecart.auth.login({"clientId": "x", "clientSecret": "y"})
    refreshed = parcelecart.auth.refresh_token({"token": LOGIN["token"]})

    assert login["token"] == LOGIN["token"]
    assert refreshed["newToken"] == RENEWED["token"]
    assert [call.path for call in transport.calls] == ["/v1/auth/login", "/v1/auth/refresh-token"]
    assert transport.calls[1].body == {"token": LOGIN["token"]}
    assert all("Authorization" not in call.headers for call in transport.calls)


def test_u02_second_call_reuses_the_token() -> None:
    cancel = fixture("payment-link-cancel")
    transport = FakeTransport([json_response(200, LOGIN), json_response(200, cancel), json_response(200, cancel)])
    parcelecart = make_client(transport)
    parcelecart.payment_links.cancel("a")
    parcelecart.payment_links.cancel("b")

    assert transport.logins() == 1
    assert transport.calls[2].headers["Authorization"] == f"Bearer {LOGIN['token']}"


def test_u03_concurrent_calls_share_a_single_login() -> None:
    workers = 8
    barrier = threading.Barrier(workers)

    def respond(call: Call) -> HttpResponse:
        if call.url.endswith("/v1/auth/login"):
            time.sleep(0.1)  # login lento: as outras threads chegam enquanto ele acontece
            return json_response(200, LOGIN)
        return json_response(200, fixture("payment-link-cancel"))

    transport = FakeTransport(respond)
    parcelecart = make_client(transport)

    def cancel(index: int) -> object:
        barrier.wait()
        return parcelecart.payment_links.cancel(f"link-{index}")

    with ThreadPoolExecutor(max_workers=workers) as pool:
        results = list(pool.map(cancel, range(workers)))

    assert len(results) == workers
    assert transport.logins() == 1
    assert len(transport.calls) == workers + 1


def test_u04_401_on_resource_logs_in_again_and_retries_once() -> None:
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(401, fixture("error-401")),
            json_response(200, RENEWED),
            json_response(201, fixture("credit-card-pay")),
        ]
    )
    result = make_client(transport).charges.pay_with_credit_card(card_request())

    assert result["status"] == "PAGO"
    assert [call.path for call in transport.calls] == [
        "/v1/auth/login",
        "/v1/payment/credit-card/pay",
        "/v1/auth/login",
        "/v1/payment/credit-card/pay",
    ]
    assert transport.calls[3].headers["Authorization"] == f"Bearer {RENEWED['token']}"


def test_u05_401_again_after_new_login_raises_without_loop() -> None:
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(401, fixture("error-401")),
            json_response(200, RENEWED),
            json_response(401, fixture("error-401")),
        ]
    )
    with pytest.raises(AuthenticationError) as caught:
        make_client(transport).sales.get("venda-1")

    assert caught.value.status == 401
    assert len(transport.calls) == 4
    # O segundo erro não arrasta o primeiro 401 junto.
    assert caught.value.__context__ is None


def test_u06_401_on_login_raises_without_loop() -> None:
    transport = FakeTransport([json_response(401, fixture("error-401"))])
    with pytest.raises(AuthenticationError) as caught:
        make_client(transport).sales.get("venda-1")

    assert caught.value.status == 401
    assert caught.value.messages == ["Credenciais inválidas"]
    assert str(caught.value) == "ParceleCart respondeu 401: Credenciais inválidas"
    assert len(transport.calls) == 1


def test_u06_login_without_token_raises_authentication_error() -> None:
    transport = FakeTransport([json_response(200, {})])
    with pytest.raises(AuthenticationError, match="não devolveu o token"):
        make_client(transport).sales.get("venda-1")
    assert len(transport.calls) == 1


def test_u07_renews_before_expiry_when_less_than_60_seconds_left() -> None:
    near_expiry = {"token": make_jwt("quase-vencendo", int(time.time()) + 30)}
    cancel = fixture("payment-link-cancel")
    transport = FakeTransport(
        [
            json_response(200, near_expiry),
            json_response(200, cancel),
            json_response(200, LOGIN),
            json_response(200, cancel),
        ]
    )
    parcelecart = make_client(transport)
    parcelecart.payment_links.cancel("a")
    parcelecart.payment_links.cancel("b")

    assert transport.logins() == 2
    assert transport.calls[1].headers["Authorization"] == f"Bearer {near_expiry['token']}"
    assert transport.calls[3].headers["Authorization"] == f"Bearer {LOGIN['token']}"


def test_u07_token_without_readable_exp_lasts_240_minutes() -> None:
    from parcelecart._token import TokenManager

    now = [1_000.0]
    logins = []

    def login() -> str:
        logins.append(1)
        return "token-sem-exp"

    tokens = TokenManager(login, now=lambda: now[0])
    tokens.get_token()
    now[0] += 240 * 60 - 61  # ainda falta mais de 60 s
    tokens.get_token()
    assert len(logins) == 1
    now[0] += 2  # agora falta menos de 60 s
    tokens.get_token()
    assert len(logins) == 2
