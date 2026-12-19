package com.companyd.feedback.model;

import java.util.ArrayList;

/**
 * Multiple choice question with a fixed list of options.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class MultipleChoiceQuestion extends Question {

    private ArrayList<String> options = new ArrayList<String>();

    public MultipleChoiceQuestion(String prompt, String section, boolean mandatory, int displayOrder,
                                  ArrayList<String> options) {
        super(prompt, section, mandatory, displayOrder);
        setOptions(options);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    protected String checkAnswer(Answer answer) {
        if (!options.contains(answer.getOption())) {
            return "Choose one of the given options.";
        }
        return null;
    }

    /** Returns a copy so other classes cannot change our list (encapsulation). */
    public ArrayList<String> getOptions() {
        return new ArrayList<String>(options);
    }

    public void setOptions(ArrayList<String> newOptions) {
        if (newOptions == null || newOptions.size() < 2) {
            throw new IllegalArgumentException("A multiple choice question needs at least 2 options");
        }
        ArrayList<String> clean = new ArrayList<String>();
        for (String option : newOptions) {
            if (option != null && !option.trim().isEmpty() && !clean.contains(option.trim())) {
                clean.add(option.trim());
            }
        }
        if (clean.size() < 2) {
            throw new IllegalArgumentException("A multiple choice question needs at least 2 different options");
        }
        this.options = clean;
    }
}
