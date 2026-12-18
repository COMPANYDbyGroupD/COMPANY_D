package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;

/**
 * Thrown when submitted data breaks a rule, e.g. a mandatory question left
 * empty or a rating outside 1 to 5 (FR4). Carries per-field messages so the
 * form can highlight each problem.
 */
public class ValidationException extends FeedbackSystemException {

    private final transient Map<String, String> fieldErrors;

    /**
     * Creates the exception for a single problem.
     *
     * @param message description of the problem
     */
    public ValidationException(String message) {
        this(message, Map.of());
    }

    /**
     * Creates the exception with messages per field.
     *
     * @param message     summary message
     * @param fieldErrors field name (or question id) to message
     */
    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    /**
     * Field-level messages.
     *
     * @return unmodifiable map of field to message
     */
    public Map<String, String> getFieldErrors() {
        return Collections.unmodifiableMap(fieldErrors);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
