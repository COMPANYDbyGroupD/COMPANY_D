package com.companyd.studentfeedback.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Report workflow states (FR16) implemented with the State pattern: each state
 * knows which states may follow it.
 *
 * <pre>
 * DRAFT -> PENDING_APPROVAL -> APPROVED
 *                           -> REJECTED -> DRAFT (regenerated) -> PENDING_APPROVAL ...
 * </pre>
 */
public enum ReportStatus {
    /** Generated but not yet sent for review. */
    DRAFT {
        @Override
        public Set<ReportStatus> next() {
            return EnumSet.of(PENDING_APPROVAL);
        }
    },
    /** Waiting for the Dean. */
    PENDING_APPROVAL {
        @Override
        public Set<ReportStatus> next() {
            return EnumSet.of(APPROVED, REJECTED);
        }
    },
    /** Approved by the Dean; may be emailed. Final state. */
    APPROVED {
        @Override
        public Set<ReportStatus> next() {
            return EnumSet.noneOf(ReportStatus.class);
        }
    },
    /** Rejected with a comment; returns to the Administrator to be regenerated. */
    REJECTED {
        @Override
        public Set<ReportStatus> next() {
            return EnumSet.of(DRAFT);
        }
    };

    /**
     * States allowed after this one.
     *
     * @return allowed next states
     */
    public abstract Set<ReportStatus> next();

    /**
     * Whether a move to the target state is allowed.
     *
     * @param target requested state
     * @return true if allowed
     */
    public boolean canTransitionTo(ReportStatus target) {
        return next().contains(target);
    }
}
