package com.companyd.feedback.model;

/**
 * The answer to one question. Only one of rating, option or text is used.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class Answer {

    private final long questionId;
    private final Integer rating;
    private final String option;
    private final String text;

    public Answer(long questionId, Integer rating, String option, String text) {
        this.questionId = questionId;
        this.rating = rating;
        this.option = clean(option);
        this.text = clean(text);
    }

    /** Empty strings are stored as null. */
    private static String clean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    public boolean isEmpty() {
        return rating == null && option == null && text == null;
    }

    public long getQuestionId() {
        return questionId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getOption() {
        return option;
    }

    public String getText() {
        return text;
    }
}
