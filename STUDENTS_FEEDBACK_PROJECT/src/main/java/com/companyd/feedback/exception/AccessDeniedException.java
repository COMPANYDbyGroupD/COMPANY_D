package com.companyd.feedback.exception;

/**
 * Thrown when a logged-in user tries to open something that is not theirs.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class AccessDeniedException extends FeedbackException {

    public AccessDeniedException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 403;
    }
}
