from pathlib import Path


def format_report(summary: dict[str, object]) -> str:
    """Format a summary as deterministic UTF-8 text."""
    lines = [
        "ЗВІТ АВТОПАРКУ І ПОЇЗДОК (ЛР6, варіант №7)",
        f"Кількість відібраних поїздок: {summary['count']}",
        f"Загальна дистанція: {float(summary['total_kilometers']):.2f} км",
        f"Сумарна витрата пального: {float(summary['total_fuel_liters']):.2f} л",
        "Кілометри за автомобілем:",
    ]
    totals = summary["kilometers_by_vehicle"]
    if totals:
        for vehicle, kilometers in sorted(totals.items()):
            lines.append(f"- {vehicle}: {kilometers:.2f} км")
    else:
        lines.append("- Немає записів")

    drivers = sorted(str(driver) for driver in summary["drivers"])
    lines.append("Унікальні водії:")
    if drivers:
        lines.extend(f"- {driver}" for driver in drivers)
    else:
        lines.append("- Немає записів")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Create the parent directory and write a UTF-8 report."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
