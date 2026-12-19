package com.companyd.feedback.exception;

import java.util.HashMap;

/**
 * Thrown when submitted data is wrong. Holds one message per field,
 * for example question id "1005" gives "This question is required."
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class ValidationException extends FeedbackException {

    private final HashMap<String, String> fieldErrors;

    public ValidationException(String message) {
        this(message, new HashMap<String, String>());
    }

    public ValidationException(String message, HashMap<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = new HashMap<String, String>(fieldErrors);
    }

    public HashMap<String, String> getFieldErrors() {
        return new HashMap<String, String>(fieldErrors);
    }

    @Override
    public int getStatus() {
        return 400;
    }
}
