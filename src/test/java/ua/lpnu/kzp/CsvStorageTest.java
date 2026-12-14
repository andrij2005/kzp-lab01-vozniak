package ua.lpnu.kzp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvStorageTest {
    private static final List<String> HEADERS =
            List.of("дата", "водій", "пальне", "кілометраж", "авто");

    @TempDir
    Path temporaryDirectory;

    @Test
    void exportsSortedHeadersAndRoundTripsQuotedMultilineValues() throws Exception {
        TripRecord record = new TripRecord(
                "Авто, \"особливе\"\nрядок",
                "Іван, Іваненко",
                LocalDate.of(2026, 11, 20),
                120.5,
                14.2);

        String csv = CsvExporter.toCsv(TripRecord.class, List.of(record));
        List<List<String>> rows = CsvParser.parse(csv);

        assertEquals(HEADERS, rows.get(0));
        assertTrue(csv.contains("\"Авто, \"\"особливе\"\"\nрядок\""));
        assertEquals(record, TripRecord.fromCsvRow(rows.get(0), rows.get(1)));
    }

    @Test
    void exportsHeaderForEmptyCollectionAndReadsAnEmptyFile() throws Exception {
        assertEquals(
                List.of(HEADERS),
                CsvParser.parse(CsvExporter.toCsv(TripRecord.class, List.of())));

        Path emptyCsv = temporaryDirectory.resolve("empty.csv");
        Files.writeString(emptyCsv, "", StandardCharsets.UTF_8);
        assertTrue(TripRecordCsvStorage.read(emptyCsv).all().isEmpty());
    }

    @Test
    void loadsRequiredSampleDataAndFindsRecordByCompositeKey() throws Exception {
        Path sampleCsv = Path.of("src", "test", "resources", "lab05", "trips.csv");
        Repository<TripRecord> repository = TripRecordCsvStorage.read(sampleCsv);
        Path roundTripCsv = temporaryDirectory.resolve("round-trip/trips.csv");
        TripRecordCsvStorage.write(roundTripCsv, repository);
        Repository<TripRecord> restoredRepository =
                TripRecordCsvStorage.read(roundTripCsv);

        List<TripRecord> matchingRecords = repository.find(record ->
                record.vehicle().equals("AA-1234-БО")
                        && record.date().equals(LocalDate.of(2026, 11, 20)));
        assertEquals(5, repository.all().size());
        assertEquals(repository.all(), restoredRepository.all());
        assertEquals(1, matchingRecords.size());
        assertEquals("Олена Петренко", matchingRecords.get(0).driver());
    }

    @Test
    void rejectsMalformedCsvAndRowsWithUnexpectedColumns() throws Exception {
        assertThrows(DataStorageException.class, () -> CsvParser.parse("\"unfinished"));
        assertThrows(
                DataStorageException.class,
                () -> TripRecord.fromCsvRow(HEADERS, List.of("2026-11-20", "Іван")));

        Path malformedCsv =
                Path.of("src", "test", "resources", "lab05", "malformed.csv");
        assertThrows(DataStorageException.class, () -> CsvParser.read(malformedCsv));
        assertThrows(
                DataStorageException.class,
                () -> TripRecordCsvStorage.read(malformedCsv));
    }

    @Test
    void rejectsInvalidDatesNumbersAndOutOfRangeMeasurements() {
        DataStorageException invalidDate = assertThrows(
                DataStorageException.class,
                () -> TripRecord.fromCsvRow(
                        HEADERS,
                        List.of("20-11-2026", "Іван", "14.2", "120.5", "Авто")));
        DataStorageException invalidNumber = assertThrows(
                DataStorageException.class,
                () -> TripRecord.fromCsvRow(
                        HEADERS,
                        List.of("2026-11-20", "Іван", "не число", "120.5", "Авто")));
        DataStorageException negativeMeasurement = assertThrows(
                DataStorageException.class,
                () -> TripRecord.fromCsvRow(
                        HEADERS,
                        List.of("2026-11-20", "Іван", "14.2", "-1", "Авто")));
        DataStorageException nonFiniteMeasurement = assertThrows(
                DataStorageException.class,
                () -> TripRecord.fromCsvRow(
                        HEADERS,
                        List.of("2026-11-20", "Іван", "NaN", "120.5", "Авто")));

        assertInstanceOf(DateTimeParseException.class, invalidDate.getCause());
        assertInstanceOf(NumberFormatException.class, invalidNumber.getCause());
        assertInstanceOf(IllegalArgumentException.class, negativeMeasurement.getCause());
        assertInstanceOf(IllegalArgumentException.class, nonFiniteMeasurement.getCause());
        assertThrows(
                IllegalArgumentException.class,
                () -> new TripRecord("Авто", "Іван", LocalDate.now(), -1, 14.2));
    }

    @Test
    void writesUtf8AndReplacesExistingFileContents() throws Exception {
        Path csvPath = temporaryDirectory.resolve("records.csv");
        Files.writeString(csvPath, "old content that must disappear", StandardCharsets.UTF_8);
        TripRecord record = new TripRecord(
                "Авто", "Водій", LocalDate.of(2026, 11, 20), 120.5, 14.2);

        CsvExporter.write(csvPath, TripRecord.class, List.of(record));

        String writtenCsv = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parse(writtenCsv);
        assertEquals(record, TripRecord.fromCsvRow(rows.get(0), rows.get(1)));
        assertFalse(writtenCsv.contains("old content"));
    }

    @Test
    void wrapsFileErrorsAndPreservesTheirCause() {
        TripRecord record = new TripRecord(
                "Авто", "Водій", LocalDate.of(2026, 11, 20), 120.5, 14.2);

        DataStorageException error = assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(
                        temporaryDirectory,
                        TripRecord.class,
                        List.of(record)));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void wrapsFileReadErrorsAndPreservesTheirCause() {
        Path missingCsv = temporaryDirectory.resolve("missing.csv");

        DataStorageException error = assertThrows(
                DataStorageException.class,
                () -> CsvParser.read(missingCsv));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void exportsAnyAnnotatedTypeAndRejectsTypesWithoutCsvFields() throws Exception {
        GenericRecord record = new GenericRecord("second", "first");

        assertEquals(
                "first-column,second-column\nfirst,second",
                CsvExporter.toCsv(GenericRecord.class, List.of(record)));
        assertThrows(
                DataStorageException.class,
                () -> CsvExporter.toCsv(PlainRecord.class, List.of(new PlainRecord())));
    }

    @Test
    void exposesCsvColumnAtRuntimeOnFields() throws Exception {
        assertEquals(
                RetentionPolicy.RUNTIME,
                CsvColumn.class.getAnnotation(Retention.class).value());
        assertEquals(
                "авто",
                TripRecord.class.getDeclaredField("vehicle")
                        .getAnnotation(CsvColumn.class)
                        .value());
    }

    private static final class GenericRecord {
        @CsvColumn("second-column")
        private final String zebra;

        @CsvColumn("first-column")
        private final String alpha;

        private GenericRecord(String zebra, String alpha) {
            this.zebra = zebra;
            this.alpha = alpha;
        }
    }

    private static final class PlainRecord {
    }
}
