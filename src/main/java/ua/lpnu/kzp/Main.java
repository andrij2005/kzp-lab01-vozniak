package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Головний клас програми «Автопарк і поїздки».
 */
public class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");

        for (int i = 0; i < args.length; i++) {
            if ("--help".equals(args[i])) {
                System.out.print(
                        "Використання: java -jar lab01-1.0.0-all.jar [--input файл] [--output файл]%n"
                                .replace("%n", System.lineSeparator()));
                return;
            }
            if ("--input".equals(args[i]) && i + 1 < args.length) {
                inputPath = Path.of(args[++i]);
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                outputPath = Path.of(args[++i]);
            }
        }

        if (!Files.exists(inputPath)) {
            System.err.println("Вхідний файл не знайдено: " + inputPath);
            return;
        }

        List<Trip> trips = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;

        try {
            List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isBlank()) {
                    continue;
                }
                totalRows++;
                try {
                    trips.add(Trip.fromCsv(line));
                } catch (Exception e) {
                    errors.add("Рядок " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка читання файлу: " + e.getMessage());
            return;
        }

        TripSummary summary = calculateSummary(trips);
        StringBuilder report = new StringBuilder();
        report.append("=== ЗВІТ АВТОПАРКУ І ПОЇЗДОК (Лабораторна № 3, варіант № 7) ===\n");
        report.append(String.format(
                Locale.ROOT,
                "Оброблено рядків: %d (Успішно: %d, Помилок: %d)%n%n",
                totalRows,
                summary.validCount(),
                errors.size()));

        for (Trip trip : trips) {
            report.append(String.format(
                    Locale.ROOT,
                    "- %s | Витрата: %.2f л/100 км%n",
                    trip,
                    trip.calculateFuelConsumption()));
        }

        if (!errors.isEmpty()) {
            report.append("\nПомилки:\n");
            for (String error : errors) {
                report.append("- ").append(error).append('\n');
            }
        }

        report.append(String.format(
                Locale.ROOT,
                "%nПідсумок:%n"
                        + "1. Кількість коректних поїздок: %d%n"
                        + "2. Сумарний кілометраж: %.2f км%n"
                        + "3. Середня витрата пального: %.2f л/100 км%n"
                        + "4. Найбільша поїздка: %.2f км%s%n",
                summary.validCount(),
                summary.totalKm(),
                summary.averageFuelConsumption(),
                summary.longestTripKm(),
                summary.longestTripDescription().isEmpty()
                        ? ""
                        : " (" + summary.longestTripDescription() + ")"));

        System.out.print(report);

        try {
            Path parent = outputPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(outputPath, report.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Помилка запису у файл звіту: " + e.getMessage());
        }
    }

    /**
     * Обчислює чотири підсумкові показники для колекції поїздок.
     */
    public static TripSummary calculateSummary(List<Trip> trips) {
        double totalKm = 0.0;
        double totalFuel = 0.0;
        double longestTripKm = 0.0;
        String longestTripDescription = "";

        for (Trip trip : trips) {
            totalKm += trip.getKm();
            totalFuel += trip.getFuelLiters();
            if (trip.getKm() > longestTripKm) {
                longestTripKm = trip.getKm();
                longestTripDescription = trip.toString();
            }
        }

        double averageFuelConsumption =
                totalKm > 0.0 ? totalFuel / totalKm * 100.0 : 0.0;

        return new TripSummary(
                trips.size(),
                totalKm,
                averageFuelConsumption,
                longestTripKm,
                longestTripDescription);
    }
}