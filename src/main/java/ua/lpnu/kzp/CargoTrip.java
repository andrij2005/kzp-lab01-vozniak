package ua.lpnu.kzp;

import java.util.Objects;

/**
 * Вантажна поїздка.
 */
public final class CargoTrip extends Trip {
    private final double cargoWeightTons;

    public CargoTrip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            double cargoWeightTons) {
        super(vehicle, driver, km, fuelLiters, date, TripKind.CARGO);
        if (!Double.isFinite(cargoWeightTons) || cargoWeightTons < 0) {
            throw new IllegalArgumentException("Вага вантажу має бути скінченним невід'ємним числом");
        }
        this.cargoWeightTons = cargoWeightTons;
    }

    public double getCargoWeightTons() {
        return cargoWeightTons;
    }

    @Override
    public double calculateFuelConsumption() {
        if (getKm() == 0) {
            return 0.0;
        }
        double baseConsumption = getFuelLiters() / getKm() * 100.0;
        return baseConsumption * (1.0 + cargoWeightTons * 0.03);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        CargoTrip that = (CargoTrip) o;
        return Double.compare(that.cargoWeightTons, cargoWeightTons) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cargoWeightTons);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(java.util.Locale.ROOT, ", вантаж: %.2f т", cargoWeightTons);
    }
}
