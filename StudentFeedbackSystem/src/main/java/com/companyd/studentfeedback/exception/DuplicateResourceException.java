package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when creating a record whose unique key already exists. */
public class DuplicateResourceException extends FeedbackSystemException {

    /**
     * Creates the exception.
     *
     * @param message description of the clash
     */
    public DuplicateResourceException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
