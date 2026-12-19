package com.companyd.feedback.exception;

/**
 * Thrown when a record with the same key already exists, for example a module code.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class DuplicateRecordException extends FeedbackException {

    public DuplicateRecordException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 409;
    }
}
