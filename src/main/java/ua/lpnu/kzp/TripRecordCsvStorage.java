package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Reads and writes repositories of trip records as CSV files.
 */
public final class TripRecordCsvStorage {
    private TripRecordCsvStorage() {
    }

    /**
     * Reads trip records from a UTF-8 CSV file into a repository.
     *
     * @param path CSV file to read
     * @return repository containing the parsed records
     * @throws DataStorageException if the file or any record is invalid
     */
    public static Repository<TripRecord> read(Path path) throws DataStorageException {
        List<List<String>> rows = CsvParser.read(path);
        Repository<TripRecord> repository = new Repository<>();
        if (rows.isEmpty()) {
            return repository;
        }

        List<String> headers = rows.get(0);
        TripRecord.validateCsvHeaders(headers);
        for (int i = 1; i < rows.size(); i++) {
            repository.add(TripRecord.fromCsvRow(headers, rows.get(i)));
        }
        return repository;
    }

    /**
     * Writes repository records to a UTF-8 CSV file.
     *
     * @param path destination CSV file
     * @param repository records to write
     * @throws DataStorageException if the records cannot be exported or written
     */
    public static void write(Path path, Repository<TripRecord> repository)
            throws DataStorageException {
        Objects.requireNonNull(repository, "Trip repository cannot be null");
        CsvExporter.write(path, TripRecord.class, repository.all());
    }
}
