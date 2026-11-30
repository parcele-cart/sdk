"""U18: a tipagem recusa envios errados (``tests/typing_check.py``, conferido pelo mypy)."""

import importlib.util
import subprocess
import sys
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[1]


@pytest.mark.skipif(importlib.util.find_spec("mypy") is None, reason="mypy não instalado")
def test_u18_typing_rejects_wrong_payloads_and_types_responses() -> None:
    result = subprocess.run(
        [
            sys.executable,
            "-m",
            "mypy",
            "--strict",
            "--warn-unused-ignores",
            "src/parcelecart",
            "tests/typing_check.py",
            "tests/scenarios/test_api_e2e.py",
        ],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )
    assert result.returncode == 0, result.stdout + result.stderr
