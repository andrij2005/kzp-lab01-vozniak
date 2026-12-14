package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Головний клас програми «Автопарк і поїздки».
 */
public class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--lab5".equals(args[0])) {
            runLab5Demo();
            return;
        }

        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");

        for (int i = 0; i < args.length; i++) {
            if ("--help".equals(args[i])) {
                System.out.print(
                        "Використання: java -jar lab01-1.0.0-all.jar "
                                + "[--input файл] [--output файл] [--lab5]"
                                + System.lineSeparator());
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
        report.append("=== ЗВІТ АВТОПАРКУ І ПОЇЗДОК (Лабораторна № 4, варіант № 7) ===\n");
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

        appendStreamQueryResults(report, trips);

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

    private static void runLab5Demo() {
        Repository<TripRecord> repository = new Repository<>();
        repository.add(new TripRecord(
                "AA-1234-БО",
                "Олена Петренко",
                LocalDate.of(2026, 11, 20),
                120.5,
                14.2));
        repository.add(new TripRecord(
                "BC-7788-КХ",
                "Іван Коваленко",
                LocalDate.of(2026, 11, 21),
                350.0,
                52.5));
        repository.add(new TripRecord(
                "AB-1111-АІ",
                "Марія, Шевчук",
                LocalDate.of(2026, 11, 22),
                185.0,
                27.0));
        repository.add(new TripRecord(
                "Авто, \"спец\"\nрядок",
                "Петро Бондар",
                LocalDate.of(2026, 11, 23),
                420.0,
                70.0));
        repository.add(new TripRecord(
                "AA-1234-БО",
                "Оксана Мельник",
                LocalDate.of(2026, 11, 24),
                145.0,
                18.3));

        Path csvPath = Path.of("data", "lab05-trips.csv");
        try {
            TripRecordCsvStorage.write(csvPath, repository);
            Repository<TripRecord> restored = TripRecordCsvStorage.read(csvPath);
            if (!repository.all().equals(restored.all())) {
                throw new DataStorageException("CSV round-trip verification failed");
            }
            System.out.printf(
                    Locale.ROOT,
                    "ЛР5: експортовано й відновлено %d записів: %s%nRound-trip: успішно%n",
                    restored.all().size(),
                    csvPath);
        } catch (DataStorageException e) {
            System.err.println("Помилка демонстрації ЛР5: " + e.getMessage());
            if (e.getCause() != null) {
                e.getCause().printStackTrace(System.err);
            }
            System.exit(1);
        }
    }

    private static void appendStreamQueryResults(
            StringBuilder report, List<Trip> trips) {
        List<Trip> longerTrips = TripStreamService.filterTripsLongerThan100Km(trips);
        List<String> vehicleNames = TripStreamService.extractVehicleNames(trips);
        Map<String, Double> averageFuelByVehicle =
                TripStreamService.calculateAverageFuelConsumptionByVehicle(trips);
        DoubleSummaryStatistics kmStatistics =
                TripStreamService.getKmStatistics(trips);
        List<Trip> topTrips = TripStreamService.getTopLongestTrips(trips, 5);
        Optional<Trip> foundTrip = trips.stream()
                .findFirst()
                .flatMap(trip -> TripStreamService.findTripByVehicleAndDate(
                        trips, trip.getVehicle(), trip.getDate()));

        report.append("\nЗапити Stream API (Лабораторна № 4):\n");

        report.append(String.format(
                Locale.ROOT,
                "1. Поїздки понад 100 км (%d):%n",
                longerTrips.size()));
        if (longerTrips.isEmpty()) {
            report.append("- Немає поїздок, що відповідають умові\n");
        } else {
            for (Trip trip : longerTrips) {
                report.append("- ").append(trip).append('\n');
            }
        }

        report.append("2. Автомобілі поїздок: ")
                .append(vehicleNames)
                .append('\n');

        report.append("3. Середня скоригована витрата за автомобілем:\n");
        if (averageFuelByVehicle.isEmpty()) {
            report.append("- Немає даних\n");
        } else {
            averageFuelByVehicle.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> report.append(String.format(
                            Locale.ROOT,
                            "- %s: %.2f л/100 км%n",
                            entry.getKey(),
                            entry.getValue())));
        }

        report.append(String.format(
                Locale.ROOT,
                "4. Статистика кілометражу: кількість %d, сума %.2f км, "
                        + "середнє %.2f км, мінімум %s, максимум %s%n",
                kmStatistics.getCount(),
                kmStatistics.getSum(),
                kmStatistics.getAverage(),
                kmStatistics.getCount() == 0
                        ? "немає даних"
                        : String.format(Locale.ROOT, "%.2f км", kmStatistics.getMin()),
                kmStatistics.getCount() == 0
                        ? "немає даних"
                        : String.format(Locale.ROOT, "%.2f км", kmStatistics.getMax())));

        report.append("5. Топ-5 найдовших поїздок:\n");
        if (topTrips.isEmpty()) {
            report.append("- Немає поїздок\n");
        } else {
            for (int i = 0; i < topTrips.size(); i++) {
                report.append(String.format(
                        Locale.ROOT,
                        "%d. %s%n",
                        i + 1,
                        topTrips.get(i)));
            }
        }

        report.append("6. Пошук першої поїздки за авто й датою: ");
        report.append(foundTrip.map(Trip::toString).orElse("Не знайдено"));
        report.append('\n');
    }

    /**
     * Обчислює чотири підсумкові показники для колекції поїздок.
     */
    public static TripSummary calculateSummary(List<Trip> trips) {
        var kmStatistics = TripStreamService.getKmStatistics(trips);
        double totalKm = kmStatistics.getSum();
        double totalFuel = trips.stream()
                .mapToDouble(Trip::getFuelLiters)
                .sum();
        double longestTripKm = kmStatistics.getCount() > 0
                ? kmStatistics.getMax()
                : 0.0;
        String longestTripDescription = kmStatistics.getCount() > 0
                && longestTripKm > 0.0
                ? trips.stream()
                        .filter(trip -> trip.getKm() == longestTripKm)
                        .findFirst()
                        .map(Trip::toString)
                        .orElse("")
                : "";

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