from collections.abc import Iterable

from .errors import DataError


def select_trips(
    records: Iterable[dict[str, object]],
    minimum_kilometers: float = 100.0,
) -> list[dict[str, object]]:
    """Select trips whose distance is greater than the threshold."""
    if minimum_kilometers < 0:
        raise DataError("minimum_kilometers не може бути від'ємним")
    return [record for record in records if float(record["kilometers"]) > minimum_kilometers]


def kilometers_by_vehicle(
    records: Iterable[dict[str, object]],
) -> dict[str, float]:
    """Sum kilometers for each vehicle in deterministic order."""
    items = list(records)
    vehicles = {str(record["vehicle"]) for record in items}
    return {
        vehicle: sum(
            float(record["kilometers"]) for record in items if str(record["vehicle"]) == vehicle
        )
        for vehicle in sorted(vehicles)
    }


def unique_drivers(records: Iterable[dict[str, object]]) -> set[str]:
    """Return the unique set of trip drivers."""
    return {str(record["driver"]) for record in records}


def make_summary(
    records: list[dict[str, object]],
    *metrics: str,
    minimum_kilometers: float = 100.0,
    **labels: str,
) -> dict[str, object]:
    """Build a report summary with positional metrics and named labels."""
    selected = select_trips(records, minimum_kilometers)
    result: dict[str, object] = {
        "count": len(selected),
        "kilometers_by_vehicle": kilometers_by_vehicle(selected),
        "drivers": unique_drivers(selected),
        "total_kilometers": sum(float(record["kilometers"]) for record in selected),
        "total_fuel_liters": sum(float(record["fuel_liters"]) for record in selected),
    }
    for metric in metrics:
        if metric not in {"kilometers", "fuel_liters"}:
            raise DataError(f"Невідома метрика: {metric}")
        result[labels.get(metric, metric)] = sum(float(record[metric]) for record in selected)
    return result
