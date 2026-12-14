package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Exports annotated object fields to a CSV document.
 */
public final class CsvExporter {
    private CsvExporter() {
    }

    /**
     * Builds a CSV document for the annotated fields of the supplied type.
     *
     * @param type record type, also used to create headers for empty input
     * @param records records to export
     * @param <T> record type
     * @return CSV document
     * @throws DataStorageException if fields cannot be accessed or no CSV fields exist
     */
    public static <T> String toCsv(Class<T> type, List<T> records)
            throws DataStorageException {
        Objects.requireNonNull(type, "Record type cannot be null");
        Objects.requireNonNull(records, "Records cannot be null");
        List<Field> fields = getCsvFields(type);
        StringBuilder csv = new StringBuilder();

        appendRow(csv, fields.stream()
                .map(field -> field.getAnnotation(CsvColumn.class).value())
                .toList());

        for (T record : records) {
            if (record == null) {
                throw new DataStorageException("CSV records cannot contain null");
            }
            if (!type.isInstance(record)) {
                throw new DataStorageException("Record does not match the declared CSV type");
            }
            List<String> values = new ArrayList<>(fields.size());
            for (Field field : fields) {
                values.add(readField(field, record));
            }
            csv.append('\n');
            appendRow(csv, values);
        }
        return csv.toString();
    }

    /**
     * Writes a CSV document as UTF-8, replacing any existing file contents.
     *
     * @param path destination path
     * @param type record type
     * @param records records to export
     * @param <T> record type
     * @throws DataStorageException if export or file writing fails
     */
    public static <T> void write(Path path, Class<T> type, List<T> records)
            throws DataStorageException {
        Objects.requireNonNull(path, "Output path cannot be null");
        String csv = toCsv(type, records);
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    path,
                    csv,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new DataStorageException("Could not write CSV file: " + path, e);
        }
    }

    private static List<Field> getCsvFields(Class<?> type) throws DataStorageException {
        List<Field> fields = Arrays.stream(type.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                .sorted(Comparator.comparing(Field::getName))
                .toList();
        if (fields.isEmpty()) {
            throw new DataStorageException(
                    "No fields annotated with @CsvColumn in " + type.getName());
        }

        for (Field field : fields) {
            try {
                if (!field.trySetAccessible()) {
                    throw new DataStorageException(
                            "Cannot access CSV field " + field.getName());
                }
            } catch (SecurityException e) {
                throw new DataStorageException(
                        "Cannot access CSV field " + field.getName(), e);
            }
        }
        return fields;
    }

    private static String readField(Field field, Object record) throws DataStorageException {
        try {
            Object value = field.get(record);
            if (value == null) {
                throw new DataStorageException(
                        "CSV field cannot be null: " + field.getName());
            }
            return value.toString();
        } catch (IllegalAccessException e) {
            throw new DataStorageException(
                    "Cannot read CSV field " + field.getName(), e);
        }
    }

    private static void appendRow(StringBuilder csv, List<String> values) {
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                csv.append(',');
            }
            csv.append(escape(values.get(i)));
        }
    }

    private static String escape(String value) {
        if (value.indexOf(',') < 0
                && value.indexOf('"') < 0
                && value.indexOf('\r') < 0
                && value.indexOf('\n') < 0) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
