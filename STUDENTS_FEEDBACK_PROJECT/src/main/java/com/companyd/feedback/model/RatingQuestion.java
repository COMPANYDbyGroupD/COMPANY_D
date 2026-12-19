package com.companyd.feedback.model;

/**
 * Rating scale question: 1 (very poor) to 5 (excellent).
 * Branch: feature/d1-domain-model (Galabada)
 */
public class RatingQuestion extends Question {

    public static final int MIN = 1;
    public static final int MAX = 5;

    public RatingQuestion(String prompt, String section, boolean mandatory, int displayOrder) {
        super(prompt, section, mandatory, displayOrder);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.RATING;
    }

    @Override
    protected String checkAnswer(Answer answer) {
        Integer rating = answer.getRating();
        if (rating == null || rating < MIN || rating > MAX) {
            return "Choose a rating from 1 to 5.";
        }
        return null;
    }
}
