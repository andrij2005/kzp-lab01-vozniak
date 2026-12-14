package ua.lpnu.kzp;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable CSV record for a vehicle trip.
 *
 * @param vehicle vehicle identifier
 * @param driver driver name
 * @param date trip date
 * @param kilometers distance travelled
 * @param fuelLiters fuel consumed
 */
public record TripRecord(
        @CsvColumn("авто") String vehicle,
        @CsvColumn("водій") String driver,
        @CsvColumn("дата") LocalDate date,
        @CsvColumn("кілометраж") double kilometers,
        @CsvColumn("пальне") double fuelLiters) {
    private static final Set<String> CSV_HEADERS =
            Set.of("авто", "водій", "дата", "кілометраж", "пальне");

    /**
     * Validates the values of this trip record.
     */
    public TripRecord {
        Objects.requireNonNull(vehicle, "Vehicle cannot be null");
        Objects.requireNonNull(driver, "Driver cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        if (vehicle.isBlank()) {
            throw new IllegalArgumentException("Vehicle cannot be blank");
        }
        if (driver.isBlank()) {
            throw new IllegalArgumentException("Driver cannot be blank");
        }
        if (!Double.isFinite(kilometers) || kilometers < 0) {
            throw new IllegalArgumentException("Kilometers must be finite and non-negative");
        }
        if (!Double.isFinite(fuelLiters) || fuelLiters < 0) {
            throw new IllegalArgumentException("Fuel must be finite and non-negative");
        }
    }

    /**
     * Creates a trip from a parsed CSV header and row.
     *
     * @param headers CSV column names
     * @param values parsed values for one record
     * @return restored trip record
     * @throws DataStorageException if the row is malformed or contains invalid values
     */
    public static TripRecord fromCsvRow(List<String> headers, List<String> values)
            throws DataStorageException {
        Objects.requireNonNull(headers, "CSV headers cannot be null");
        Objects.requireNonNull(values, "CSV values cannot be null");
        validateCsvHeaders(headers);
        if (values.size() != headers.size()) {
            throw new DataStorageException("A trip CSV row must contain exactly five columns");
        }

        Map<String, String> row = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            row.put(headers.get(i), values.get(i));
        }

        try {
            return new TripRecord(
                    row.get("авто"),
                    row.get("водій"),
                    LocalDate.parse(row.get("дата")),
                    Double.parseDouble(row.get("кілометраж")),
                    Double.parseDouble(row.get("пальне")));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new DataStorageException("Invalid trip CSV values", e);
        }
    }

    static void validateCsvHeaders(List<String> headers) throws DataStorageException {
        if (headers.size() != CSV_HEADERS.size()) {
            throw new DataStorageException("A trip CSV header must contain exactly five columns");
        }

        Set<String> seenHeaders = new HashSet<>();
        for (String header : headers) {
            if (!CSV_HEADERS.contains(header) || !seenHeaders.add(header)) {
                throw new DataStorageException("Unknown or duplicate trip CSV header: " + header);
            }
        }
    }
}
