package com.companyd.studentfeedback.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * One anonymous set of answers.
 *
 * <p>Stores only the session and the date (no time). The ID is a random UUID so
 * insertion order cannot be inferred. Nothing here refers to an access code.</p>
 */
@Entity
@Table(name = "responses")
public class FeedbackResponse {

    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private FeedbackSession session;

    @Column(name = "submitted_date", nullable = false)
    private LocalDate submittedDate;

    @OneToMany(mappedBy = "response", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Answer> answers = new ArrayList<>();

    /** Required by JPA. */
    protected FeedbackResponse() {
    }

    /**
     * Creates a response.
     *
     * @param session session answered
     * @param date    submission date (date only, by design)
     */
    public FeedbackResponse(FeedbackSession session, LocalDate date) {
        this.id = UUID.randomUUID().toString();
        this.session = session;
        this.submittedDate = date;
    }

    /**
     * Adds an answer and links it back to this response.
     *
     * @param answer the answer
     */
    public void addAnswer(Answer answer) {
        answer.attachTo(this);
        answers.add(answer);
    }

    public String getId() {
        return id;
    }

    public FeedbackSession getSession() {
        return session;
    }

    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    /**
     * The answers.
     *
     * @return unmodifiable list
     */
    public List<Answer> getAnswers() {
        return List.copyOf(answers);
    }
}
