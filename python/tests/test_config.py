"""Configuração do cliente: ambientes, opções inválidas e versão (U17)."""

import re
from pathlib import Path
from typing import Any, Dict

import pytest

import parcelecart
from parcelecart import ENVIRONMENT_URLS, VERSION, ParceleCart, UrllibTransport
from support import FakeTransport

PYPROJECT = Path(__file__).resolve().parents[1] / "pyproject.toml"


def test_u17_uses_the_environment_url() -> None:
    sandbox = ParceleCart(client_id="a", client_secret="b", environment="sandbox")
    production = ParceleCart(client_id="a", client_secret="b", environment="production")

    assert sandbox.base_url == "https://api-sandbox.parcelecart.com.br"
    assert production.base_url == "https://api.parcelecart.com.br"
    assert ENVIRONMENT_URLS == {
        "sandbox": "https://api-sandbox.parcelecart.com.br",
        "production": "https://api.parcelecart.com.br",
    }


def test_u17_base_url_replaces_the_environment_and_loses_trailing_slash() -> None:
    client = ParceleCart(client_id="a", client_secret="b", environment="production", base_url="http://localhost:3000/")
    assert client.base_url == "http://localhost:3000"


def test_u17_default_transport_is_the_standard_library_one() -> None:
    client = ParceleCart(client_id="a", client_secret="b", environment="sandbox")
    sender = client.sales._http._sender
    assert isinstance(sender._transport, UrllibTransport)
    assert sender._timeout == 30.0
    assert sender._max_retries == 2


@pytest.mark.parametrize(
    ("options", "error", "message"),
    [
        ({"client_id": "", "client_secret": "b", "environment": "sandbox"}, ValueError, "Informe o client_id."),
        ({"client_id": None, "client_secret": "b", "environment": "sandbox"}, ValueError, "Informe o client_id."),
        ({"client_id": 123, "client_secret": "b", "environment": "sandbox"}, TypeError, "client_id deve ser texto"),
        ({"client_id": "a", "client_secret": " ", "environment": "sandbox"}, ValueError, "Informe o client_secret."),
        ({"client_id": "a", "client_secret": "b"}, ValueError, "Informe o environment: 'sandbox' ou 'production'."),
        ({"client_id": "a", "client_secret": "b", "environment": "prod"}, ValueError, "environment inválido"),
        ({"client_id": "a", "client_secret": "b", "base_url": "api.teste"}, ValueError, "base_url"),
        ({"client_id": "a", "client_secret": "b", "environment": "sandbox", "timeout": 0}, ValueError, "timeout"),
        ({"client_id": "a", "client_secret": "b", "environment": "sandbox", "timeout": "30"}, TypeError, "timeout"),
        ({"client_id": "a", "client_secret": "b", "environment": "sandbox", "max_retries": -1}, ValueError, "max_retries"),
        ({"client_id": "a", "client_secret": "b", "environment": "sandbox", "max_retries": 1.5}, ValueError, "max_retries"),
        ({"client_id": "a", "client_secret": "b", "environment": "sandbox", "transport": object()}, TypeError, "transport"),
    ],
)
def test_u17_refuses_missing_or_invalid_options(options: Dict[str, Any], error: type, message: str) -> None:
    with pytest.raises(error, match=re.escape(message)):
        ParceleCart(**options)


def test_u17_options_are_keyword_only() -> None:
    with pytest.raises(TypeError):
        ParceleCart("a", "b", "sandbox")


def test_u17_invalid_options_never_call_the_api() -> None:
    transport = FakeTransport([])
    with pytest.raises(ValueError):
        ParceleCart(client_id="a", client_secret="", base_url="http://x", transport=transport)
    assert transport.calls == []


def test_u17_version_matches_pyproject() -> None:
    match = re.search(r'^version\s*=\s*"([^"]+)"', PYPROJECT.read_text(encoding="utf-8"), re.MULTILINE)
    assert match is not None
    assert VERSION == match.group(1) == parcelecart.__version__


def test_u17_public_api_is_exported() -> None:
    for name in parcelecart.__all__:
        assert hasattr(parcelecart, name), name
    assert "PaymentLinkRequest" in parcelecart.__all__
    assert parcelecart.PaymentLinkRequest is parcelecart.types.PaymentLinkRequest
