import argparse
import sys
from pathlib import Path

from .analysis import summarize_trips
from .errors import DataError
from .loader import load_trips
from .reporting import format_report, write_report


def main(argv: list[str] | None = None) -> int:
    """Load typed trips, create a summary, and write the Lab 7 report."""
    parser = argparse.ArgumentParser(description="Звіт ООП поїздок для варіанта №7")
    parser.add_argument("input_csv", type=Path)
    parser.add_argument("output_report", type=Path)
    args = parser.parse_args(argv)

    try:
        trips = load_trips(args.input_csv)
        write_report(args.output_report, format_report(summarize_trips(trips)))
    except DataError as error:
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2
    except OSError as error:
        print(f"Помилка запису звіту: {error}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
