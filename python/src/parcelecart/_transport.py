"""Transporte HTTP: a única parte do SDK que fala com a rede.

O padrão (:class:`UrllibTransport`) usa só a biblioteca padrão. Para trocar
(testes, proxy próprio, outra biblioteca HTTP), passe ao cliente qualquer
objeto com o método ``send(request) -> HttpResponse``.
"""

import http.client
import io
import socket
import ssl
import time
import urllib.error
import urllib.request
from dataclasses import dataclass, field
from typing import IO, Any, Callable, Dict, Mapping, Optional, Protocol, cast

__all__ = ["HttpRequest", "HttpResponse", "Transport", "UrllibTransport"]


@dataclass(frozen=True)
class HttpRequest:
    """Uma requisição pronta para enviar.

    Atributos:
        method: ``"GET"`` ou ``"POST"``.
        url: URL completa, já com os parâmetros de consulta.
        headers: cabeçalhos (inclui ``Authorization`` nas rotas autenticadas).
        body: corpo em JSON (só ASCII, portanto também UTF-8), ou ``None`` quando não há corpo.
        timeout: prazo da chamada inteira, em segundos.
    """

    method: str
    url: str
    headers: Mapping[str, str]
    body: Optional[bytes]
    timeout: float

    def __repr__(self) -> str:
        # Sem cabeçalhos (token) e sem corpo (dados de cartão, segredo).
        return f"HttpRequest(method={self.method!r}, url={self.url!r})"


@dataclass(frozen=True)
class HttpResponse:
    """A resposta HTTP, qualquer que seja o status (2xx, 4xx ou 5xx)."""

    status: int
    body: bytes = b""
    headers: Mapping[str, str] = field(default_factory=dict)


class Transport(Protocol):
    """Contrato do transporte HTTP.

    ``send`` devolve a resposta para **qualquer** status HTTP (inclusive 4xx e
    5xx). Em falha de rede ou tempo esgotado, lança ``OSError`` (por exemplo
    ``TimeoutError`` ou ``ConnectionError``): o SDK traduz em
    ``ParceleCartConnectionError`` e, nas consultas (``GET``), tenta de novo.
    """

    def send(self, request: HttpRequest) -> HttpResponse:
        """Envia a requisição e devolve a resposta."""
        ...


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    """Não segue redirecionamentos: o token e o corpo não vão para outro endereço."""

    def redirect_request(
        self,
        req: urllib.request.Request,
        fp: IO[bytes],
        code: int,
        msg: str,
        headers: http.client.HTTPMessage,
        newurl: str,
    ) -> Optional[urllib.request.Request]:
        return None


# ------------------------------------------------------- prazo total da chamada
#
# O ``timeout`` do urllib vale para cada operação no socket, não para a chamada
# inteira: um servidor que manda 1 byte de vez em quando segura a chamada por
# muito mais tempo. Aqui a leitura da resposta (cabeçalhos e corpo) passa por um
# leitor que, antes de cada ``recv``, limita a espera ao que falta para o prazo.


def _remaining(deadline: float) -> float:
    """Segundos até o prazo; ``TimeoutError`` se já passou."""
    remaining = deadline - time.monotonic()
    if remaining <= 0:
        raise TimeoutError("prazo total da requisição esgotado")
    return remaining


class _DeadlineReader(io.RawIOBase):
    """Lê do socket sem passar do prazo total."""

    def __init__(self, sock: socket.socket, deadline: float) -> None:
        super().__init__()
        self._sock = sock
        # SocketIO: segura o socket aberto até a resposta ser fechada.
        self._raw = sock.makefile("rb", buffering=0)
        self._deadline = deadline

    def readable(self) -> bool:
        return True

    def readinto(self, buffer: Any) -> Optional[int]:
        self._sock.settimeout(_remaining(self._deadline))
        return self._raw.readinto(buffer)

    def fileno(self) -> int:
        return self._raw.fileno()

    def close(self) -> None:
        if not self.closed:
            try:
                self._raw.close()
            finally:
                super().close()


class _DeadlineSocket:
    """Socket da conexão: igual ao original, mas a resposta é lida sob o prazo total."""

    def __init__(self, sock: socket.socket, deadline: float) -> None:
        self._sock = sock
        self._deadline = deadline

    def makefile(self, mode: str = "r", *args: Any, **kwargs: Any) -> Any:
        if mode == "rb":
            return io.BufferedReader(_DeadlineReader(self._sock, self._deadline))
        return cast(Any, self._sock).makefile(mode, *args, **kwargs)

    def __getattr__(self, name: str) -> Any:
        return getattr(self._sock, name)


