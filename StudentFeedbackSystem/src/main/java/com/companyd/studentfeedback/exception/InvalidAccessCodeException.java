package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when an access code does not exist for the session being answered. */
public class InvalidAccessCodeException extends FeedbackSystemException {

    /** Creates the exception with a student-friendly message. */
    public InvalidAccessCodeException() {
        super("The access code is not valid for this feedback session.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
