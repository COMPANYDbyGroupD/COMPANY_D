package com.companyd.feedback.repository;

/**
 * Wraps an SQLException so the rest of the program does not need to know about JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
