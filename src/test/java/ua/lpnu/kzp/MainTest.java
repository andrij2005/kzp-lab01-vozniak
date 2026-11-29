package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void calculatesRequiredSummaryForVariantSeven() {
        Trip passenger = new PassengerTrip(
                "AA-1", "Олена", 100, 10, "2026-11-20", 20);
        Trip cargo = new CargoTrip(
                "BC-1", "Іван", 300, 40, "2026-11-21", 5);

        TripSummary summary = Main.calculateSummary(List.of(passenger, cargo));

        assertEquals(2, summary.validCount());
        assertEquals(400.0, summary.totalKm(), 0.0001);
        assertEquals(12.5, summary.averageFuelConsumption(), 0.0001);
        assertEquals(300.0, summary.longestTripKm(), 0.0001);
    }

    @Test
    void returnsZeroAverageWhenThereAreNoTrips() {
        TripSummary summary = Main.calculateSummary(List.of());

        assertEquals(0, summary.validCount());
        assertEquals(0.0, summary.totalKm(), 0.0001);
        assertEquals(0.0, summary.averageFuelConsumption(), 0.0001);
        assertEquals(0.0, summary.longestTripKm(), 0.0001);
    }
}
