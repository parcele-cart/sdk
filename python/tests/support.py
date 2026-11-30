"""Utilidades dos testes sem rede: transporte falso, respostas de ``fixtures/`` e JWT falso."""

import base64
import json
import threading
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any, Callable, Dict, List, Optional, Sequence, Union

from parcelecart import HttpRequest, HttpResponse, ParceleCart

FIXTURES = Path(__file__).resolve().parents[2] / "fixtures"
BASE = "https://api.teste.local"
SECRET = "segredo-de-teste-123"
CLIENT_ID = "cliente-teste"


def fixture(name: str) -> Any:
    """Lê ``fixtures/<name>.json`` (as mesmas respostas de todas as linguagens)."""
    return json.loads((FIXTURES / f"{name}.json").read_text(encoding="utf-8"))


LOGIN = fixture("auth-login")
RENEWED = fixture("auth-login-renewed")


@dataclass
class Call:
    """Uma chamada que chegou ao transporte falso."""

    method: str
    url: str
    headers: Dict[str, str]
    body: Any = None
    raw_body: Optional[bytes] = None
    timeout: float = 0.0

    @property
    def path(self) -> str:
        return self.url.replace(BASE, "")


Responder = Union[HttpResponse, BaseException, Callable[[Call], HttpResponse]]


def json_response(status: int, body: Any = None) -> HttpResponse:
    raw = b"" if body is None else json.dumps(body).encode("utf-8")
    return HttpResponse(status=status, body=raw, headers={"content-type": "application/json"})


def text_response(status: int, text: str) -> HttpResponse:
    return HttpResponse(status=status, body=text.encode("utf-8"), headers={"content-type": "text/html"})


@dataclass
class FakeTransport:
    """Transporte falso: responde na ordem da lista (ou por uma função) e guarda cada chamada."""

    responders: Union[Sequence[Responder], Callable[[Call], HttpResponse]]
    calls: List[Call] = field(default_factory=list)
    _lock: threading.Lock = field(default_factory=threading.Lock)
    _index: int = 0

    def send(self, request: HttpRequest) -> HttpResponse:
        call = Call(
            method=request.method,
            url=request.url,
            headers=dict(request.headers),
            body=json.loads(request.body) if request.body else None,
            raw_body=request.body,
            timeout=request.timeout,
        )
        with self._lock:
            self.calls.append(call)
            if callable(self.responders):
                responder: Responder = self.responders
            else:
                if self._index >= len(self.responders):
                    raise AssertionError(f"chamada inesperada: {call.method} {call.url}")
                responder = self.responders[self._index]
                self._index += 1
        if isinstance(responder, BaseException):
            raise responder
        if isinstance(responder, HttpResponse):
            return responder
        return responder(call)

    def logins(self) -> int:
        return sum(1 for call in self.calls if call.url.endswith("/v1/auth/login"))


def make_jwt(sub: str, exp_seconds: float) -> str:
    """JWT falso com ``exp`` em segundos (o SDK não confere a assinatura)."""

    def part(value: Dict[str, Any]) -> str:
        raw = base64.urlsafe_b64encode(json.dumps(value).encode("utf-8")).decode("ascii")
        return raw.rstrip("=")

    return f"{part({'alg': 'HS256', 'typ': 'JWT'})}.{part({'sub': sub, 'exp': exp_seconds})}.assinatura-falsa"


def make_client(transport: FakeTransport, **extra: Any) -> ParceleCart:
    options: Dict[str, Any] = {"client_id": CLIENT_ID, "client_secret": SECRET, "base_url": BASE}
    options.update(extra)
    return ParceleCart(transport=transport, **options)


def card_request() -> Dict[str, Any]:
    return {
        "customer": {"name": "Cliente Teste", "email": "cliente@exemplo.com", "document": "00000000000"},
        "payment": {"paymentMethod": "CREDIT_CARD", "installment": 1},
        "cardInfo": {
            "number": "4111111111111111",
            "holderName": "CLIENTE TESTE",
            "month": 12,
            "year": 2030,
            "cvv": "123",
        },
        "paymentLink": {"valueBrute": 10000, "orders": [{"orderIds": ["PEDIDO-1"]}], "expirationDate": "2026-12-31"},
    }
