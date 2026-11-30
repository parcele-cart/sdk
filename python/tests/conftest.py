from typing import Iterator, List

import pytest

import parcelecart._http as http_module


@pytest.fixture(autouse=True)
def sleeps(request: pytest.FixtureRequest, monkeypatch: pytest.MonkeyPatch) -> Iterator[List[float]]:
    """Nos testes sem rede, troca a espera entre retentativas por um registro (não dormem).

    Nos cenários contra a API (marca ``e2e``) a espera fica a de verdade, para
    as retentativas não martelarem a API.
    """
    recorded: List[float] = []
    if request.node.get_closest_marker("e2e") is None:
        monkeypatch.setattr(http_module, "_sleep", recorded.append)
    yield recorded
