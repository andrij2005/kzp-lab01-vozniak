from pathlib import Path

from .models import TripSummary


def format_report(summary: TripSummary) -> str:
    """Format the Lab 7 summary as deterministic UTF-8 text."""
    lines = [
        "ЗВІТ АВТОПАРКУ І ПОЇЗДОК (ЛР7, варіант №7)",
        f"Кількість відібраних поїздок: {summary.trip_count}",
        f"Загальна дистанція: {summary.total_kilometers:.2f} км",
        f"Сумарна витрата пального: {summary.total_fuel_liters:.2f} л",
        "Кілометри за автомобілем:",
    ]
    if summary.kilometers_by_vehicle:
        lines.extend(
            f"- {vehicle}: {kilometers:.2f} км"
            for vehicle, kilometers in summary.kilometers_by_vehicle
        )
    else:
        lines.append("- Немає записів")

    lines.append("Унікальні водії:")
    if summary.drivers:
        lines.extend(f"- {driver}" for driver in summary.drivers)
    else:
        lines.append("- Немає записів")

    lines.append("Середня скоригована витрата на 100 км за автомобілем:")
    if summary.average_fuel_need_by_vehicle:
        lines.extend(
            f"- {vehicle}: {fuel_need:.2f} л/100 км"
            for vehicle, fuel_need in summary.average_fuel_need_by_vehicle
        )
    else:
        lines.append("- Немає записів")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Create the parent directory and write a UTF-8 report."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
