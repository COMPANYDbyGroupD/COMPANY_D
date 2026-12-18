package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/** The answer to one question within a response. Only the field for the question's type is filled. */
@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id")
    private FeedbackResponse response;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "rating_value")
    private Integer ratingValue;

    @Column(name = "selected_option", length = 120)
    private String selectedOption;

    @Column(name = "text_value", length = 1000)
    private String textValue;

    /** Required by JPA. */
    protected Answer() {
    }

    /**
     * Creates an answer.
     *
     * @param question       question answered
     * @param ratingValue    rating 1 to 5, or null
     * @param selectedOption chosen option, or null
     * @param textValue      comment, or null
     */
    public Answer(Question question, Integer ratingValue, String selectedOption, String textValue) {
        this.id = UUID.randomUUID().toString();
        this.question = question;
        this.ratingValue = ratingValue;
        this.selectedOption = selectedOption == null ? null : selectedOption.trim();
        this.textValue = textValue == null ? null : textValue.trim();
    }

    /**
     * Links the answer to its response; called by {@link FeedbackResponse#addAnswer}.
     *
     * @param owner the response
     */
    void attachTo(FeedbackResponse owner) {
        this.response = owner;
    }

    public String getId() {
        return id;
    }

    public FeedbackResponse getResponse() {
        return response;
    }

    public Question getQuestion() {
        return question;
    }

    public Integer getRatingValue() {
        return ratingValue;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public String getTextValue() {
        return textValue;
    }
}
