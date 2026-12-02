package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Stream API запити для колекції поїздок.
 */
public final class TripStreamService {
    private TripStreamService() {
    }

    /**
     * Повертає поїздки з кілометражем понад 100 км.
     *
     * @param trips вхідні поїздки
     * @return новий список поїздок, що відповідають умові
     */
    public static List<Trip> filterTripsLongerThan100Km(List<Trip> trips) {
        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .filter(trip -> trip.getKm() > 100.0)
                .toList();
    }

    /**
     * Повертає назву автомобіля для кожної поїздки, зберігаючи повтори.
     *
     * @param trips вхідні поїздки
     * @return назви автомобілів у порядку поїздок
     */
    public static List<String> extractVehicleNames(List<Trip> trips) {
        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .map(Trip::getVehicle)
                .toList();
    }

    /**
     * Групує середні скориговані витрати окремих поїздок за автомобілем.
     *
     * @param trips вхідні поїздки
     * @return середня витрата в л/100 км для кожного автомобіля
     */
    public static Map<String, Double> calculateAverageFuelConsumptionByVehicle(
            List<Trip> trips) {
        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .collect(Collectors.groupingBy(
                        Trip::getVehicle,
                        Collectors.averagingDouble(Trip::calculateFuelConsumption)));
    }

    /**
     * Обчислює статистику кілометражу поїздок.
     *
     * @param trips вхідні поїздки
     * @return кількість, суму, середнє, мінімум і максимум кілометражу
     */
    public static DoubleSummaryStatistics getKmStatistics(List<Trip> trips) {
        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .mapToDouble(Trip::getKm)
                .summaryStatistics();
    }

    /**
     * Повертає найдовші поїздки спершу за кілометражем, а потім за датою.
     *
     * @param trips вхідні поїздки
     * @param limit максимальна кількість результатів
     * @return відсортований список не більш ніж із {@code limit} поїздок
     * @throws IllegalArgumentException якщо {@code limit} від'ємний
     */
    public static List<Trip> getTopLongestTrips(List<Trip> trips, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт не може бути від'ємним");
        }

        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .sorted(Comparator.comparingDouble(Trip::getKm)
                        .reversed()
                        .thenComparing(Trip::getDate))
                .limit(limit)
                .toList();
    }

    /**
     * Знаходить першу поїздку за автомобілем і датою.
     *
     * @param trips вхідні поїздки
     * @param vehicle назва автомобіля
     * @param date дата поїздки
     * @return знайдена поїздка або порожній результат
     */
    public static Optional<Trip> findTripByVehicleAndDate(
            List<Trip> trips, String vehicle, String date) {
        Objects.requireNonNull(vehicle, "Назва автомобіля не може бути null");
        Objects.requireNonNull(date, "Дата не може бути null");

        return Objects.requireNonNull(trips, "Список поїздок не може бути null")
                .stream()
                .filter(trip -> trip.getVehicle().equals(vehicle)
                        && trip.getDate().equals(date))
                .findFirst();
    }
}
