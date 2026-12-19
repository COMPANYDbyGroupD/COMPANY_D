package com.companyd.feedback.exception;

/**
 * Thrown when a staff page or API is used without logging in.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class NotLoggedInException extends FeedbackException {

    public NotLoggedInException() {
        super("Please log in.");
    }

    @Override
    public int getStatus() {
        return 401;
    }
}
