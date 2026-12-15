import pytest

from kzp_lab06.analysis import (
    kilometers_by_vehicle,
    make_summary,
    select_trips,
    unique_drivers,
)
from kzp_lab06.errors import DataError


@pytest.fixture
def records() -> list[dict[str, object]]:
    return [
        {
            "vehicle": "A",
            "driver": "Олена",
            "kilometers": 100.0,
            "fuel_liters": 10.0,
        },
        {
            "vehicle": "A",
            "driver": "Іван",
            "kilometers": 150.0,
            "fuel_liters": 20.0,
        },
        {
            "vehicle": "B",
            "driver": "Олена",
            "kilometers": 200.0,
            "fuel_liters": 30.0,
        },
    ]


def test_select_trips_excludes_boundary(records: list[dict[str, object]]) -> None:
    selected = select_trips(records)
    assert [record["vehicle"] for record in selected] == ["A", "B"]


def test_empty_selection(records: list[dict[str, object]]) -> None:
    selected = select_trips(records, minimum_kilometers=500)
    assert selected == []


def test_totals_unique_drivers_and_args_kwargs(
    records: list[dict[str, object]],
) -> None:
    summary = make_summary(
        records,
        "kilometers",
        "fuel_liters",
        kilometers="Дистанція",
        fuel_liters="Пальне",
    )

    assert summary["count"] == 2
    assert summary["kilometers_by_vehicle"] == {"A": 150.0, "B": 200.0}
    assert summary["drivers"] == {"Олена", "Іван"}
    assert summary["Дистанція"] == 350.0
    assert summary["Пальне"] == 50.0


def test_helper_functions(records: list[dict[str, object]]) -> None:
    selected = select_trips(records)
    assert kilometers_by_vehicle(selected) == {"A": 150.0, "B": 200.0}
    assert unique_drivers(selected) == {"Олена", "Іван"}


def test_unknown_metric_is_rejected(records: list[dict[str, object]]) -> None:
    with pytest.raises(DataError, match="Невідома метрика"):
        make_summary(records, "unknown")
