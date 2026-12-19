package com.companyd.feedback.exception;

/**
 * Parent of all our own checked exceptions. Each one carries the HTTP status code
 * that the web layer sends back to the browser.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public abstract class FeedbackException extends Exception {

    public FeedbackException(String message) {
        super(message);
    }

    /** HTTP status code, for example 400 or 404. */
    public abstract int getStatus();
}
