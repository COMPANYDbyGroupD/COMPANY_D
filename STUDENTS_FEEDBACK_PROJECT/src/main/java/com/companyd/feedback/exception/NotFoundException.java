package com.companyd.feedback.exception;

/**
 * Thrown when a module, session, report or other record does not exist.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class NotFoundException extends FeedbackException {

    public NotFoundException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 404;
    }
}
