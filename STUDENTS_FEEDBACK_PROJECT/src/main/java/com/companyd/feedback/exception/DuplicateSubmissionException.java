package com.companyd.feedback.exception;

/**
 * Thrown when an access code has already been used (FR5).
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class DuplicateSubmissionException extends FeedbackException {

    public DuplicateSubmissionException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 409;
    }
}
