package ua.lpnu.kzp;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;

/**
 * Базова модель поїздки в автопарку.
 */
public abstract class Trip {
    private final String vehicle;
    private final String driver;
    private final double km;
    private final double fuelLiters;
    private final String date;
    private final TripKind tripKind;

    protected Trip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            TripKind tripKind) {
        this.vehicle = vehicle == null ? "" : vehicle.trim();
        this.driver = driver == null ? "" : driver.trim();
        this.km = km;
        this.fuelLiters = fuelLiters;
        this.date = date == null ? "" : date.trim();
        this.tripKind = tripKind;

        if (vehicle == null || vehicle.isBlank()) {
            throw new IllegalArgumentException("Транспортний засіб не може бути порожнім");
        }
        if (driver == null || driver.isBlank()) {
            throw new IllegalArgumentException("Ім'я водія не може бути порожнім");
        }
        if (!Double.isFinite(km) || km < 0) {
            throw new IllegalArgumentException("Кілометраж має бути скінченним невід'ємним числом");
        }
        if (!Double.isFinite(fuelLiters) || fuelLiters < 0) {
            throw new IllegalArgumentException("Кількість пального має бути скінченним невід'ємним числом");
        }
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Дата поїздки не може бути порожньою");
        }
        validateDate(date);
        if (tripKind == null) {
            throw new IllegalArgumentException("Вид поїздки не може бути порожнім");
        }
    }

    private static void validateDate(String date) {
        try {
            LocalDate.parse(date.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Дата має бути в форматі YYYY-MM-DD");
        }
    }

    public String getVehicle() {
        return vehicle;
    }

    public String getDriver() {
        return driver;
    }

    public double getKm() {
        return km;
    }

    public double getFuelLiters() {
        return fuelLiters;
    }

    public String getDate() {
        return date;
    }

    public TripKind getTripKind() {
        return tripKind;
    }

    /**
     * Повертає розрахункову витрату пального на 100 кілометрів.
     */
    public abstract double calculateFuelConsumption();

    /**
     * Створює пасажирську або вантажну поїздку з CSV-рядка.
     * Формат: vehicle;driver;km;fuelLiters;date;тип;додатковеЗначення
     */
    public static Trip fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Рядок CSV не може бути порожнім");
        }

        String[] fields = line.split(";", -1);
        if (fields.length != 7) {
            throw new IllegalArgumentException("Очікується рівно 7 полів CSV");
        }

        String vehicle = fields[0].trim();
        String driver = fields[1].trim();
        double km = Double.parseDouble(fields[2].trim());
        double fuelLiters = Double.parseDouble(fields[3].trim());
        String date = fields[4].trim();
        String type = fields[5].trim().toUpperCase(Locale.ROOT);
        String extra = fields[6].trim();

        if ("PASSENGER".equals(type) || "ПАСАЖИРСЬКА".equals(type)) {
            int passengerCount = Integer.parseInt(extra);
            return new PassengerTrip(vehicle, driver, km, fuelLiters, date, passengerCount);
        }
        if ("CARGO".equals(type) || "ВАНТАЖНА".equals(type)) {
            double cargoWeightTons = Double.parseDouble(extra);
            return new CargoTrip(vehicle, driver, km, fuelLiters, date, cargoWeightTons);
        }
        throw new IllegalArgumentException("Невідомий тип поїздки: " + fields[5].trim());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Trip trip = (Trip) o;
        return Double.compare(trip.km, km) == 0
                && Double.compare(trip.fuelLiters, fuelLiters) == 0
                && Objects.equals(vehicle, trip.vehicle)
                && Objects.equals(driver, trip.driver)
                && Objects.equals(date, trip.date)
                && tripKind == trip.tripKind;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicle, driver, km, fuelLiters, date, tripKind);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s: %s, водій %s, %.2f км, %.2f л, дата %s",
                tripKind.getDisplayName(), vehicle, driver, km, fuelLiters, date);
    }
}
