package com.companyd.feedback.exception;

/**
 * Thrown when an access code does not exist for the session.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class InvalidAccessCodeException extends FeedbackException {

    public InvalidAccessCodeException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 400;
    }
}
