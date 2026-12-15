from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records


def test_load_records_with_comma(tmp_path: Path) -> None:
    path = tmp_path / "trips.csv"
    path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\n"
        '"Auto, A","Марія, Шевчук",2026-11-20,120.5,14.2\n',
        encoding="utf-8",
    )

    records = load_records(path)

    assert records[0]["vehicle"] == "Auto, A"
    assert records[0]["kilometers"] == 120.5


def test_load_records_accepts_empty_data(tmp_path: Path) -> None:
    path = tmp_path / "empty.csv"
    path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\n",
        encoding="utf-8",
    )
    assert load_records(path) == []


def test_load_records_rejects_missing_column(tmp_path: Path) -> None:
    path = tmp_path / "missing.csv"
    path.write_text(
        "vehicle,driver,date,kilometers\nAA-1,Олена,2026-11-20,120\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="fuel_liters"):
        load_records(path)


@pytest.mark.parametrize(
    "row",
    [
        "AA-1,,2026-11-20,120,14",
        "AA-1,Олена,2026-11-20,,14",
        "AA-1,Олена,2026-11-20,120,",
        "AA-1,Олена,not-a-date,120,14",
    ],
)
def test_load_records_rejects_missing_or_invalid_value(
    tmp_path: Path,
    row: str,
) -> None:
    path = tmp_path / "missing-value.csv"
    path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\n" + row + "\n",
        encoding="utf-8",
    )

    with pytest.raises(DataError, match="Рядок 2"):
        load_records(path)


@pytest.mark.parametrize(
    ("field", "value"),
    [
        ("kilometers", "wrong"),
        ("kilometers", "-1"),
        ("fuel_liters", "wrong"),
        ("fuel_liters", "-1"),
    ],
)
def test_load_records_rejects_bad_number(
    tmp_path: Path,
    field: str,
    value: str,
) -> None:
    values = {
        "vehicle": "AA-1",
        "driver": "Олена",
        "date": "2026-11-20",
        "kilometers": "120",
        "fuel_liters": "14",
    }
    values[field] = value
    path = tmp_path / "bad.csv"
    path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters\n"
        f"{values['vehicle']},{values['driver']},{values['date']},"
        f"{values['kilometers']},{values['fuel_liters']}\n",
        encoding="utf-8",
    )

    with pytest.raises(DataError, match="Рядок 2"):
        load_records(path)
