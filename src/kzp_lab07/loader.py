import csv
from datetime import date
from math import isfinite
from pathlib import Path

from .errors import DataError
from .models import CargoTrip, PassengerTrip, Trip

REQUIRED_FIELDS = (
    "vehicle",
    "driver",
    "date",
    "kilometers",
    "fuel_liters",
    "type",
    "extra_value",
)


def load_trips(path: Path) -> list[Trip]:
    """Read the Lab 7 CSV and create validated trip objects."""
    try:
        with path.open("r", encoding="utf-8-sig", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                raise DataError("CSV заголовок відсутній")

            headers = [field.strip() for field in reader.fieldnames]
            if len(headers) != len(REQUIRED_FIELDS) or set(headers) != set(REQUIRED_FIELDS):
                missing = sorted(set(REQUIRED_FIELDS) - set(headers))
                extra = sorted(set(headers) - set(REQUIRED_FIELDS))
                details = []
                if missing:
                    details.append(f"відсутні поля: {', '.join(missing)}")
                if extra:
                    details.append(f"невідомі поля: {', '.join(extra)}")
                if not details:
                    details.append("заголовки мають повтори")
                raise DataError(f"Некоректний заголовок CSV: {'; '.join(details)}")
            reader.fieldnames = headers

            trips: list[Trip] = []
            for row_number, row in enumerate(reader, start=2):
                if None in row or any(value is None for value in row.values()):
                    raise DataError(f"Рядок {row_number}: неправильна кількість полів")

                try:
                    vehicle = row["vehicle"].strip()
                    driver = row["driver"].strip()
                    date_text = row["date"].strip()
                    trip_date = date.fromisoformat(date_text)
                    if trip_date.isoformat() != date_text:
                        raise ValueError("Дата має бути у форматі YYYY-MM-DD")
                    kilometers = float(row["kilometers"])
                    fuel_liters = float(row["fuel_liters"])
                    trip_type = row["type"].strip().upper()
                    extra_value = row["extra_value"].strip()
                    if not isfinite(kilometers) or not isfinite(fuel_liters):
                        raise ValueError("Числові значення мають бути скінченними")
                    if not extra_value:
                        raise ValueError("Додаткове значення не може бути порожнім")

                    if trip_type == "PASSENGER":
                        trip = PassengerTrip(
                            vehicle,
                            driver,
                            trip_date,
                            kilometers,
                            fuel_liters,
                            int(extra_value),
                        )
                    elif trip_type == "CARGO":
                        trip = CargoTrip(
                            vehicle,
                            driver,
                            trip_date,
                            kilometers,
                            fuel_liters,
                            float(extra_value),
                        )
                    else:
                        raise DataError(f"Рядок {row_number}: невідомий тип поїздки {trip_type!r}")
                except (KeyError, TypeError, ValueError) as error:
                    if isinstance(error, DataError):
                        raise
                    raise DataError(f"Рядок {row_number}: некоректні дані поїздки") from error
                trips.append(trip)
            return trips
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл: {path}") from error
    except csv.Error as error:
        raise DataError(f"Некоректний CSV-файл: {path}") from error
