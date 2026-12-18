package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.exception.ValidationException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Map;

/** A question answered on a 1 to 5 scale. */
@Entity
@DiscriminatorValue("RATING")
public class RatingQuestion extends Question {

    /** Lowest rating. */
    public static final int MIN = 1;
    /** Highest rating. */
    public static final int MAX = 5;

    /** Required by JPA. */
    protected RatingQuestion() {
    }

    /**
     * Creates a rating question.
     *
     * @param prompt       text shown to students
     * @param section      section heading
     * @param mandatory    whether an answer is required
     * @param displayOrder position in the form
     */
    public RatingQuestion(String prompt, String section, boolean mandatory, int displayOrder) {
        super(prompt, section, mandatory, displayOrder);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.RATING;
    }

    @Override
    protected boolean hasValue(Answer answer) {
        return answer.getRatingValue() != null;
    }

    @Override
    protected void checkValue(Answer answer) {
        int value = answer.getRatingValue();
        if (value < MIN || value > MAX) {
            throw new ValidationException("Rating must be between 1 and 5.",
                    Map.of(String.valueOf(getId()), "Choose a rating from 1 to 5."));
        }
    }
}
