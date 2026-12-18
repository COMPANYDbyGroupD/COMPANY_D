package com.companyd.studentfeedback.exception;

/**
 * Checked exception thrown by a {@code NotificationService} when an email
 * cannot be sent. Callers must handle it, which is how retries are enforced (FR21).
 */
public class EmailDeliveryException extends Exception {

    /**
     * Creates the exception.
     *
     * @param message what went wrong
     * @param cause   underlying mail error
     */
    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
