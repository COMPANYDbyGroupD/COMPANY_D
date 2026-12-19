package com.companyd.feedback.model;

/**
 * Report workflow (FR16-FR18):
 * DRAFT -> PENDING_APPROVAL -> APPROVED, or PENDING_APPROVAL -> REJECTED -> DRAFT.
 * Each status knows which statuses it may move to (State pattern idea).
 * Branch: feature/d1-domain-model (Galabada)
 */
public enum ReportStatus {
    DRAFT, PENDING_APPROVAL, APPROVED, REJECTED;

    /** True when a report in this status may move to the next status. */
    public boolean canMoveTo(ReportStatus next) {
        switch (this) {
            case DRAFT:
                return next == PENDING_APPROVAL;
            case PENDING_APPROVAL:
                return next == APPROVED || next == REJECTED;
            case REJECTED:
                return next == DRAFT;
            default:
                return false; // APPROVED is final
        }
    }
}
