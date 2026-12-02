package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripStreamServiceTest {
    private final Trip firstLongest = new PassengerTrip(
            "AA-1", "Олена", 300, 30, "2026-11-22", 10);
    private final Trip secondLongestOnEarlierDate = new PassengerTrip(
            "BB-1", "Іван", 300, 30, "2026-11-20", 0);
    private final Trip sameDistanceAndDate = new CargoTrip(
            "CC-1", "Марія", 300, 30, "2026-11-20", 0);
    private final Trip fourthLongest = new CargoTrip(
            "DD-1", "Петро", 250, 25, "2026-11-23", 0);
    private final Trip fifthLongest = new PassengerTrip(
            "EE-1", "Оксана", 200, 20, "2026-11-19", 0);
    private final Trip exactly100Km = new CargoTrip(
            "FF-1", "Андрій", 100, 10, "2026-11-24", 0);
    private final Trip shortest = new PassengerTrip(
            "GG-1", "Ірина", 50, 5, "2026-11-25", 0);
    private final List<Trip> trips = List.of(
            firstLongest,
            secondLongestOnEarlierDate,
            sameDistanceAndDate,
            fourthLongest,
            fifthLongest,
            exactly100Km,
            shortest);

    @Test
    void filtersTripsStrictlyLongerThan100Km() {
        assertEquals(
                List.of(
                        firstLongest,
                        secondLongestOnEarlierDate,
                        sameDistanceAndDate,
                        fourthLongest,
                        fifthLongest),
                TripStreamService.filterTripsLongerThan100Km(trips));
    }

    @Test
    void extractsVehicleNamesAndPreservesDuplicates() {
        List<Trip> withRepeatedVehicle = List.of(
                firstLongest,
                new PassengerTrip("AA-1", "Олена", 120, 12, "2026-11-26", 0));

        assertEquals(
                List.of("AA-1", "AA-1"),
                TripStreamService.extractVehicleNames(withRepeatedVehicle));
    }

    @Test
    void groupsAveragePolymorphicFuelConsumptionByVehicle() {
        List<Trip> tripsForSameVehicles = List.of(
                new PassengerTrip("AA-1", "Олена", 100, 10, "2026-11-20", 10),
                new CargoTrip("AA-1", "Іван", 300, 30, "2026-11-21", 0),
                new CargoTrip("BB-1", "Марія", 50, 10, "2026-11-22", 2),
                new PassengerTrip("BB-1", "Петро", 150, 15, "2026-11-23", 0));

        Map<String, Double> averageByVehicle =
                TripStreamService.calculateAverageFuelConsumptionByVehicle(
                        tripsForSameVehicles);

        assertEquals(2, averageByVehicle.size());
        assertEquals(10.1, averageByVehicle.get("AA-1"), 0.0001);
        assertEquals(15.6, averageByVehicle.get("BB-1"), 0.0001);
    }

    @Test
    void calculatesKilometerSummaryStatistics() {
        DoubleSummaryStatistics statistics =
                TripStreamService.getKmStatistics(trips);

        assertEquals(7, statistics.getCount());
        assertEquals(1500.0, statistics.getSum(), 0.0001);
        assertEquals(1500.0 / 7.0, statistics.getAverage(), 0.0001);
        assertEquals(50.0, statistics.getMin(), 0.0001);
        assertEquals(300.0, statistics.getMax(), 0.0001);
    }

    @Test
    void sortsTopResultsByDistanceThenDateAndPreservesStableTies() {
        assertEquals(
                List.of(
                        secondLongestOnEarlierDate,
                        sameDistanceAndDate,
                        firstLongest,
                        fourthLongest,
                        fifthLongest),
                TripStreamService.getTopLongestTrips(trips, 5));
    }

    @Test
    void validatesTopResultLimit() {
        assertTrue(TripStreamService.getTopLongestTrips(trips, 0).isEmpty());
        assertEquals(
                trips.size(),
                TripStreamService.getTopLongestTrips(trips, trips.size() + 1).size());
        assertThrows(
                IllegalArgumentException.class,
                () -> TripStreamService.getTopLongestTrips(trips, -1));
    }

    @Test
    void findsFirstTripByVehicleAndDateOrReturnsEmpty() {
        List<Trip> duplicateSearchKeys = List.of(
                firstLongest,
                new CargoTrip("AA-1", "Іван", 125, 12, "2026-11-22", 1));

        assertEquals(
                Optional.of(firstLongest),
                TripStreamService.findTripByVehicleAndDate(
                        duplicateSearchKeys, "AA-1", "2026-11-22"));
        assertEquals(
                Optional.empty(),
                TripStreamService.findTripByVehicleAndDate(
                        duplicateSearchKeys, "missing", "2026-11-22"));
    }

    @Test
    void handlesEmptyInputForAllQueries() {
        List<Trip> emptyTrips = List.of();
        DoubleSummaryStatistics statistics =
                TripStreamService.getKmStatistics(emptyTrips);

        assertTrue(TripStreamService.filterTripsLongerThan100Km(emptyTrips).isEmpty());
        assertTrue(TripStreamService.extractVehicleNames(emptyTrips).isEmpty());
        assertTrue(TripStreamService
                .calculateAverageFuelConsumptionByVehicle(emptyTrips)
                .isEmpty());
        assertEquals(0, statistics.getCount());
        assertEquals(0.0, statistics.getSum());
        assertEquals(Double.POSITIVE_INFINITY, statistics.getMin());
        assertEquals(Double.NEGATIVE_INFINITY, statistics.getMax());
        assertTrue(TripStreamService.getTopLongestTrips(emptyTrips, 5).isEmpty());
        assertFalse(TripStreamService
                .findTripByVehicleAndDate(emptyTrips, "AA-1", "2026-11-20")
                .isPresent());
    }

    @Test
    void doesNotModifyInputCollection() {
        List<Trip> before = List.copyOf(trips);

        TripStreamService.filterTripsLongerThan100Km(trips);
        TripStreamService.extractVehicleNames(trips);
        TripStreamService.calculateAverageFuelConsumptionByVehicle(trips);
        TripStreamService.getKmStatistics(trips);
        TripStreamService.getTopLongestTrips(trips, 5);
        TripStreamService.findTripByVehicleAndDate(
                trips, "AA-1", "2026-11-22");

        assertEquals(before, trips);
    }
}
