package com.companyd.feedback.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

/**
 * One student's anonymous answers.
 * Anonymity: random UUID id (not 1, 2, 3...), only the DATE is kept (no time),
 * and there is no student id, IP address or access code in here.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class FeedbackResponse {

    private final String id;
    private final long sessionId;
    private final LocalDate submittedDate;
    private final ArrayList<Answer> answers;

    /** For a new response. */
    public FeedbackResponse(long sessionId, LocalDate submittedDate, ArrayList<Answer> answers) {
        this(UUID.randomUUID().toString(), sessionId, submittedDate, answers);
    }

    /** For a response read back from the database. */
    public FeedbackResponse(String id, long sessionId, LocalDate submittedDate, ArrayList<Answer> answers) {
        this.id = id;
        this.sessionId = sessionId;
        this.submittedDate = submittedDate;
        this.answers = new ArrayList<Answer>(answers);
    }

    public String getId() {
        return id;
    }

    public long getSessionId() {
        return sessionId;
    }

    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    public ArrayList<Answer> getAnswers() {
        return new ArrayList<Answer>(answers);
    }

    /** The answer for one question, or null if the student skipped it. */
    public Answer getAnswerFor(long questionId) {
        for (Answer answer : answers) {
            if (answer.getQuestionId() == questionId) {
                return answer;
            }
        }
        return null;
    }
}
