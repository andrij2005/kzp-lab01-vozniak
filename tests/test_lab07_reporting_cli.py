import csv
from pathlib import Path

from kzp_lab06.analysis import make_summary as make_legacy_summary
from kzp_lab06.loader import load_records
from kzp_lab06.reporting import format_report as format_legacy_report
from kzp_lab07.analysis import summarize_trips
from kzp_lab07.cli import main
from kzp_lab07.loader import load_trips
from kzp_lab07.models import TripSummary
from kzp_lab07.reporting import format_report, write_report


def test_lab07_preserves_legacy_report_metrics_for_the_same_records(
    tmp_path: Path,
) -> None:
    lab07_csv = Path("data/trips-lab07.csv")
    legacy_csv = tmp_path / "legacy-trips.csv"
    legacy_fields = ("vehicle", "driver", "date", "kilometers", "fuel_liters")

    with lab07_csv.open("r", encoding="utf-8", newline="") as source:
        rows = list(csv.DictReader(source))
    with legacy_csv.open("w", encoding="utf-8", newline="") as target:
        writer = csv.DictWriter(target, fieldnames=legacy_fields)
        writer.writeheader()
        writer.writerows({field: row[field] for field in legacy_fields} for row in rows)

    legacy_report = format_legacy_report(make_legacy_summary(load_records(legacy_csv)))
    lab07_report = format_report(summarize_trips(load_trips(lab07_csv)))

    assert set(legacy_report.splitlines()[1:]) <= set(lab07_report.splitlines())


def test_report_includes_legacy_totals_and_per_vehicle_fuel_need(
    tmp_path: Path,
) -> None:
    summary = TripSummary(
        trip_count=1,
        total_kilometers=150.0,
        total_fuel_liters=20.0,
        kilometers_by_vehicle=(("AA-1", 150.0),),
        drivers=("Олена",),
        average_fuel_need_by_vehicle=(("AA-1", 13.5),),
    )
    report = format_report(summary)
    path = tmp_path / "nested" / "report.txt"

    write_report(path, report)

    assert path.read_text(encoding="utf-8") == report
    assert "Загальна дистанція: 150.00 км" in report
    assert "- AA-1: 13.50 л/100 км" in report


def test_report_handles_empty_input() -> None:
    report = format_report(TripSummary(0, 0.0, 0.0, (), (), ()))

    assert report.count("- Немає записів") == 3


def test_lab07_cli_writes_a_separate_report(tmp_path: Path) -> None:
    input_path = Path("data/trips-lab07.csv")
    output_path = tmp_path / "trip-report-lab07.txt"

    assert main([str(input_path), str(output_path)]) == 0
    report = output_path.read_text(encoding="utf-8")
    assert "ЛР7, варіант №7" in report
    assert "Середня скоригована витрата на 100 км за автомобілем:" in report


def test_lab07_cli_returns_nonzero_for_invalid_input(
    tmp_path: Path,
    capsys,
) -> None:
    input_path = tmp_path / "bad.csv"
    input_path.write_text(
        "vehicle,driver,date,kilometers,fuel_liters,type,extra_value\n"
        "AA-1,Олена,2026-11-20,wrong,14,PASSENGER,3\n",
        encoding="utf-8",
    )
    output_path = tmp_path / "report.txt"

    assert main([str(input_path), str(output_path)]) == 2
    assert "Помилка даних" in capsys.readouterr().err
