package com.companyd.studentfeedback.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** TC-AN-01 to TC-AN-08: statistics written by the group (FR11). */
class StatisticsCalculatorTest {

    private final List<Integer> ratings = List.of(5, 4, 4, 3, 5, 4, 2, 5, 4, 4);

    @Test
    @DisplayName("TC-AN-01 mean of ten ratings")
    void mean() {
        assertThat(StatisticsCalculator.mean(ratings)).isCloseTo(4.0, within(1e-9));
    }

    @Test
    @DisplayName("TC-AN-02 median of an even-sized list averages the middle two")
    void medianEven() {
        assertThat(StatisticsCalculator.median(ratings)).isEqualTo(4.0);
        assertThat(StatisticsCalculator.median(List.of(1, 2, 4, 5))).isEqualTo(3.0);
    }

    @Test
    @DisplayName("TC-AN-03 median of an odd-sized list is the middle value")
    void medianOdd() {
        assertThat(StatisticsCalculator.median(List.of(5, 1, 3))).isEqualTo(3.0);
    }

    @Test
    @DisplayName("TC-AN-04 mode is the most frequent rating; ties go to the higher rating")
    void mode() {
        assertThat(StatisticsCalculator.mode(ratings)).isEqualTo(4);
        assertThat(StatisticsCalculator.mode(List.of(2, 2, 5, 5))).isEqualTo(5);
    }

    @Test
    @DisplayName("TC-AN-05 sample standard deviation (n - 1)")
    void standardDeviation() {
        // values 2,4,4,4,5,5,7,9: sample SD = 2.138
        assertThat(StatisticsCalculator.standardDeviation(List.of(2, 4, 4, 4, 5, 5, 7, 9)))
                .isCloseTo(2.13809, within(1e-4));
        assertThat(StatisticsCalculator.standardDeviation(List.of(3))).isZero();
    }

    @Test
    @DisplayName("TC-AN-06 distribution lists every rating 1-5, including zero counts")
    void distribution() {
        Map<Integer, Long> d = StatisticsCalculator.distribution(ratings, 1, 5);
        assertThat(d).containsExactly(Map.entry(1, 0L), Map.entry(2, 1L), Map.entry(3, 1L),
                Map.entry(4, 5L), Map.entry(5, 3L));
    }

    @Test
    @DisplayName("TC-AN-07 empty input gives safe defaults instead of an error")
    void emptyInput() {
        assertThat(StatisticsCalculator.mean(List.of())).isZero();
        assertThat(StatisticsCalculator.median(List.of())).isZero();
        assertThat(StatisticsCalculator.mode(List.of())).isNull();
        assertThat(StatisticsCalculator.standardDeviation(List.of())).isZero();
    }

    @Test
    @DisplayName("TC-AN-08 rounding to two decimals")
    void round2() {
        assertThat(StatisticsCalculator.round2(3.14159)).isEqualTo(3.14);
        assertThat(StatisticsCalculator.round2(2.346)).isEqualTo(2.35);
        assertThat(StatisticsCalculator.round2(2.344)).isEqualTo(2.34);
    }
}
