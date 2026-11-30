"""Transporte padrão (urllib) contra um servidor local em 127.0.0.1 (U01, U08, U12, U13, U15).

Nada sai da máquina: o servidor sobe numa porta livre do próprio teste.
"""

import json
import shutil
import socket
import ssl
import subprocess
import threading
import time
from pathlib import Path
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from typing import Any, Dict, Iterator, Optional, Tuple

import pytest

from parcelecart import (
    VERSION,
    BadRequestError,
    HttpRequest,
    ParceleCart,
    ParceleCartConnectionError,
    ParceleCartError,
    UrllibTransport,
)
from support import LOGIN, SECRET, fixture


class _Handler(BaseHTTPRequestHandler):
    def log_message(self, format: str, *args: Any) -> None:  # silencioso
        pass

    def _reply(self, status: int, body: Optional[bytes] = None, headers: Optional[Dict[str, str]] = None) -> None:
        try:
            self.send_response(status)
            for key, value in (headers or {"Content-Type": "application/json"}).items():
                self.send_header(key, value)
            self.send_header("Content-Length", str(len(body or b"")))
            self.end_headers()
            if body:
                self.wfile.write(body)
        except (BrokenPipeError, ConnectionResetError):
            pass

    def _drip(self, data: bytes) -> None:
        try:
            for index in range(len(data)):
                self.wfile.write(data[index : index + 1])
                self.wfile.flush()
                time.sleep(0.2)
        except (BrokenPipeError, ConnectionResetError):
            pass
        self.close_connection = True

    def _json(self, status: int, value: Any) -> None:
        self._reply(status, json.dumps(value).encode("utf-8"))

    def _echo(self) -> None:
        length = int(self.headers.get("Content-Length") or 0)
        raw = self.rfile.read(length) if length else b""
        self._json(
            200,
            {
                "method": self.command,
                "path": self.path,
                "headers": {key.lower(): value for key, value in self.headers.items()},
                "body": json.loads(raw) if raw else None,
            },
        )

    def do_GET(self) -> None:
        if self.path.startswith("/v1/sale/eco"):
            self._echo()
        elif self.path == "/v1/sale/lento":
            time.sleep(1.0)
            self._json(200, {})
        elif self.path == "/v1/sale/redireciona":
            port = self.server.server_address[1]
            self._reply(302, b"", {"Location": f"http://127.0.0.1:{port}/v1/sale/eco"})
        elif self.path == "/v1/sale/texto":
            self._reply(200, b"ok", {"Content-Type": "text/plain"})
        elif self.path == "/v1/sale/gotejando-corpo":
            # Cabeçalhos na hora; o corpo sai 1 byte a cada 0,2 s (40 bytes = 8 s).
            body = json.dumps({"id": "x" * 29}).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self._drip(body)
        elif self.path == "/v1/sale/gotejando-cabecalho":
            # Até os cabeçalhos saem 1 byte a cada 0,2 s.
            self._drip(b"HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: 2\r\n\r\n{}")
        else:
            self._json(404, fixture("error-404"))

    def do_POST(self) -> None:
        if self.path == "/v1/auth/login":
            length = int(self.headers.get("Content-Length") or 0)
            self.rfile.read(length)
            self._json(200, LOGIN)
        elif self.path == "/v1/simulator/consult-payment-fees":
            self._echo()
        elif self.path == "/v1/payment-link":
            self._json(400, fixture("error-400"))
        elif self.path == "/v1/order":
            self.rfile.read(int(self.headers.get("Content-Length") or 0))
            self._reply(200)
        else:
            self._json(404, fixture("error-404"))


@pytest.fixture(scope="module")
def server() -> Iterator[str]:
    httpd = ThreadingHTTPServer(("127.0.0.1", 0), _Handler)
    httpd.daemon_threads = True
    thread = threading.Thread(target=httpd.serve_forever, daemon=True)
    thread.start()
    try:
        yield f"http://127.0.0.1:{httpd.server_address[1]}"
    finally:
        httpd.shutdown()
        httpd.server_close()


