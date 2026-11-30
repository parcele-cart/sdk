"""Rotas de autenticação."""

from typing import cast

from .._http import Requester
from ..types import AuthLoginRequest, AuthLoginResponse, RefreshTokenRequest, RefreshTokenResponse


class Auth:
    """Rotas de autenticação.

    O cliente já faz o login e a renovação sozinho; use estes métodos só se
    quiser controlar o token por conta própria.
    """

    __slots__ = ("_http",)

    def __init__(self, http: Requester) -> None:
        self._http = http

    def login(self, body: AuthLoginRequest) -> AuthLoginResponse:
        """Troca ``clientId`` e ``clientSecret`` por um token JWT (``POST /v1/auth/login``)."""
        return cast(
            AuthLoginResponse,
            self._http.request("POST", "/v1/auth/login", body=body, authenticated=False),
        )

    def refresh_token(self, body: RefreshTokenRequest) -> RefreshTokenResponse:
        """Renova um token ainda válido (``POST /v1/auth/refresh-token``)."""
        return cast(
            RefreshTokenResponse,
            self._http.request("POST", "/v1/auth/refresh-token", body=body, authenticated=False),
        )
