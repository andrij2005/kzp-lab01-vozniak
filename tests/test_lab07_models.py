from dataclasses import FrozenInstanceError
from datetime import date

import pytest

from kzp_lab07.models import CargoTrip, PassengerTrip, TripSummary


def test_subtypes_apply_their_load_adjustments() -> None:
    passenger_trip = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 100, 10, 5)
    cargo_trip = CargoTrip("BC-2", "Іван", date(2026, 11, 21), 100, 10, 2)

    assert passenger_trip.fuel_need() == pytest.approx(10.1)
    assert cargo_trip.fuel_need() == pytest.approx(10.6)


def test_zero_distance_has_zero_fuel_need() -> None:
    trip = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 0, 10, 2)

    assert trip.fuel_need() == 0.0


@pytest.mark.parametrize("value", [0, 12.5])
def test_kilometers_setter_accepts_nonnegative_finite_values(value: float) -> None:
    trip = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 10, 1, 0)

    trip.kilometers = value

    assert trip.kilometers == value


@pytest.mark.parametrize(
    "value",
    [-1, float("nan"), float("inf"), True, 10**1000],
)
def test_kilometers_setter_rejects_invalid_values(value: float) -> None:
    trip = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 10, 1, 0)

    with pytest.raises(ValueError):
        trip.kilometers = value


def test_equality_includes_subtype_data_and_repr_is_diagnostic() -> None:
    first = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 100, 10, 2)
    duplicate = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 100, 10, 2)
    different_load = PassengerTrip("AA-1", "Олена", date(2026, 11, 20), 100, 10, 3)
    cargo = CargoTrip("AA-1", "Олена", date(2026, 11, 20), 100, 10, 2)

    assert first == duplicate
    assert first != different_load
    assert first != cargo
    assert str(first).startswith("PassengerTrip AA-1:")
    assert "passenger_count=2" in repr(first)
    assert first != object()


def test_summary_is_frozen() -> None:
    summary = TripSummary(0, 0.0, 0.0, (), (), ())

    with pytest.raises(FrozenInstanceError):
        summary.trip_count = 1
