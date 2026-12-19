package com.companyd.feedback.model;

/**
 * One question on the feedback form.
 * Abstract class: each type checks its own answers (polymorphism).
 * Branch: feature/d1-domain-model (Galabada)
 */
public abstract class Question {

    private long id;
    private String prompt;
    private String section;
    private boolean mandatory;
    private int displayOrder;
    private boolean active = true;

    protected Question(String prompt, String section, boolean mandatory, int displayOrder) {
        setPrompt(prompt);
        setSection(section);
        this.mandatory = mandatory;
        this.displayOrder = displayOrder;
    }

    /** RATING, MULTIPLE_CHOICE or TEXT. */
    public abstract QuestionType getType();

    /**
     * Checks a non-empty answer. Each subclass has its own rules.
     * @return an error message, or null when the answer is fine
     */
    protected abstract String checkAnswer(Answer answer);

    /**
     * Checks an answer. The same steps for every type: first "is it missing?",
     * then the type's own check. The method is final so subclasses cannot change the order.
     * @return an error message, or null when the answer is fine
     */
    public final String validate(Answer answer) {
        if (answer == null || answer.isEmpty()) {
            if (mandatory) {
                return "This question is required.";
            }
            return null;
        }
        return checkAnswer(answer);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text is required");
        }
        this.prompt = prompt.trim();
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        if (section == null || section.trim().isEmpty()) {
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

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return getType() + ": " + prompt;
    }
}
