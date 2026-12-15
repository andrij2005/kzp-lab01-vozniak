from pathlib import Path

from kzp_lab06.reporting import format_report, write_report


def test_report_is_deterministic_and_written_as_utf8(tmp_path: Path) -> None:
    summary = {
        "count": 2,
        "total_kilometers": 350.0,
        "total_fuel_liters": 50.0,
        "kilometers_by_vehicle": {"A": 150.0, "B": 200.0},
        "drivers": {"Олена", "Іван"},
    }
    text = format_report(summary)
    path = tmp_path / "nested" / "report.txt"

    write_report(path, text)

    assert path.read_text(encoding="utf-8") == text
    assert "- A: 150.00 км" in text
    assert "- B: 200.00 км" in text


def test_report_handles_empty_summary() -> None:
    text = format_report(
        {
            "count": 0,
            "total_kilometers": 0.0,
            "total_fuel_liters": 0.0,
            "kilometers_by_vehicle": {},
            "drivers": set(),
        }
    )
    assert "Немає записів" in text