class _DeadlineHTTPConnection(http.client.HTTPConnection):
    def __init__(self, host: str, *, deadline: float, **kwargs: Any) -> None:
        super().__init__(host, **kwargs)
        self._deadline = deadline

    def connect(self) -> None:
        self.timeout = _remaining(self._deadline)
        super().connect()
        self.sock = cast(socket.socket, _DeadlineSocket(self.sock, self._deadline))


class _DeadlineHTTPSConnection(http.client.HTTPSConnection):
    def __init__(self, host: str, *, deadline: float, **kwargs: Any) -> None:
        super().__init__(host, **kwargs)
        self._deadline = deadline

    def connect(self) -> None:
        self.timeout = _remaining(self._deadline)
        super().connect()  # conecta e faz o TLS
        self.sock = cast(socket.socket, _DeadlineSocket(self.sock, self._deadline))


class _DeadlineRequest(urllib.request.Request):
    """Requisição do urllib que carrega o prazo total (``time.monotonic()``)."""

    deadline: float


def _deadline_of(req: urllib.request.Request) -> float:
    if isinstance(req, _DeadlineRequest):
        return req.deadline
    return time.monotonic() + (req.timeout or 30.0)


def _factory(
    connection_class: Callable[..., http.client.HTTPConnection], deadline: float
) -> Callable[..., http.client.HTTPConnection]:
    """Fábrica de conexão com o prazo desta requisição (o urllib cria uma conexão por chamada)."""

    def create(host: str, **kwargs: Any) -> http.client.HTTPConnection:
        return connection_class(host, deadline=deadline, **kwargs)

    return create


class _DeadlineHTTPHandler(urllib.request.HTTPHandler):
    def http_open(self, req: urllib.request.Request) -> http.client.HTTPResponse:
        return self.do_open(_factory(_DeadlineHTTPConnection, _deadline_of(req)), req)


class _DeadlineHTTPSHandler(urllib.request.HTTPSHandler):
    def __init__(self, context: ssl.SSLContext) -> None:
        super().__init__(context=context)
        self._deadline_context = context

    def https_open(self, req: urllib.request.Request) -> http.client.HTTPResponse:
        return self.do_open(
            _factory(_DeadlineHTTPSConnection, _deadline_of(req)), req, context=self._deadline_context
        )


class UrllibTransport:
    """Transporte padrão, com ``urllib.request`` da biblioteca padrão.

    - Verifica o certificado TLS (``ssl.create_default_context()``).
    - Respeita as variáveis de proxy do sistema (``HTTPS_PROXY``...).
    - Não segue redirecionamentos (um 3xx vira erro).
    - O ``timeout`` é o prazo da chamada inteira: conectar, enviar e receber os
      cabeçalhos e o corpo da resposta.
    """

    def __init__(self, ssl_context: Optional[ssl.SSLContext] = None) -> None:
        context = ssl_context if ssl_context is not None else ssl.create_default_context()
        self._opener = urllib.request.build_opener(
            _NoRedirect(), _DeadlineHTTPHandler(), _DeadlineHTTPSHandler(context)
        )

    def send(self, request: HttpRequest) -> HttpResponse:
        """Envia a requisição; falha de rede vira ``ConnectionError`` e demora vira ``TimeoutError``."""
        prepared = _DeadlineRequest(
            request.url, data=request.body, headers=dict(request.headers), method=request.method
        )
        prepared.deadline = time.monotonic() + request.timeout
        try:
            with self._opener.open(prepared, timeout=request.timeout) as response:
                return HttpResponse(
                    status=response.status, body=response.read(), headers=_headers(response.headers)
                )
        except urllib.error.HTTPError as error:
            # 4xx, 5xx e 3xx (não seguido) chegam aqui: é resposta, não falha de rede.
            try:
                body = error.read()
            except (socket.timeout, TimeoutError):
                raise TimeoutError("timed out") from None
            except (OSError, http.client.HTTPException):
                body = b""
            finally:
                error.close()
            return HttpResponse(status=error.code, body=body, headers=_headers(error.headers))
        except urllib.error.URLError as error:
            reason = error.reason
            if isinstance(reason, (socket.timeout, TimeoutError)):
                raise TimeoutError(str(reason)) from None
            raise ConnectionError(str(reason)) from None
        except (socket.timeout, TimeoutError) as error:
            raise TimeoutError(str(error) or "timed out") from None
        except http.client.HTTPException as error:
            raise ConnectionError(f"{type(error).__name__}: {error}") from None


def _headers(message: object) -> Dict[str, str]:
    """Cabeçalhos da resposta com o nome em minúsculas."""
    items = getattr(message, "items", None)
    if not callable(items):
        return {}
    return {str(key).lower(): str(value) for key, value in items()}
