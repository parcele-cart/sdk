"""Retentativas: só GET, em rede fora, 429, 502, 503 e 504 (U10–U12)."""

import socket
from typing import List

import pytest

from parcelecart import ParceleCartConnectionError, ParceleCartError
from support import LOGIN, FakeTransport, card_request, fixture, json_response, make_client


def test_u10_get_is_retried_on_503(sleeps: List[float]) -> None:
    transport = FakeTransport(
        [
            json_response(200, LOGIN),
            json_response(503, {"message": "indisponível"}),
            json_response(200, fixture("receivable-monthly")),
        ]
    )
    days = make_client(transport, max_retries=1).receivables.get_monthly(2026, 12)

    assert len(days) == 2
    assert days[0]["value"] == "R$ 1.250,00"
    assert len(transport.calls) == 3
    assert len(sleeps) == 1
    assert 0.4 <= sleeps[0] <= 0.6  # 0,5 s com variação de ±20%


@pytest.mark.parametrize("status", [429, 502, 503, 504])
def test_u10_get_retries_up_to_max_retries_then_raises(status: int, sleeps: List[float]) -> None:
    unavailable = json_response(status, {"message": "tente depois"})
    transport = FakeTransport([json_response(200, LOGIN), unavailable, unavailable, unavailable])
    with pytest.raises(ParceleCartError) as caught:
        make_client(transport).sales.get("venda-1")

    assert caught.value.status == status
    assert len(transport.calls) == 4  # login + 1 tentativa + 2 repetições (padrão)
    assert len(sleeps) == 2
    assert 0.4 <= sleeps[0] <= 0.6
    assert 0.8 <= sleeps[1] <= 1.2


def test_u10_get_is_not_retried_on_500(sleeps: List[float]) -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(500, {"message": "erro"})])
    with pytest.raises(ParceleCartError):
        make_client(transport).sales.get("venda-1")
    assert len(transport.calls) == 2
    assert sleeps == []


def test_u11_post_is_not_retried_on_503(sleeps: List[float]) -> None:
    transport = FakeTransport([json_response(200, LOGIN), json_response(503, {"message": "indisponível"})])
    with pytest.raises(ParceleCartError) as caught:
        make_client(transport, max_retries=2).charges.pay_with_credit_card(card_request())

    assert caught.value.status == 503
    assert len(transport.calls) == 2
    assert sleeps == []


def test_u11_post_is_not_retried_on_network_failure() -> None:
    transport = FakeTransport([json_response(200, LOGIN), ConnectionError("rede fora")])
    with pytest.raises(ParceleCartConnectionError):
        make_client(transport, max_retries=2).charges.pay_with_credit_card(card_request())
    assert len(transport.calls) == 2


def test_u12_network_failure_retries_get_then_raises_connection_error() -> None:
    transport = FakeTransport([json_response(200, LOGIN), ConnectionError("rede fora"), ConnectionError("rede fora")])
    with pytest.raises(ParceleCartConnectionError) as caught:
        make_client(transport, max_retries=1).sales.get("venda-1")

    error = caught.value
    assert isinstance(error, ParceleCartError)
    assert error.status == 0
    assert error.messages == []
    assert str(error) == "Não foi possível conectar à ParceleCart: rede fora"
    assert isinstance(error.__cause__, ConnectionError)
    assert len(transport.calls) == 3


@pytest.mark.parametrize("timeout_error", [socket.timeout("timed out"), TimeoutError("timed out")])
def test_u12_timeout_becomes_connection_error(timeout_error: OSError) -> None:
    transport = FakeTransport([json_response(200, LOGIN), timeout_error])
    with pytest.raises(ParceleCartConnectionError) as caught:
        make_client(transport, timeout=0.05, max_retries=0).sales.get("venda-1")

    assert caught.value.status == 0
    assert str(caught.value) == "Sem resposta da ParceleCart em 0.05 s"
    assert transport.calls[1].timeout == 0.05


def test_u12_network_failure_on_login_is_connection_error() -> None:
    transport = FakeTransport([ConnectionRefusedError(61, "Connection refused")])
    with pytest.raises(ParceleCartConnectionError, match="Não foi possível conectar à ParceleCart"):
        make_client(transport).sales.get("venda-1")
    assert len(transport.calls) == 1
