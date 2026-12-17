from collections.abc import Iterable
from math import isfinite

from .errors import DataError
from .models import FuelConsumer, TripSummary


def select_trips(
    trips: Iterable[FuelConsumer],
    minimum_kilometers: float = 100.0,
) -> list[FuelConsumer]:
    """Select trips whose distance is greater than the threshold."""
    if not isfinite(minimum_kilometers) or minimum_kilometers < 0:
        raise DataError("minimum_kilometers має бути скінченним невід'ємним числом")
    return [trip for trip in trips if trip.kilometers > minimum_kilometers]


def summarize_trips(
    trips: Iterable[FuelConsumer],
    minimum_kilometers: float = 100.0,
) -> TripSummary:
    """Summarize selected trips, averaging polymorphic fuel need by vehicle."""
    selected = select_trips(trips, minimum_kilometers)
    vehicles = sorted({trip.vehicle for trip in selected})
    kilometers_by_vehicle = tuple(
        (
            vehicle,
            sum(trip.kilometers for trip in selected if trip.vehicle == vehicle),
        )
        for vehicle in vehicles
    )
    average_fuel_need_by_vehicle = tuple(
        (
            vehicle,
            sum(trip.fuel_need() for trip in selected if trip.vehicle == vehicle)
            / sum(1 for trip in selected if trip.vehicle == vehicle),
        )
        for vehicle in vehicles
    )
    return TripSummary(
        trip_count=len(selected),
        total_kilometers=sum(trip.kilometers for trip in selected),
        total_fuel_liters=sum(trip.fuel_liters for trip in selected),
        kilometers_by_vehicle=kilometers_by_vehicle,
        drivers=tuple(sorted({trip.driver for trip in selected})),
        average_fuel_need_by_vehicle=average_fuel_need_by_vehicle,
    )
