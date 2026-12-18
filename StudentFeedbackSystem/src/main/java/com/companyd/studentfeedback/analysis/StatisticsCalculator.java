package com.companyd.studentfeedback.analysis;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Descriptive statistics written by the group (no statistics library is used,
 * as the brief requires). All methods are pure and work on integer ratings.
 */
public final class StatisticsCalculator {

    private StatisticsCalculator() {
    }

    /**
     * Arithmetic mean.
     *
     * @param values ratings
     * @return mean, or 0 for an empty list
     */
    public static double mean(Collection<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    /**
     * Median: middle value, or the average of the two middle values.
     *
     * @param values ratings
     * @return median, or 0 for an empty list
     */
    public static double median(Collection<Integer> values) {
        if (values.isEmpty()) {
            return 0.0;
        }
        List<Integer> sorted = values.stream().sorted().toList();
        int n = sorted.size();
        if (n % 2 == 1) {
            return sorted.get(n / 2);
        }
        return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    /**
     * Mode: the most frequent value. On a tie the higher rating is returned, so
     * the result is deterministic.
     *
     * @param values ratings
     * @return mode, or null for an empty list
     */
    public static Integer mode(Collection<Integer> values) {
        return values.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.<Integer, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * Sample standard deviation (divides by n - 1), the usual choice for survey data.
     *
     * @param values ratings
     * @return standard deviation, or 0 when fewer than two values
     */
    public static double standardDeviation(Collection<Integer> values) {
        int n = values.size();
        if (n < 2) {
            return 0.0;
        }
        double mean = mean(values);
        double sumSquares = values.stream().mapToDouble(v -> (v - mean) * (v - mean)).sum();
        return Math.sqrt(sumSquares / (n - 1));
    }

    /**
     * Count of each rating from min to max, including ratings nobody chose.
     *
     * @param values ratings
     * @param min    lowest rating
     * @param max    highest rating
     * @return ordered map of rating to count
     */
    public static Map<Integer, Long> distribution(Collection<Integer> values, int min, int max) {
        Map<Integer, Long> result = new LinkedHashMap<>();
        for (int r = min; r <= max; r++) {
            result.put(r, 0L);
        }
        values.forEach(v -> result.merge(v, 1L, Long::sum));
        return result;
    }

    /**
     * Rounds to two decimal places for display.
     *
     * @param value number to round
     * @return rounded number
     */
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
