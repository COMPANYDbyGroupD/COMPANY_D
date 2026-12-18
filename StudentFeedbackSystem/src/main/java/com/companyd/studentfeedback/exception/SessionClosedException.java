package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when feedback is sent outside a session's open and close dates. */
public class SessionClosedException extends FeedbackSystemException {

    /** Creates the exception with a student-friendly message. */
    public SessionClosedException() {
        super("This feedback session is not open.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
