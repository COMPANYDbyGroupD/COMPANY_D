package com.companyd.studentfeedback.model;

/** Email delivery states shown to the Administrator (FR22). */
public enum DeliveryStatus {
    /** Sent successfully. */
    SENT,
    /** All attempts failed. */
    FAILED,
    /** A send failed and another attempt is due. */
    RETRYING
}
