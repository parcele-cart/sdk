"""Gerador de tipos: confere, ajuda e opção desconhecida (nenhum dos dois escreve)."""

import subprocess
import sys
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "scripts" / "generate_types.py"
OUTPUT = ROOT / "src" / "parcelecart" / "types.py"


def _run(*args: str) -> "subprocess.CompletedProcess[str]":
    return subprocess.run([sys.executable, str(SCRIPT), *args], cwd=ROOT, capture_output=True, text=True)


def test_generator_check_says_types_are_up_to_date() -> None:
    result = _run("--check")
    assert result.returncode == 0, result.stderr
    assert "Tipos em dia" in result.stdout


@pytest.mark.parametrize(("args", "code"), [(["--help"], 0), (["-h"], 0), (["--bogus"], 2), (["--check", "--x"], 2)])
def test_generator_help_and_unknown_options_do_not_write(args: list, code: int) -> None:
    before = (OUTPUT.read_bytes(), OUTPUT.stat().st_mtime_ns)
    result = _run(*args)

    assert result.returncode == code
    assert "Uso: python scripts/generate_types.py" in result.stdout + result.stderr
    assert (OUTPUT.read_bytes(), OUTPUT.stat().st_mtime_ns) == before
