package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import com.companyd.studentfeedback.model.RatingQuestion;
import com.companyd.studentfeedback.model.TextQuestion;

import java.util.List;

/**
 * Factory Method pattern: turns the question type chosen in the admin form into
 * the right {@link Question} subclass. Controllers and services never call the
 * subclass constructors directly.
 */
public final class QuestionFactory {

    private QuestionFactory() {
    }

    /**
     * Creates a question of the given type.
     *
     * @param type         question type
     * @param prompt       question text
     * @param section      section heading
     * @param mandatory    whether an answer is required
     * @param displayOrder position in the form
     * @param options      options for multiple choice; ignored otherwise
     * @return a new, unsaved question
     */
    public static Question create(QuestionType type, String prompt, String section, boolean mandatory,
                                  int displayOrder, List<String> options) {
        if (type == null) {
            throw new IllegalArgumentException("Question type is required");
        }
        return switch (type) {
            case RATING -> new RatingQuestion(prompt, section, mandatory, displayOrder);
            case MULTIPLE_CHOICE -> new MultipleChoiceQuestion(prompt, section, mandatory, displayOrder, options);
            case TEXT -> new TextQuestion(prompt, section, mandatory, displayOrder);
        };
    }
}
