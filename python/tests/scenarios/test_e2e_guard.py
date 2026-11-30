"""Proteções dos cenários contra a API, testadas sem rede (rodam no `pytest` padrão)."""

import subprocess
import sys
from pathlib import Path
from typing import List

import pytest
from e2e_guard import is_production

import parcelecart._http as http_module

ROOT = Path(__file__).resolve().parents[2]


@pytest.mark.parametrize(
    ("environment", "base_url"),
    [
        ("production", ""),
        (" PRODUCTION ", ""),
        ("production", "https://api-sandbox.parcelecart.com.br"),  # environment manda, mesmo com base_url
        ("", "https://api.parcelecart.com.br"),
        ("", "https://api.parcelecart.com.br/"),
        ("", "https://api.parcelecart.com.br:443"),
        ("", "https://API.parcelecart.com.br"),
        ("", "HTTPS://API.PARCELECART.COM.BR/v1"),
        ("", "https://api.parcelecart.com.br./"),
        ("", "https://usuario:senha@api.parcelecart.com.br/"),
        ("", "  https://api.parcelecart.com.br  "),
        ("sandbox", "https://api.parcelecart.com.br"),
        ("", "http://[::1"),  # URL ilegível: na dúvida, é produção
        ("", "nada-de-url"),  # sem host: na dúvida, é produção
    ],
)
def test_production_guard_recognizes_production(environment: str, base_url: str) -> None:
    assert is_production(environment, base_url) is True


@pytest.mark.parametrize(
    ("environment", "base_url"),
    [
        ("sandbox", ""),
        ("", "https://api-sandbox.parcelecart.com.br"),
        ("", "https://api-sandbox.parcelecart.com.br:443/"),
        ("", "http://127.0.0.1:3000"),
        ("", "https://release-v2.parcelecart.com.br"),
        ("", "https://api.parcelecart.com.br.exemplo.com"),
        ("", "https://notapi.parcelecart.com.br"),
        ("", ""),
    ],
)
def test_production_guard_lets_other_hosts_through(environment: str, base_url: str) -> None:
    assert is_production(environment, base_url) is False


@pytest.mark.e2e
def test_e2e_runs_keep_the_real_retry_sleep(sleeps: List[float]) -> None:
    """Com a marca ``e2e``, a espera entre retentativas não é trocada (não martela a API)."""
    assert getattr(http_module._sleep, "__module__", None) == "parcelecart._http"
    assert http_module._sleep.__qualname__ == "_sleep"


def test_unit_tests_stub_the_retry_sleep(sleeps: List[float]) -> None:
    http_module._sleep(0.5)
    assert sleeps == [0.5]


def test_e2e_marker_is_not_stubbed_when_running_pytest_m_e2e() -> None:
    target = "tests/scenarios/test_e2e_guard.py::test_e2e_runs_keep_the_real_retry_sleep"
    result = subprocess.run(
        [sys.executable, "-m", "pytest", "-m", "e2e", "-q", "-p", "no:cacheprovider", target],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )
    assert result.returncode == 0, result.stdout + result.stderr
    assert "1 passed" in result.stdout
