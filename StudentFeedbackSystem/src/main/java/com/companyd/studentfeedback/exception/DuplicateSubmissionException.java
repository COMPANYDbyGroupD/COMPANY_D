package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when an access code has already been used for its session (FR5). */
public class DuplicateSubmissionException extends FeedbackSystemException {

    /** Creates the exception with a student-friendly message. */
    public DuplicateSubmissionException() {
        super("This access code has already been used. Each code can submit feedback only once.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