@pytest.fixture(autouse=True)
def _no_proxy(monkeypatch: pytest.MonkeyPatch) -> None:
    for name in ("HTTP_PROXY", "HTTPS_PROXY", "http_proxy", "https_proxy", "ALL_PROXY", "all_proxy"):
        monkeypatch.delenv(name, raising=False)
    monkeypatch.setenv("NO_PROXY", "127.0.0.1,localhost")
    monkeypatch.setenv("no_proxy", "127.0.0.1,localhost")


def _client(base_url: str, **extra: Any) -> ParceleCart:
    return ParceleCart(client_id="cliente-teste", client_secret=SECRET, base_url=base_url, **extra)


def test_u01_default_transport_sends_login_bearer_and_headers(server: str) -> None:
    echo: Any = _client(server).sales.get("eco")

    assert echo["method"] == "GET"
    assert echo["path"] == "/v1/sale/eco"
    assert echo["headers"]["authorization"] == f"Bearer {LOGIN['token']}"
    assert echo["headers"]["user-agent"] == f"parcelecart-sdk-python/{VERSION}"
    assert echo["headers"]["accept"] == "application/json"
    assert "content-type" not in echo["headers"]


def test_u13_default_transport_sends_json_body(server: str) -> None:
    echo: Any = _client(server).simulator.consult_payment_fees({"value": 10000, "typeOut": "CENTS"})

    assert echo["method"] == "POST"
    assert echo["headers"]["content-type"] == "application/json"
    assert echo["body"] == {"value": 10000, "typeOut": "CENTS"}


def test_u08_default_transport_turns_http_error_into_bad_request(server: str) -> None:
    with pytest.raises(BadRequestError) as caught:
        _client(server).payment_links.create({"valueLiquid": 0, "expirationDate": "x", "orders": []})
    assert caught.value.messages == fixture("error-400")["message"]


def test_u08_default_transport_non_json_2xx(server: str) -> None:
    with pytest.raises(ParceleCartError, match="corpo que não é JSON"):
        _client(server).sales.get("texto")


def test_u15_default_transport_accepts_empty_body(server: str) -> None:
    assert _client(server).orders.upsert({"idTypeAllocated": "x", "typeAllocated": "SALES"}) is None


def test_u13_default_transport_does_not_follow_redirects(server: str) -> None:
    with pytest.raises(ParceleCartError) as caught:
        _client(server, max_retries=0).sales.get("redireciona")
    assert caught.value.status == 302


def test_u12_default_transport_timeout(server: str) -> None:
    started = time.monotonic()
    with pytest.raises(ParceleCartConnectionError) as caught:
        _client(server, timeout=0.2, max_retries=0).sales.get("lento")
    assert caught.value.status == 0
    assert str(caught.value) == "Sem resposta da ParceleCart em 0.2 s"
    assert time.monotonic() - started < 0.9


def _closed_port() -> Tuple[str, int]:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as sock:
        sock.bind(("127.0.0.1", 0))
        return sock.getsockname()


def test_u12_default_transport_connection_refused() -> None:
    host, port = _closed_port()
    with pytest.raises(ParceleCartConnectionError) as caught:
        _client(f"http://{host}:{port}", max_retries=0).sales.get("x")
    assert caught.value.status == 0
    assert str(caught.value).startswith("Não foi possível conectar à ParceleCart: ")


def test_u12_urllib_transport_raises_oserror_subclasses(server: str) -> None:
    host, port = _closed_port()
    transport = UrllibTransport()
    request = HttpRequest(method="GET", url=f"http://{host}:{port}/", headers={}, body=None, timeout=1.0)
    with pytest.raises(ConnectionError):
        transport.send(request)
    slow = HttpRequest(method="GET", url=f"{server}/v1/sale/lento", headers={}, body=None, timeout=0.1)
    with pytest.raises(TimeoutError):
        transport.send(slow)


