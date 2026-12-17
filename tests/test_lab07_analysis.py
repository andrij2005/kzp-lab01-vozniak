from datetime import date

import pytest

from kzp_lab07.analysis import select_trips, summarize_trips
from kzp_lab07.errors import DataError
from kzp_lab07.models import CargoTrip, PassengerTrip


class DuckTypedTrip:
    def __init__(self, vehicle: str, driver: str, kilometers: float, fuel_liters: float) -> None:
        self.vehicle = vehicle
        self.driver = driver
        self.kilometers = kilometers
        self.fuel_liters = fuel_liters

    def fuel_need(self) -> float:
        return 13.25


def test_analysis_accepts_duck_typed_protocol_object() -> None:
    summary = summarize_trips(
        [
            DuckTypedTrip("TEST-1", "Тестовий водій", 150.0, 20.0),
        ]
    )

    assert summary.trip_count == 1
    assert summary.kilometers_by_vehicle == (("TEST-1", 150.0),)
    assert summary.average_fuel_need_by_vehicle == (("TEST-1", 13.25),)


def test_summary_filters_trips_and_averages_fuel_need_by_vehicle() -> None:
    trips = [
        PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 150, 15, 1),
        CargoTrip("AA-1", "Іван", date(2026, 11, 21), 250, 50, 0),
        PassengerTrip("BC-2", "Марія", date(2026, 11, 22), 100, 10, 2),
    ]

    summary = summarize_trips(trips)

    assert summary.trip_count == 2
    assert summary.total_kilometers == 400
    assert summary.total_fuel_liters == 65
    assert summary.kilometers_by_vehicle == (("AA-1", 400.0),)
    assert summary.drivers == ("Іван", "Олена")
    assert summary.average_fuel_need_by_vehicle == (("AA-1", 15.01),)


def test_empty_summary_and_empty_selection() -> None:
    assert select_trips([]) == []
    summary = summarize_trips([])

    assert summary.trip_count == 0
    assert summary.total_kilometers == 0
    assert summary.average_fuel_need_by_vehicle == ()


def test_negative_threshold_is_rejected() -> None:
    with pytest.raises(DataError, match="minimum_kilometers"):
        select_trips([], minimum_kilometers=-1)
