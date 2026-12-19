package com.companyd.feedback.exception;

import com.companyd.feedback.model.ReportStatus;

/**
 * Thrown when a report is moved along an arrow that the workflow does not allow,
 * for example DRAFT straight to APPROVED.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class InvalidStatusTransitionException extends FeedbackException {

    public InvalidStatusTransitionException(ReportStatus from, ReportStatus to) {
        super("A report cannot move from " + from + " to " + to + ".");
    }

    @Override
    public int getStatus() {
        return 409;
    }
}
