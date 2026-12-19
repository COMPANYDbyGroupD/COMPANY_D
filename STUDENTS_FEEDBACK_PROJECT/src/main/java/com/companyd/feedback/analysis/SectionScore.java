package com.companyd.feedback.analysis;

/**
 * Average rating of one section, for example "A. Teaching" 4.32.
 * Immutable value object.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class SectionScore {

    private final String section;
    private final double mean;

    public SectionScore(String section, double mean) {
        this.section = section;
        this.mean = mean;
    }

    public String getSection() {
        return section;
    }

    public double getMean() {
        return mean;
    }
}
