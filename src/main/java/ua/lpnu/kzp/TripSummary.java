package ua.lpnu.kzp;

/**
 * Підсумкові показники поїздок.
 */
public record TripSummary(
        int validCount,
        double totalKm,
        double averageFuelConsumption,
        double longestTripKm,
        String longestTripDescription) {}
