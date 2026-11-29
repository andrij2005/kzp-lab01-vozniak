package ua.lpnu.kzp;

import java.util.Objects;

/**
 * Пасажирська поїздка.
 */
public final class PassengerTrip extends Trip {
    private final int passengerCount;

    public PassengerTrip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            int passengerCount) {
        super(vehicle, driver, km, fuelLiters, date, TripKind.PASSENGER);
        if (passengerCount < 0) {
            throw new IllegalArgumentException("Кількість пасажирів не може бути від'ємною");
        }
        this.passengerCount = passengerCount;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    @Override
    public double calculateFuelConsumption() {
        if (getKm() == 0) {
            return 0.0;
        }
        double baseConsumption = getFuelLiters() / getKm() * 100.0;
        return baseConsumption * (1.0 + passengerCount * 0.002);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        PassengerTrip that = (PassengerTrip) o;
        return passengerCount == that.passengerCount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), passengerCount);
    }

    @Override
    public String toString() {
        return super.toString() + ", пасажирів: " + passengerCount;
    }
}
