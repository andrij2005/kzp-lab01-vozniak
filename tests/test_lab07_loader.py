from datetime import date
from pathlib import Path

import pytest

from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_trips
from kzp_lab07.models import CargoTrip, PassengerTrip

HEADER = "vehicle,driver,date,kilometers,fuel_liters,type,extra_value\n"


def test_sample_csv_contains_six_trips_and_both_subtypes() -> None:
    trips = load_trips(Path("data/trips-lab07.csv"))

    assert len(trips) >= 6
    assert any(isinstance(trip, PassengerTrip) for trip in trips)
    assert any(isinstance(trip, CargoTrip) for trip in trips)


def test_load_trips_creates_both_subtypes(tmp_path: Path) -> None:
    path = tmp_path / "trips.csv"
    path.write_text(
        HEADER
        + '"Auto, A",Олена,2026-11-20,120,14,PASSENGER,3\n'
        + "BC-2,Іван,2026-11-21,240,36,CARGO,5.5\n",
        encoding="utf-8",
    )

    trips = load_trips(path)

    assert len(trips) == 2
    assert isinstance(trips[0], PassengerTrip)
    assert trips[0].vehicle == "Auto, A"
    assert trips[0].trip_date == date(2026, 11, 20)
    assert trips[0].passenger_count == 3
    assert isinstance(trips[1], CargoTrip)
    assert trips[1].cargo_weight_tons == 5.5


def test_load_trips_accepts_empty_data(tmp_path: Path) -> None:
    path = tmp_path / "empty.csv"
    path.write_text(HEADER, encoding="utf-8")

    assert load_trips(path) == []


@pytest.mark.parametrize(
    "row",
    [
        "AA-1,Олена,2026-11-20,120,14,UNKNOWN,3",
        "AA-1,Олена,2026-11-20,120,14,PASSENGER,-1",
        "AA-1,Олена,2026-11-20,120,14,CARGO,nan",
        "AA-1,Олена,not-a-date,120,14,CARGO,3",
        "AA-1,Олена,2026-11-20,inf,14,CARGO,3",
        "AA-1,Олена,2026-11-20,120,14,PASSENGER,",
    ],
)
def test_load_trips_rejects_invalid_rows(tmp_path: Path, row: str) -> None:
    path = tmp_path / "invalid.csv"
    path.write_text(HEADER + row + "\n", encoding="utf-8")

    with pytest.raises(DataError, match="Рядок 2"):
        load_trips(path)


def test_load_trips_rejects_a_missing_column(tmp_path: Path) -> None:
    path = tmp_path / "missing.csv"
    path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters,type\n",
        encoding="utf-8",
    )

    with pytest.raises(DataError, match="extra_value"):
        load_trips(path)
