package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Parses CSV documents while respecting quoted fields and embedded newlines.
 */
public final class CsvParser {
    private CsvParser() {
    }

    /**
     * Parses CSV text into rows of fields.
     *
     * @param csv CSV document
     * @return immutable rows of parsed fields
     * @throws DataStorageException if the document contains malformed quoting
     */
    public static List<List<String>> parse(String csv) throws DataStorageException {
        Objects.requireNonNull(csv, "CSV text cannot be null");
        if (csv.isEmpty()) {
            return List.of();
        }

        int start = csv.charAt(0) == '\uFEFF' ? 1 : 0;
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        State state = State.FIELD_START;
        boolean recordStarted = false;

        for (int i = start; i < csv.length(); i++) {
            char current = csv.charAt(i);
            switch (state) {
                case FIELD_START -> {
                    if (current == '"') {
                        state = State.QUOTED;
                        recordStarted = true;
                    } else if (current == ',') {
                        row.add("");
                        recordStarted = true;
                    } else if (isLineBreak(current)) {
                        row.add("");
                        rows.add(List.copyOf(row));
                        row = new ArrayList<>();
                        recordStarted = false;
                        i = skipLineFeedAfterCarriageReturn(csv, i, current);
                    } else {
                        field.append(current);
                        state = State.UNQUOTED;
                        recordStarted = true;
                    }
                }
                case UNQUOTED -> {
                    if (current == ',') {
                        row.add(field.toString());
                        field.setLength(0);
                        state = State.FIELD_START;
                    } else if (isLineBreak(current)) {
                        row.add(field.toString());
                        rows.add(List.copyOf(row));
                        row = new ArrayList<>();
                        field.setLength(0);
                        state = State.FIELD_START;
                        recordStarted = false;
                        i = skipLineFeedAfterCarriageReturn(csv, i, current);
                    } else if (current == '"') {
                        throw new DataStorageException(
                                "Unexpected quote in unquoted CSV field at index " + i);
                    } else {
                        field.append(current);
                    }
                }
                case QUOTED -> {
                    if (current == '"' && i + 1 < csv.length()
                            && csv.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else if (current == '"') {
                        state = State.AFTER_QUOTE;
                    } else {
                        field.append(current);
                    }
                }
                case AFTER_QUOTE -> {
                    if (current == ',') {
                        row.add(field.toString());
                        field.setLength(0);
                        state = State.FIELD_START;
                    } else if (isLineBreak(current)) {
                        row.add(field.toString());
                        rows.add(List.copyOf(row));
                        row = new ArrayList<>();
                        field.setLength(0);
                        state = State.FIELD_START;
                        recordStarted = false;
                        i = skipLineFeedAfterCarriageReturn(csv, i, current);
                    } else {
                        throw new DataStorageException(
                                "Unexpected character after quoted CSV field at index " + i);
                    }
                }
                default -> throw new IllegalStateException("Unknown CSV parser state");
            }
        }

        if (state == State.QUOTED) {
            throw new DataStorageException("Unclosed quoted CSV field");
        }
        if (recordStarted || !row.isEmpty() || field.length() > 0) {
            row.add(field.toString());
            rows.add(List.copyOf(row));
        }
        return List.copyOf(rows);
    }

    /**
     * Reads and parses a UTF-8 CSV file.
     *
     * @param path file to read
     * @return immutable rows of parsed fields
     * @throws DataStorageException if the file cannot be read or parsed
     */
    public static List<List<String>> read(Path path) throws DataStorageException {
        Objects.requireNonNull(path, "Input path cannot be null");
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new DataStorageException("Could not read CSV file: " + path, e);
        }
    }

    private static boolean isLineBreak(char value) {
        return value == '\r' || value == '\n';
    }

    private static int skipLineFeedAfterCarriageReturn(
            String csv, int index, char lineBreak) {
        if (lineBreak == '\r' && index + 1 < csv.length()
                && csv.charAt(index + 1) == '\n') {
            return index + 1;
        }
        return index;
    }

    private enum State {
        FIELD_START,
        UNQUOTED,
        QUOTED,
        AFTER_QUOTE
    }
}
