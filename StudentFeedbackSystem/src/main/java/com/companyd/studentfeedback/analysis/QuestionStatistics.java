package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.QuestionType;

import java.util.List;
import java.util.Map;

/**
 * Immutable statistics for one question (FR11).
 *
 * @param questionId   question ID
 * @param number       display number (Q1, Q2 ...)
 * @param section      section heading
 * @param prompt       question text
 * @param type         question type
 * @param count        number of answers
 * @param mean         mean rating (rating questions only)
 * @param median       median rating (rating questions only)
 * @param mode         most frequent answer as text
 * @param stdDev       sample standard deviation (rating questions only)
 * @param distribution answer label to count, in display order
 * @param comments     free-text answers (text questions only)
 */
public record QuestionStatistics(
        Long questionId,
        int number,
        String section,
        String prompt,
        QuestionType type,
        int count,
        Double mean,
        Double median,
        String mode,
        Double stdDev,
        Map<String, Long> distribution,
        List<String> comments) {

    /** Makes defensive copies so the record is truly immutable. */
    public QuestionStatistics {
        distribution = distribution == null ? Map.of() : java.util.Collections.unmodifiableMap(
                new java.util.LinkedHashMap<>(distribution));
        comments = comments == null ? List.of() : List.copyOf(comments);
    }

    /**
     * Whether this question has a numeric score.
     *
     * @return true for rating questions with at least one answer
     */
    public boolean isScored() {
        return type == QuestionType.RATING && mean != null && count > 0;
    }
}
