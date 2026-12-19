package com.companyd.feedback.model;

/**
 * Free text question for comments.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class TextQuestion extends Question {

    public static final int MAX_LENGTH = 1000;

    public TextQuestion(String prompt, String section, boolean mandatory, int displayOrder) {
        super(prompt, section, mandatory, displayOrder);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TEXT;
    }

    @Override
    protected String checkAnswer(Answer answer) {
        if (answer.getText().length() > MAX_LENGTH) {
            return "Please keep your comment under " + MAX_LENGTH + " characters.";
        }
        return null;
    }
}
