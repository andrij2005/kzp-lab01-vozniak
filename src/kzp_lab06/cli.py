import argparse
import sys
from pathlib import Path

from .analysis import make_summary
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def main(argv: list[str] | None = None) -> int:
    """Run CSV loading, analysis and report generation."""
    parser = argparse.ArgumentParser(description="Побудувати звіт поїздок для варіанта №7")
    parser.add_argument("input_csv", type=Path)
    parser.add_argument("output_report", type=Path)
    args = parser.parse_args(argv)

    try:
        records = load_records(args.input_csv)
        summary = make_summary(
            records,
            "kilometers",
            "fuel_liters",
            kilometers="Кілометри",
            fuel_liters="Пальне",
        )
        write_report(args.output_report, format_report(summary))
    except DataError as error:
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2
    except OSError as error:
        print(f"Помилка запису звіту: {error}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
