package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripTest {
    @Test
    void createsPassengerTrip() {
        PassengerTrip trip = new PassengerTrip(
                "AA-1234-БО", "Олена Петренко", 120.5, 14.2,
                "2026-11-20", 24);

        assertEquals("AA-1234-БО", trip.getVehicle());
        assertEquals(TripKind.PASSENGER, trip.getTripKind());
        assertEquals(24, trip.getPassengerCount());
        assertTrue(trip.calculateFuelConsumption() > 0);
    }

    @Test
    void createsCargoTrip() {
        CargoTrip trip = new CargoTrip(
                "BC-7788-КХ", "Іван Коваленко", 350.0, 52.5,
                "2026-11-21", 8.4);

        assertEquals("BC-7788-КХ", trip.getVehicle());
        assertEquals(TripKind.CARGO, trip.getTripKind());
        assertEquals(8.4, trip.getCargoWeightTons());
        assertTrue(trip.calculateFuelConsumption() > 0);
    }

    @Test
    void rejectsInvalidBaseData() {
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("", "Водій", 100, 10, "2026-11-20", 2));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("AA-1", "", 100, 10, "2026-11-20", 2));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("AA-1", "Водій", -1, 10, "2026-11-20", 2));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("AA-1", "Водій", 100, Double.NaN, "2026-11-20", 2));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("AA-1", "Водій", 100, 10, "20.11.2026", 2));
    }

    @Test
    void rejectsInvalidSpecificData() {
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("AA-1", "Водій", 100, 10, "2026-11-20", -1));
        assertThrows(IllegalArgumentException.class,
                () -> new CargoTrip("BC-1", "Водій", 100, 10, "2026-11-20", Double.POSITIVE_INFINITY));
    }

    @Test
    void calculatesDifferentPolymorphicConsumption() {
        Trip passenger = new PassengerTrip(
                "AA-1", "Олена", 100, 10, "2026-11-20", 10);
        Trip cargo = new CargoTrip(
                "BC-1", "Іван", 100, 10, "2026-11-20", 5);

        assertEquals(10.0 * 1.020, passenger.calculateFuelConsumption(), 0.0001);
        assertEquals(10.0 * 1.150, cargo.calculateFuelConsumption(), 0.0001);
    }

    @Test
    void parsesCsvSubtypesAndRejectsBadRows() {
        Trip passenger = Trip.fromCsv(
                "AA-1234-БО;Олена Петренко;120.5;14.2;2026-11-20;PASSENGER;24");
        Trip cargo = Trip.fromCsv(
                "BC-7788-КХ;Іван Коваленко;350.0;52.5;2026-11-21;CARGO;8.4");

        assertTrue(passenger instanceof PassengerTrip);
        assertTrue(cargo instanceof CargoTrip);
        assertThrows(Exception.class,
                () -> Trip.fromCsv("AA-1;Водій;-10;12;2026-11-20;PASSENGER;2"));
        assertThrows(Exception.class,
                () -> Trip.fromCsv("AA-1;Водій;нечисло;12;2026-11-20;PASSENGER;2"));
    }

    @Test
    void equalsHashCodeAndHashSetAvoidDuplicates() {
        PassengerTrip first = new PassengerTrip(
                "AA-1", "Олена", 100, 10, "2026-11-20", 5);
        PassengerTrip duplicate = new PassengerTrip(
                "AA-1", "Олена", 100, 10, "2026-11-20", 5);
        PassengerTrip different = new PassengerTrip(
                "AA-1", "Олена", 101, 10, "2026-11-20", 5);

        Set<Trip> trips = new HashSet<>();
        trips.add(first);
        trips.add(duplicate);
        trips.add(different);

        assertEquals(first, duplicate);
        assertEquals(first.hashCode(), duplicate.hashCode());
        assertEquals(2, trips.size());
    }
}
