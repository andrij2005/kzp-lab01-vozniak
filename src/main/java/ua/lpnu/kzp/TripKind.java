package ua.lpnu.kzp;

/**
 * Вид поїздки в автопарку.
 */
public enum TripKind {
    PASSENGER("Пасажирська"),
    CARGO("Вантажна");

    private final String displayName;

    TripKind(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
