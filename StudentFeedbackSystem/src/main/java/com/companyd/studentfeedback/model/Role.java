package com.companyd.studentfeedback.model;

/** Staff roles (FR23). Students never log in, so they have no role. */
public enum Role {
    /** Faculty administrator who configures modules, sessions and questions. */
    ADMIN,
    /** Dean or relevant officer who approves or rejects reports. */
    DEAN,
    /** Lecturer in Charge, read-only access to own approved reports. */
    LIC
}
