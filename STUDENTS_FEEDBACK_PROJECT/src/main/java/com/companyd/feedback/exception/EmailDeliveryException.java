package com.companyd.feedback.exception;

/**
 * Thrown when the SMTP server cannot send an email. The sender catches it and tries again (FR21).
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class EmailDeliveryException extends Exception {

    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
