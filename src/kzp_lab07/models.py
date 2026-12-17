from abc import ABC, abstractmethod
from dataclasses import dataclass
from datetime import date as Date
from math import isfinite
from types import NotImplementedType
from typing import Protocol


class FuelConsumer(Protocol):
    """Describes trips that expose common fields and adjusted fuel consumption."""

    vehicle: str
    driver: str
    kilometers: float
    fuel_liters: float

    def fuel_need(self) -> float:
        """Return adjusted fuel consumption in liters per 100 kilometers."""
        ...


def _validated_nonnegative_number(value: int | float, field: str) -> float:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise ValueError(f"{field} має бути числом")
    try:
        numeric_value = float(value)
    except OverflowError as error:
        raise ValueError(f"{field} має бути скінченним числом") from error
    if not isfinite(numeric_value) or numeric_value < 0:
        raise ValueError(f"{field} має бути скінченним невід'ємним числом")
    return numeric_value


class Trip(ABC):
    """Base trip with validated shared data and a polymorphic fuel calculation."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: Date,
        kilometers: int | float,
        fuel_liters: int | float,
    ) -> None:
        if not isinstance(vehicle, str) or not vehicle.strip():
            raise ValueError("Транспортний засіб не може бути порожнім")
        if not isinstance(driver, str) or not driver.strip():
            raise ValueError("Ім'я водія не може бути порожнім")
        if not isinstance(trip_date, Date):
            raise ValueError("Дата поїздки має бути датою")

        self._vehicle = vehicle.strip()
        self._driver = driver.strip()
        self._trip_date = trip_date
        self.kilometers = kilometers
        self.fuel_liters = fuel_liters

    @property
    def vehicle(self) -> str:
        """Return the vehicle identifier."""
        return self._vehicle

    @property
    def driver(self) -> str:
        """Return the driver's name."""
        return self._driver

    @property
    def trip_date(self) -> Date:
        """Return the trip date."""
        return self._trip_date

    @property
    def kilometers(self) -> float:
        """Return the trip distance in kilometers."""
        return self._kilometers

    @kilometers.setter
    def kilometers(self, value: int | float) -> None:
        """Set a finite, nonnegative trip distance."""
        self._kilometers = _validated_nonnegative_number(value, "Кілометраж")

    @property
    def fuel_liters(self) -> float:
        """Return the amount of fuel used by the trip."""
        return self._fuel_liters

    @fuel_liters.setter
    def fuel_liters(self, value: int | float) -> None:
        """Set a finite, nonnegative amount of fuel."""
        self._fuel_liters = _validated_nonnegative_number(value, "Кількість пального")

    @abstractmethod
    def fuel_need(self) -> float:
        """Return adjusted fuel consumption in liters per 100 kilometers."""

    def _specific_state(self) -> tuple[object, ...]:
        return ()

    def _specific_repr(self) -> tuple[str, ...]:
        return ()

    def _identity(self) -> tuple[object, ...]:
        return (
            self.vehicle,
            self.driver,
            self.trip_date,
            self.kilometers,
            self.fuel_liters,
            *self._specific_state(),
        )

    def __str__(self) -> str:
        return f"{type(self).__name__} {self.vehicle}: {self.fuel_need():.2f} л/100 км"

    def __repr__(self) -> str:
        fields = (
            f"vehicle={self.vehicle!r}",
            f"driver={self.driver!r}",
            f"trip_date={self.trip_date!r}",
            f"kilometers={self.kilometers!r}",
            f"fuel_liters={self.fuel_liters!r}",
            *self._specific_repr(),
        )
        return f"{type(self).__name__}({', '.join(fields)})"

    def __eq__(self, other: object) -> bool | NotImplementedType:
        if not isinstance(other, Trip) or type(self) is not type(other):
            return NotImplemented
        return self._identity() == other._identity()


class PassengerTrip(Trip):
    """Trip whose fuel consumption increases with passenger count."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: Date,
        kilometers: int | float,
        fuel_liters: int | float,
        passenger_count: int,
    ) -> None:
        super().__init__(vehicle, driver, trip_date, kilometers, fuel_liters)
        self.passenger_count = passenger_count

    @property
    def passenger_count(self) -> int:
        """Return the number of passengers."""
        return self._passenger_count

    @passenger_count.setter
    def passenger_count(self, value: int) -> None:
        """Set a nonnegative passenger count."""
        if isinstance(value, bool) or not isinstance(value, int) or value < 0:
            raise ValueError("Кількість пасажирів має бути невід'ємним цілим числом")
        self._passenger_count = value

    def fuel_need(self) -> float:
        """Apply a 0.2% adjustment for each passenger."""
        if self.kilometers == 0:
            return 0.0
        base_consumption = self.fuel_liters / self.kilometers * 100.0
        return base_consumption * (1.0 + self.passenger_count * 0.002)

    def _specific_state(self) -> tuple[object, ...]:
        return (self.passenger_count,)

    def _specific_repr(self) -> tuple[str, ...]:
        return (f"passenger_count={self.passenger_count!r}",)


class CargoTrip(Trip):
    """Trip whose fuel consumption increases with cargo weight."""

    def __init__(
        self,
        vehicle: str,
        driver: str,
        trip_date: Date,
        kilometers: int | float,
        fuel_liters: int | float,
        cargo_weight_tons: int | float,
    ) -> None:
        super().__init__(vehicle, driver, trip_date, kilometers, fuel_liters)
        self.cargo_weight_tons = cargo_weight_tons

    @property
    def cargo_weight_tons(self) -> float:
        """Return the cargo weight in metric tons."""
        return self._cargo_weight_tons

    @cargo_weight_tons.setter
    def cargo_weight_tons(self, value: int | float) -> None:
        """Set a finite, nonnegative cargo weight."""
        self._cargo_weight_tons = _validated_nonnegative_number(value, "Вага вантажу")

    def fuel_need(self) -> float:
        """Apply a 3% adjustment for each ton of cargo."""
        if self.kilometers == 0:
            return 0.0
        base_consumption = self.fuel_liters / self.kilometers * 100.0
        return base_consumption * (1.0 + self.cargo_weight_tons * 0.03)

    def _specific_state(self) -> tuple[object, ...]:
        return (self.cargo_weight_tons,)

    def _specific_repr(self) -> tuple[str, ...]:
        return (f"cargo_weight_tons={self.cargo_weight_tons!r}",)


@dataclass(frozen=True)
class TripSummary:
    """Immutable aggregate of selected trips."""

    trip_count: int
    total_kilometers: float
    total_fuel_liters: float
    kilometers_by_vehicle: tuple[tuple[str, float], ...]
    drivers: tuple[str, ...]
    average_fuel_need_by_vehicle: tuple[tuple[str, float], ...]
