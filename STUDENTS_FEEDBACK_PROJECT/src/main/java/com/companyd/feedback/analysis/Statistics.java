package com.companyd.feedback.analysis;

/**
 * Basic statistics written by our group (FR11). All methods are static because
 * they only work on the numbers they are given and keep no state.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public final class Statistics {

    /** No objects: this class only has static methods. */
    private Statistics() {
    }

    public static double mean(int[] values) {
        if (values.length == 0) {
            return 0;
        }
        double sum = 0;
        for (int v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    /** Middle value after sorting. For an even count, the average of the two middle values. */
    public static double median(int[] values) {
        if (values.length == 0) {
            return 0;
        }
        int[] sorted = values.clone();
        java.util.Arrays.sort(sorted);
        int middle = sorted.length / 2;
        if (sorted.length % 2 == 1) {
            return sorted[middle];
        }
        return (sorted[middle - 1] + sorted[middle]) / 2.0;
    }

    /** Most common rating (1 to 5). When two ratings are equally common, the higher one is returned. */
    public static int mode(int[] values) {
        if (values.length == 0) {
            return 0;
        }
        int[] counts = distribution(values);
        int best = 1;
        for (int rating = 1; rating <= 5; rating++) {
            if (counts[rating] >= counts[best]) {
                best = rating;
            }
        }
        return best;
    }

    /** Sample standard deviation (divides by n - 1). Zero when there are fewer than 2 values. */
    public static double standardDeviation(int[] values) {
        if (values.length < 2) {
            return 0;
        }
        double mean = mean(values);
        double total = 0;
        for (int v : values) {
            total += (v - mean) * (v - mean);
        }
        return Math.sqrt(total / (values.length - 1));
    }

    /** counts[r] = how many times rating r (1 to 5) was given. counts[0] is not used. */
    public static int[] distribution(int[] values) {
        int[] counts = new int[6];
        for (int v : values) {
            if (v >= 1 && v <= 5) {
                counts[v]++;
            }
        }
        return counts;
    }

    /** Rounds to 2 decimal places, for example 4.256 gives 4.26. */
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
