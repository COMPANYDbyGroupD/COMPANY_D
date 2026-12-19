package com.companyd.feedback.analysis;

import java.util.LinkedHashMap;

/**
 * Summary of all comments of a session: how many are positive, negative and neutral,
 * and the most common keywords.
 * Branch: feature/d2-text-analysis (Umanga)
 */
public class CommentSummary {

    private final int total;
    private final int positive;
    private final int negative;
    private final int neutral;
    private final LinkedHashMap<String, Integer> keywords;

    public CommentSummary(int total, int positive, int negative, int neutral, LinkedHashMap<String, Integer> keywords) {
        this.total = total;
        this.positive = positive;
        this.negative = negative;
        this.neutral = neutral;
        this.keywords = new LinkedHashMap<String, Integer>(keywords);
    }

    public int getTotal() {
        return total;
    }

    public int getPositive() {
        return positive;
    }

    public int getNegative() {
        return negative;
    }

    public int getNeutral() {
        return neutral;
    }

    /** Keyword and how many times it appears, most common first. */
    public LinkedHashMap<String, Integer> getKeywords() {
        return new LinkedHashMap<String, Integer>(keywords);
    }
}
