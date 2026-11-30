"""Token de acesso: guarda em memória e faz login quando precisa."""

import base64
import json
import threading
import time
from typing import Any, Callable, Optional, Tuple

__all__ = ["DEFAULT_LIFETIME", "RENEW_MARGIN", "TokenManager", "read_jwt_expiry"]

DEFAULT_LIFETIME = 240 * 60.0
"""Validade usada quando o token não traz ``exp`` legível (240 minutos, como na documentação)."""

RENEW_MARGIN = 60.0
"""Renova antes de vencer, para a chamada não chegar com o token no limite (segundos)."""


def read_jwt_expiry(token: str) -> Optional[float]:
    """Lê o ``exp`` do JWT (sem validar a assinatura), em segundos desde 1970. ``None`` se não der."""
    parts = token.split(".")
    if len(parts) < 2 or not parts[1]:
        return None
    payload = parts[1] + "=" * (-len(parts[1]) % 4)
    try:
        claims: Any = json.loads(base64.urlsafe_b64decode(payload.encode("ascii")))
    except (ValueError, UnicodeError):
        return None
    exp = claims.get("exp") if isinstance(claims, dict) else None
    if isinstance(exp, bool) or not isinstance(exp, (int, float)):
        return None
    return float(exp)


class TokenManager:
    """Guarda o token em memória e faz o login quando não há token ou ele está perto de vencer.

    Seguro entre threads: um login por vez; quem chega durante o login espera e
    reaproveita o token novo. O ``repr`` não mostra o token.
    """

    __slots__ = ("_login", "_now", "_lock", "_state")

    def __init__(self, login: Callable[[], str], now: Callable[[], float] = time.time) -> None:
        self._login = login
        self._now = now
        self._lock = threading.Lock()
        # (token, vence_em) numa tupla só: leitura atômica sem trava.
        self._state: Optional[Tuple[str, float]] = None

    def get_token(self) -> str:
        """Devolve um token válido, fazendo login se não houver ou se faltar menos de 60 s."""
        token = self._valid_token()
        if token is not None:
            return token
        with self._lock:
            token = self._valid_token()
            if token is not None:
                return token
            token = self._login()
            expires_at = read_jwt_expiry(token)
            if expires_at is None:
                expires_at = self._now() + DEFAULT_LIFETIME
            self._state = (token, expires_at)
            return token

    def invalidate(self, token: str) -> None:
        """Descarta o token recusado pela API (só se ainda for o atual)."""
        with self._lock:
            if self._state is not None and self._state[0] == token:
                self._state = None

    def _valid_token(self) -> Optional[str]:
        state = self._state
        if state is not None and self._now() < state[1] - RENEW_MARGIN:
            return state[0]
        return None

    def __repr__(self) -> str:
        return "<TokenManager>"
