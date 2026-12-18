package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.exception.ValidationException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** A question where the student picks one option from a list. */
@Entity
@DiscriminatorValue("MULTIPLE_CHOICE")
public class MultipleChoiceQuestion extends Question {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "option_order")
    @Column(name = "option_text", length = 120)
    private List<String> options = new ArrayList<>();

    /** Required by JPA. */
    protected MultipleChoiceQuestion() {
    }

    /**
     * Creates a multiple-choice question.
     *
     * @param prompt       text shown to students
     * @param section      section heading
     * @param mandatory    whether an answer is required
     * @param displayOrder position in the form
     * @param options      at least two options
     */
    public MultipleChoiceQuestion(String prompt, String section, boolean mandatory, int displayOrder,
                                  List<String> options) {
        super(prompt, section, mandatory, displayOrder);
        setOptions(options);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    protected boolean hasValue(Answer answer) {
        return answer.getSelectedOption() != null && !answer.getSelectedOption().isBlank();
    }

    @Override
    protected void checkValue(Answer answer) {
        if (!options.contains(answer.getSelectedOption())) {
            throw new ValidationException("Unknown option selected.",
                    Map.of(String.valueOf(getId()), "Choose one of the listed options."));
        }
    }

    /**
     * Options in display order.
     *
     * @return unmodifiable copy of the options
     */
    public List<String> getOptions() {
        return List.copyOf(options);
    }

    /**
     * Replaces the options.
     *
     * @param newOptions at least two distinct non-blank options
     */
    public void setOptions(List<String> newOptions) {
        if (newOptions == null) {
            throw new IllegalArgumentException("A multiple-choice question needs at least two options");
        }
        List<String> cleaned = newOptions.stream()
                .filter(o -> o != null && !o.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        if (cleaned.size() < 2) {
            throw new IllegalArgumentException("A multiple-choice question needs at least two options");
        }
        this.options.clear();
        this.options.addAll(cleaned);
    }
}
