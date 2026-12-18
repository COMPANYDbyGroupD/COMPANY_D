package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a requested record does not exist. */
public class ResourceNotFoundException extends FeedbackSystemException {

    /**
     * Creates the exception.
     *
     * @param what kind of record, e.g. "Module"
     * @param id   identifier that was looked up
     */
    public ResourceNotFoundException(String what, Object id) {
        super(what + " " + id + " was not found.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
