package com.companyd.studentfeedback.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a session has fewer responses than the anonymity threshold (FR15). */
public class InsufficientResponsesException extends FeedbackSystemException {

    private final long responses;
    private final int threshold;

    /**
     * Creates the exception.
     *
     * @param responses responses received
     * @param threshold minimum required
     */
    public InsufficientResponsesException(long responses, int threshold) {
        super("Only " + responses + " responses received; at least " + threshold
                + " are needed to protect anonymity. No report was produced.");
        this.responses = responses;
        this.threshold = threshold;
    }

    public long getResponses() {
        return responses;
    }

    public int getThreshold() {
        return threshold;
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }
}
