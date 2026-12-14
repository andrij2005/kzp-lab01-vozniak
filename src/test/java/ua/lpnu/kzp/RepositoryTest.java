package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RepositoryTest {
    @Test
    void storesRecordsAndReturnsAnImmutableSnapshot() {
        Repository<TripRecord> repository = new Repository<>();
        TripRecord record = new TripRecord(
                "AA-123", "Олена", LocalDate.of(2026, 11, 20), 120.5, 14.2);

        repository.add(record);
        List<TripRecord> snapshot = repository.all();

        assertEquals(List.of(record), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(record));
        assertEquals(List.of(record), repository.all());
    }

    @Test
    void findsRecordsUsingPredicateOfASupertypeAndRejectsNull() {
        Repository<TripRecord> repository = new Repository<>();
        TripRecord record = new TripRecord(
                "AA-123", "Олена", LocalDate.of(2026, 11, 20), 120.5, 14.2);
        repository.add(record);
        Predicate<Object> vehiclePredicate =
                value -> value instanceof TripRecord trip && trip.vehicle().equals("AA-123");

        assertEquals(List.of(record), repository.find(vehiclePredicate));
        assertThrows(NullPointerException.class, () -> repository.add(null));
    }
}
