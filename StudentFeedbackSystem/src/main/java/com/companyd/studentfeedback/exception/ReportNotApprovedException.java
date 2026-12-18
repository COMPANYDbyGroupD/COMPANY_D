package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when something tries to email a report that the Dean has not approved (FR21). */
public class ReportNotApprovedException extends FeedbackSystemException {

    /**
     * Creates the exception.
     *
     * @param reportId report that was not approved
     */
    public ReportNotApprovedException(Long reportId) {
        super("Report " + reportId + " is not approved and cannot be emailed.");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
