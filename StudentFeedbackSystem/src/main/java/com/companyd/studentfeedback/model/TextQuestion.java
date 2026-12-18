package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.exception.ValidationException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Map;

/** A free-text question. */
@Entity
@DiscriminatorValue("TEXT")
public class TextQuestion extends Question {

    /** Longest comment accepted, in characters. */
    public static final int MAX_LENGTH = 1000;

    /** Required by JPA. */
    protected TextQuestion() {
    }

    /**
     * Creates a free-text question.
     *
     * @param prompt       text shown to students
     * @param section      section heading
     * @param mandatory    whether an answer is required
     * @param displayOrder position in the form
     */
    public TextQuestion(String prompt, String section, boolean mandatory, int displayOrder) {
        super(prompt, section, mandatory, displayOrder);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TEXT;
    }

    @Override
    protected boolean hasValue(Answer answer) {
        return answer.getTextValue() != null && !answer.getTextValue().isBlank();
    }

    @Override
    protected void checkValue(Answer answer) {
        if (answer.getTextValue().length() > MAX_LENGTH) {
            throw new ValidationException("Comment is too long.",
                    Map.of(String.valueOf(getId()), "Please keep comments under 1000 characters."));
        }
    }
}
