package com.companyd.feedback.exception;

/**
 * Thrown when a student tries to answer a session that is not open.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class SessionClosedException extends FeedbackException {

    public SessionClosedException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 403;
    }
}
