"""Proteção dos cenários contra a API: reconhece produção pelo endereço, não pelo texto."""

import urllib.parse

PRODUCTION_HOST = "api.parcelecart.com.br"


def is_production(environment: str, base_url: str) -> bool:
    """``True`` se a rodada aponta para produção.

    Vale ``PARCELECART_ENVIRONMENT=production`` (mesmo com ``base_url``) e
    qualquer ``base_url`` cujo host seja ``api.parcelecart.com.br``, com porta,
    maiúsculas, ponto final ou usuário na URL. URL que não dá para ler conta
    como produção (na dúvida, não roda).
    """
    if environment.strip().lower() == "production":
        return True
    if not base_url.strip():
        return False
    try:
        host = urllib.parse.urlsplit(base_url.strip()).hostname
    except ValueError:
        return True
    if host is None:
        return True
    return host.rstrip(".").lower() == PRODUCTION_HOST
