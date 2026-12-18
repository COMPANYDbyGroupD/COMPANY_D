package com.companyd.studentfeedback.model;

/** Life cycle of a feedback session. */
public enum SessionStatus {
    /** Created; accepts feedback between its open and close dates. */
    SCHEDULED,
    /** Closed manually or after the close date; no more submissions. */
    CLOSED
}
