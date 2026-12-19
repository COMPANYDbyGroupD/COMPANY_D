package com.companyd.feedback.analysis;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for Statistics (TC-AN-01 to TC-AN-08).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class StatisticsTest {

    @Test
    public void meanOfRatings() { // TC-AN-01
        assertEquals(3.0, Statistics.mean(new int[] {1, 2, 3, 4, 5}), 0.0001);
    }

    @Test
    public void meanOfNothingIsZero() { // TC-AN-02
        assertEquals(0.0, Statistics.mean(new int[0]), 0.0001);
    }

    @Test
    public void medianOddAndEven() { // TC-AN-03
        assertEquals(3.0, Statistics.median(new int[] {5, 1, 3}), 0.0001);
        assertEquals(3.5, Statistics.median(new int[] {4, 1, 5, 3}), 0.0001);
    }

    @Test
    public void modePicksMostCommon() { // TC-AN-04
        assertEquals(4, Statistics.mode(new int[] {4, 4, 2, 5}));
    }

    @Test
    public void modeTieGivesHigherRating() { // TC-AN-05
        assertEquals(5, Statistics.mode(new int[] {2, 2, 5, 5}));
    }

    @Test
    public void sampleStandardDeviation() { // TC-AN-06
        assertEquals(1.58, Statistics.round2(Statistics.standardDeviation(new int[] {1, 2, 3, 4, 5})), 0.0001);
        assertEquals(0.0, Statistics.standardDeviation(new int[] {4}), 0.0001);
    }

    @Test
    public void distributionCountsEachRating() { // TC-AN-07
        assertArrayEquals(new int[] {0, 1, 0, 2, 0, 1}, Statistics.distribution(new int[] {1, 3, 3, 5}));
    }

    @Test
    public void roundToTwoPlaces() { // TC-AN-08
        assertEquals(2.35, Statistics.round2(2.346), 0.0001);
        assertEquals(2.34, Statistics.round2(2.344), 0.0001);
    }
}
