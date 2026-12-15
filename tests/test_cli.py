from pathlib import Path

from kzp_lab06.cli import main


def test_cli_success(tmp_path: Path) -> None:
    input_path = tmp_path / "trips.csv"
    output_path = tmp_path / "report.txt"
    input_path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\nAA-1,Олена,2026-11-20,150,20\n",
        encoding="utf-8",
    )

    assert main([str(input_path), str(output_path)]) == 0
    assert "Загальна дистанція: 150.00 км" in output_path.read_text(encoding="utf-8")


def test_cli_error_has_nonzero_code(tmp_path: Path, capsys) -> None:
    input_path = tmp_path / "bad.csv"
    output_path = tmp_path / "report.txt"
    input_path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\nAA-1,Олена,2026-11-20,wrong,20\n",
        encoding="utf-8",
    )

    assert main([str(input_path), str(output_path)]) == 2
    assert "Помилка даних" in capsys.readouterr().err
