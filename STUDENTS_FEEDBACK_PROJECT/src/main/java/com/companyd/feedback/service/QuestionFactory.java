package com.companyd.feedback.service;

import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.model.RatingQuestion;
import com.companyd.feedback.model.TextQuestion;
import java.util.ArrayList;

/**
 * Creates the right Question subclass from a type (Factory pattern).
 * Branch: feature/d2-admin-question-management (Dilshan)
 */
public final class QuestionFactory {

    private QuestionFactory() {
    }

    public static Question create(QuestionType type, String prompt, String section, boolean mandatory,
                                  int displayOrder, ArrayList<String> options) {
        switch (type) {
            case RATING:
                return new RatingQuestion(prompt, section, mandatory, displayOrder);
            case MULTIPLE_CHOICE:
                return new MultipleChoiceQuestion(prompt, section, mandatory, displayOrder, options);
            default:
                return new TextQuestion(prompt, section, mandatory, displayOrder);
        }
    }
}
