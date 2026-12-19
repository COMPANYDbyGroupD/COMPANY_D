package com.companyd.feedback.exception;

/**
 * Thrown when a session has fewer responses than the minimum, so no report is made (FR15).
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class InsufficientResponsesException extends FeedbackException {

    public InsufficientResponsesException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 422;
    }
}
