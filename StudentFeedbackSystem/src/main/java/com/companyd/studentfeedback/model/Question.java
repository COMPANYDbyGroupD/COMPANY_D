package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.exception.ValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Abstract feedback question (inheritance and abstraction, brief 7.1).
 *
 * <p>{@link #validate(Answer)} is a template method: the shared mandatory check
 * lives here and each subclass supplies {@link #hasValue(Answer)} and
 * {@link #checkValue(Answer)} (polymorphism).</p>
 */
@Entity
@Table(name = "questions")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "question_type")
public abstract class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String prompt;

    @Column(nullable = false, length = 60)
    private String section;

    @Column(nullable = false)
    private boolean mandatory;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    /** Required by JPA. */
    protected Question() {
    }

    /**
     * Creates a question.
     *
     * @param prompt       text shown to students
     * @param section      section heading, e.g. "A. Teaching"
     * @param mandatory    whether an answer is required
     * @param displayOrder position in the form
     */
    protected Question(String prompt, String section, boolean mandatory, int displayOrder) {
        setPrompt(prompt);
        setSection(section);
        this.mandatory = mandatory;
        this.displayOrder = displayOrder;
    }

    /**
     * The question's type.
     *
     * @return the type implemented by the subclass
     */
    public abstract QuestionType getType();

    /**
     * Whether the answer carries a value for this type of question.
     *
     * @param answer the answer, never null
     * @return true when something was answered
     */
    protected abstract boolean hasValue(Answer answer);

    /**
     * Type-specific check of a non-empty answer.
     *
     * @param answer the answer, known to have a value
     * @throws ValidationException when the value is not acceptable
     */
    protected abstract void checkValue(Answer answer);

    /**
     * Validates an answer to this question (FR4).
     *
     * @param answer the student's answer, may be null if skipped
     * @throws ValidationException if a mandatory question is empty or the value is invalid
     */
    public final void validate(Answer answer) {
        boolean answered = answer != null && hasValue(answer);
        if (!answered) {
            if (mandatory) {
                throw new ValidationException("Question " + displayOrder + " is required.",
                        java.util.Map.of(String.valueOf(id), "This question is required."));
            }
            return;
        }
        checkValue(answer);
    }

    public Long getId() {
        return id;
    }

    public String getPrompt() {
        return prompt;
    }

    /**
     * Sets the question text.
     *
     * @param prompt non-blank text up to 300 characters
     */
    public void setPrompt(String prompt) {
        if (prompt == null || prompt.isBlank() || prompt.length() > 300) {
            throw new IllegalArgumentException("Question text is required (max 300 characters)");
        }
        this.prompt = prompt.trim();
    }

    public String getSection() {
        return section;
    }

    /**
     * Sets the section heading.
     *
     * @param section non-blank heading
     */
    public void setSection(String section) {
        if (section == null || section.isBlank()) {
            throw new IllegalArgumentException("Section is required");
        }
        this.section = section.trim();
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public boolean isActive() {
        return active;
    }

    /** Deactivates the question so it is not offered for new sessions (FR8). */
    public void deactivate() {
        this.active = false;
    }

    /** Re-activates a previously deactivated question. */
    public void activate() {
        this.active = true;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
