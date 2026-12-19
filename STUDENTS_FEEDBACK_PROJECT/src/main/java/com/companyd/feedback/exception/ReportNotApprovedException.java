package com.companyd.feedback.exception;

/**
 * Thrown when someone tries to email a report that the Dean has not approved (FR21).
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class ReportNotApprovedException extends FeedbackException {

    public ReportNotApprovedException(String message) {
        super(message);
    }

    @Override
    public int getStatus() {
        return 409;
    }
}
