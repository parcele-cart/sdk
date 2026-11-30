"""Montagem das requisições, retentativas, tradução de erros e o reenvio depois do 401."""

import json
import math
import random
import socket
import time
import urllib.parse
from typing import Any, List, Mapping, Optional, Tuple, Union

from ._errors import AuthenticationError, ParceleCartConnectionError, ParceleCartError, error_from_response
from ._token import TokenManager
from ._transport import HttpRequest, HttpResponse, Transport
from ._version import VERSION

USER_AGENT = f"parcelecart-sdk-python/{VERSION}"

RETRYABLE_STATUS = frozenset({429, 502, 503, 504})
"""Status que justificam repetir um ``GET``."""


def _sleep(seconds: float) -> None:
    """Espera entre retentativas (trocada nos testes)."""
    time.sleep(seconds)


def backoff(attempt: int) -> float:
    """Espera da retentativa: 0,5 s, 1 s, 2 s..., com variação de ±20%."""
    return 0.5 * (1 << attempt) * random.uniform(0.8, 1.2)


def _query_value(value: object) -> str:
    if isinstance(value, bool):
        return "true" if value else "false"
    return str(value)


def build_url(base_url: str, path: str, query: Optional[Mapping[str, object]] = None) -> str:
    """Monta a URL final. Valores vazios (``None`` ou ``""``) não vão na URL; listas repetem a chave."""
    url = base_url.rstrip("/") + path
    if not query:
        return url
    pairs: List[Tuple[str, str]] = []
    for key, value in query.items():
        if value is None or value == "":
            continue
        if isinstance(value, (list, tuple)):
            pairs.extend((key, _query_value(item)) for item in value)
        else:
            pairs.append((key, _query_value(value)))
    search = urllib.parse.urlencode(pairs)
    return f"{url}?{search}" if search else url


def path_segment(value: Union[str, int], name: str) -> str:
    """Codifica um parâmetro de caminho para URL e recusa valor vazio."""
    if isinstance(value, bool) or not isinstance(value, (str, int)):
        raise TypeError(f"{name[0].upper()}{name[1:]} deve ser texto ou número inteiro.")
    text = str(value).strip()
    if not text:
        raise ValueError(f"Informe {name}.")
    if text in (".", ".."):
        # "." e ".." não mudam com a codificação e reescreveriam a rota.
        raise ValueError(f"Informe {name}: '.' e '..' não são aceitos.")
    return urllib.parse.quote(text, safe="")


def two_digits(value: Union[str, int]) -> Union[str, int]:
    """Número vira texto com dois dígitos (9 → ``"09"``); texto passa como veio."""
    if isinstance(value, int) and not isinstance(value, bool):
        return f"{value:02d}"
    return value


class Sender:
    """Envia requisições: cabeçalhos, timeout, retentativas de ``GET`` e tradução de erros.

    Não conhece o login; só recebe o token pronto.
    """

    __slots__ = ("_base_url", "_timeout", "_max_retries", "_transport")

    def __init__(self, base_url: str, timeout: float, max_retries: int, transport: Transport) -> None:
        self._base_url = base_url
        self._timeout = timeout
        self._max_retries = max_retries
        self._transport = transport

    def send(
        self,
        method: str,
        path: str,
        *,
        query: Optional[Mapping[str, object]] = None,
        body: Optional[object] = None,
        token: Optional[str] = None,
    ) -> Any:
        url = build_url(self._base_url, path, query)
        headers = {"Accept": "application/json", "User-Agent": USER_AGENT}
        if token:
            headers["Authorization"] = f"Bearer {token}"
        payload: Optional[bytes] = None
        if body is not None:
            headers["Content-Type"] = "application/json"
            payload = _encode_json(body)
        request = HttpRequest(method=method, url=url, headers=headers, body=payload, timeout=self._timeout)

        # POST nunca é repetido aqui: repetir uma cobrança pode cobrar duas vezes.
        retries = self._max_retries if method == "GET" else 0
        attempt = 0
        while True:
            try:
                response = self._transport.send(request)
            except OSError as error:
                if attempt < retries:
                    _sleep(backoff(attempt))
                    attempt += 1
                    continue
                raise _connection_error(error, self._timeout) from error

            if response.status in RETRYABLE_STATUS and attempt < retries:
                _sleep(backoff(attempt))
                attempt += 1
                continue
            return _parse_response(response)

    def __repr__(self) -> str:
        return f"<Sender {self._base_url}>"


def _encode_json(body: object) -> bytes:
    """Corpo em JSON só com ASCII (acentos viram ``\\uXXXX``).

    Com ASCII não há erro de codificação (um caractere inválido, como um
    "surrogate" solto, também vira ``\\uXXXX``). Se o corpo não puder virar
    JSON, o erro sai sem o corpo (que pode ter dados de cartão).
    """
    try:
        text = json.dumps(body, ensure_ascii=True, allow_nan=False, separators=(",", ":"))
    except TypeError as error:
        raise TypeError(f"O corpo da requisição não pode ser enviado como JSON: {error}") from None
    except ValueError as error:
        raise ValueError(f"O corpo da requisição não pode ser enviado como JSON: {error}") from None
    return text.encode("ascii")


def _parse_response(response: HttpResponse) -> Any:
    """Interpreta a resposta: corpo vazio vira ``None``; fora de 2xx vira erro."""
    status = response.status
    text = response.body.decode("utf-8", errors="replace") if response.body else ""
    body: Any = None
    is_json = True
    if text.strip():
        try:
            body = json.loads(text)
        except ValueError:
            body = text
            is_json = False

    if not 200 <= status < 300:
        raise error_from_response(status, body)
    if not is_json:
        # Sem o corpo no erro: numa resposta 2xx ele pode ter o token (login).
        raise ParceleCartError(f"ParceleCart respondeu {status} com um corpo que não é JSON", status=status)
    return body


def _format_seconds(seconds: float) -> str:
    return f"{seconds:g}" if math.isfinite(seconds) else str(seconds)


def _connection_error(error: OSError, timeout: float) -> ParceleCartConnectionError:
    """Traduz a falha do transporte (rede ou tempo esgotado) em ``ParceleCartConnectionError``."""
    if isinstance(error, (TimeoutError, socket.timeout)):
        message = f"Sem resposta da ParceleCart em {_format_seconds(timeout)} s"
    else:
        detail = str(error) or type(error).__name__
        message = f"Não foi possível conectar à ParceleCart: {detail}"
    return ParceleCartConnectionError(message, status=0)


class Requester:
    """Faz as chamadas autenticadas.

    Pega o token, envia e, se a API responder 401, faz login de novo e repete
    uma única vez.
    """

    __slots__ = ("_sender", "_tokens")

    def __init__(self, sender: Sender, tokens: TokenManager) -> None:
        self._sender = sender
        self._tokens = tokens

    def request(
        self,
        method: str,
        path: str,
        *,
        query: Optional[Mapping[str, object]] = None,
        body: Optional[object] = None,
        authenticated: bool = True,
    ) -> Any:
        if not authenticated:
            return self._sender.send(method, path, query=query, body=body)

        token = self._tokens.get_token()
        try:
            return self._sender.send(method, path, query=query, body=body, token=token)
        except AuthenticationError:
            self._tokens.invalidate(token)
        # Fora do except: um segundo erro não arrasta o primeiro 401 junto.
        renewed = self._tokens.get_token()
        return self._sender.send(method, path, query=query, body=body, token=renewed)

    def __repr__(self) -> str:
        return "<Requester>"
