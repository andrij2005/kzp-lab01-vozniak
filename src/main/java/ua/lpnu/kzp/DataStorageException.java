package ua.lpnu.kzp;

/**
 * Reports an error while parsing or storing CSV data.
 */
public class DataStorageException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a descriptive message.
     *
     * @param message error description
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a descriptive message and its original cause.
     *
     * @param message error description
     * @param cause original failure
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
