"""Erros do SDK.

Todos herdam de :class:`ParceleCartError`. Nenhum erro carrega o corpo da
requisição (que pode ter dados de cartão), o token ou o ``client_secret``:
só o que a API devolveu.
"""

from typing import Any, Dict, List, Optional, Type

__all__ = [
    "AuthenticationError",
    "BadRequestError",
    "NotFoundError",
    "ParceleCartConnectionError",
    "ParceleCartError",
    "error_from_response",
    "extract_messages",
]


class ParceleCartError(Exception):
    """Base de todos os erros lançados pelo SDK.

    Atributos:
        status: status HTTP da resposta; ``0`` quando não houve resposta
            (rede ou tempo esgotado).
        messages: mensagens devolvidas pela API (campo ``message`` do
            envelope de erro), sempre como lista.
        path: rota informada pela API no envelope de erro, quando houver.
        body: corpo da resposta de erro, já interpretado como JSON quando
            possível.
    """

    status: int
    messages: List[str]
    path: Optional[str]
    body: Any

    def __init__(
        self,
        message: str,
        *,
        status: int = 0,
        messages: Optional[List[str]] = None,
        path: Optional[str] = None,
        body: Any = None,
    ) -> None:
        super().__init__(message)
        self.message = message
        self.status = status
        self.messages = list(messages) if messages else []
        self.path = path
        self.body = body

    def __str__(self) -> str:
        return self.message

    def __repr__(self) -> str:
        return f"{type(self).__name__}({self.message!r}, status={self.status})"


class BadRequestError(ParceleCartError):
    """A API recusou os dados enviados (HTTP 400). Veja ``messages``."""


class AuthenticationError(ParceleCartError):
    """Credenciais inválidas ou token recusado (HTTP 401)."""


class NotFoundError(ParceleCartError):
    """O recurso pedido não existe (HTTP 404)."""


class ParceleCartConnectionError(ParceleCartError):
    """Não houve resposta da API: falha de rede ou tempo esgotado (``status`` = 0).

    Chama-se assim (e não ``ConnectionError``) para não esconder o
    ``ConnectionError`` embutido do Python.
    """


def extract_messages(body: Any) -> List[str]:
    """Extrai as mensagens do envelope de erro da API (``message`` em lista ou texto)."""
    if isinstance(body, dict):
        message = body.get("message")
        if isinstance(message, list):
            return [str(item) for item in message]
        if isinstance(message, str) and message:
            return [message]
        error = body.get("error")
        if isinstance(error, str) and error:
            return [error]
    if isinstance(body, str) and body.strip():
        return [body.strip()[:500]]
    return []


def error_from_response(status: int, body: Any) -> ParceleCartError:
    """Monta o erro certo para uma resposta HTTP fora de 2xx."""
    messages = extract_messages(body)
    path = body.get("path") if isinstance(body, dict) else None
    if not isinstance(path, str):
        path = None
    text = f"ParceleCart respondeu {status}"
    if messages:
        text += ": " + "; ".join(messages)

    error_class = _ERROR_BY_STATUS.get(status, ParceleCartError)
    return error_class(text, status=status, messages=messages, path=path, body=body)


_ERROR_BY_STATUS: Dict[int, Type[ParceleCartError]] = {
    400: BadRequestError,
    401: AuthenticationError,
    404: NotFoundError,
}
