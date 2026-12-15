import csv
from datetime import date
from math import isfinite
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = {"vehicle", "driver", "date", "kilometers", "fuel_liters"}


def load_records(path: Path) -> list[dict[str, object]]:
    """Read and validate a UTF-8 fleet CSV file."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                raise DataError("CSV header is missing")
            normalized_fields = [field.lstrip("\ufeff").strip() for field in reader.fieldnames]
            reader.fieldnames = normalized_fields
            if set(normalized_fields) != REQUIRED_FIELDS:
                missing = sorted(REQUIRED_FIELDS - set(normalized_fields))
                raise DataError(f"CSV header is missing fields: {', '.join(missing)}")

            records: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                try:
                    vehicle_value = row["vehicle"]
                    driver_value = row["driver"]
                    date_value = row["date"]
                    if vehicle_value is None or driver_value is None or date_value is None:
                        raise TypeError("Missing text or date value")
                    vehicle = vehicle_value.strip()
                    driver = driver_value.strip()
                    trip_date = date.fromisoformat(date_value.strip())
                    kilometers = float(row["kilometers"])
                    fuel_liters = float(row["fuel_liters"])
                except (KeyError, TypeError, ValueError) as error:
                    raise DataError(
                        f"Рядок {row_number}: некоректне поле date, kilometers або fuel_liters"
                    ) from error

                if not vehicle:
                    raise DataError(f"Рядок {row_number}: поле vehicle порожнє")
                if not driver:
                    raise DataError(f"Рядок {row_number}: поле driver порожнє")
                if not isfinite(kilometers) or kilometers < 0:
                    raise DataError(
                        f"Рядок {row_number}: поле kilometers має бути невід'ємним числом"
                    )
                if not isfinite(fuel_liters) or fuel_liters < 0:
                    raise DataError(
                        f"Рядок {row_number}: поле fuel_liters має бути невід'ємним числом"
                    )

                records.append(
                    {
                        "vehicle": vehicle,
                        "driver": driver,
                        "date": trip_date,
                        "kilometers": kilometers,
                        "fuel_liters": fuel_liters,
                    }
                )
            return records
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл: {path}") from error
