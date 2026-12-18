package com.companyd.studentfeedback.exception;

import com.companyd.studentfeedback.model.ReportStatus;
import org.springframework.http.HttpStatus;

/** Thrown when a report status change is not allowed by the workflow (FR16). */
public class InvalidStatusTransitionException extends FeedbackSystemException {

    /**
     * Creates the exception.
     *
     * @param from current status
     * @param to   requested status
     */
    public InvalidStatusTransitionException(ReportStatus from, ReportStatus to) {
        super("A report cannot move from " + from + " to " + to + ".");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
