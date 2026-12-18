package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/**
 * Base class of the system's custom unchecked exceptions.
 *
 * <p>Each subclass states the HTTP status it maps to, so
 * {@link GlobalExceptionHandler} can turn any of them into a clean JSON error
 * instead of crashing the request (reliability NFR).</p>
 */
public abstract class FeedbackSystemException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message message safe to show to the user
     */
    protected FeedbackSystemException(String message) {
        super(message);
    }

    /**
     * HTTP status returned to the browser.
     *
     * @return the status for this kind of error
     */
    public abstract HttpStatus getStatus();
}