@pytest.mark.parametrize("route", ["gotejando-corpo", "gotejando-cabecalho"])
def test_u12_default_transport_timeout_is_for_the_whole_call(server: str, route: str) -> None:
    # Sem prazo total, cada byte chegando antes do timeout seguraria a chamada por 8 s.
    started = time.monotonic()
    with pytest.raises(ParceleCartConnectionError) as caught:
        _client(server, timeout=0.6, max_retries=0).sales.get(route)
    elapsed = time.monotonic() - started

    assert str(caught.value) == "Sem resposta da ParceleCart em 0.6 s"
    assert caught.value.status == 0
    assert elapsed < 1.5, f"durou {elapsed:.2f} s"


def test_u12_urllib_transport_deadline_raises_timeout_error(server: str) -> None:
    request = HttpRequest(method="GET", url=f"{server}/v1/sale/gotejando-corpo", headers={}, body=None, timeout=0.5)
    started = time.monotonic()
    with pytest.raises(TimeoutError):
        UrllibTransport().send(request)
    assert time.monotonic() - started < 1.5


# ------------------------------------------------------------------ HTTPS


@pytest.fixture(scope="module")
def tls_files(tmp_path_factory: pytest.TempPathFactory) -> Tuple[Path, Path]:
    """Certificado autoassinado para 127.0.0.1, gerado na hora (precisa do openssl)."""
    openssl = shutil.which("openssl")
    if openssl is None:
        pytest.skip("openssl não encontrado")
    folder = tmp_path_factory.mktemp("tls")
    cert, key = folder / "cert.pem", folder / "key.pem"
    result = subprocess.run(
        [openssl, "req", "-x509", "-newkey", "rsa:2048", "-nodes", "-days", "1",
         "-keyout", str(key), "-out", str(cert), "-subj", "/CN=127.0.0.1",
         "-addext", "subjectAltName=IP:127.0.0.1"],
        capture_output=True,
    )
    if result.returncode != 0:
        pytest.skip("openssl não conseguiu gerar o certificado de teste")
    return cert, key


@pytest.fixture(scope="module")
def tls_server(tls_files: Tuple[Path, Path]) -> Iterator[str]:
    cert, key = tls_files
    context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    context.load_cert_chain(str(cert), str(key))
    httpd = ThreadingHTTPServer(("127.0.0.1", 0), _Handler)
    httpd.daemon_threads = True
    httpd.socket = context.wrap_socket(httpd.socket, server_side=True)
    thread = threading.Thread(target=httpd.serve_forever, daemon=True)
    thread.start()
    try:
        yield f"https://127.0.0.1:{httpd.server_address[1]}"
    finally:
        httpd.shutdown()
        httpd.server_close()


def test_u01_default_transport_over_https(tls_server: str, tls_files: Tuple[Path, Path]) -> None:
    trusted = UrllibTransport(ssl_context=ssl.create_default_context(cafile=str(tls_files[0])))
    echo: Any = _client(tls_server, transport=trusted).sales.get("eco")

    assert echo["headers"]["authorization"] == f"Bearer {LOGIN['token']}"


def test_u12_default_transport_over_https_has_the_whole_call_deadline(
    tls_server: str, tls_files: Tuple[Path, Path]
) -> None:
    trusted = UrllibTransport(ssl_context=ssl.create_default_context(cafile=str(tls_files[0])))
    started = time.monotonic()
    with pytest.raises(ParceleCartConnectionError, match="Sem resposta da ParceleCart em 0.6 s"):
        _client(tls_server, transport=trusted, timeout=0.6, max_retries=0).sales.get("gotejando-corpo")
    assert time.monotonic() - started < 1.5


def test_u12_default_transport_refuses_untrusted_certificate(tls_server: str) -> None:
    with pytest.raises(ParceleCartConnectionError, match="CERTIFICATE_VERIFY_FAILED"):
        _client(tls_server, max_retries=0).sales.get("eco")
