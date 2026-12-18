package com.companyd.studentfeedback.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns every error into a JSON body {@code {status, message, fieldErrors}} so
 * invalid input never crashes the application (reliability NFR).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles the system's own exceptions.
     *
     * @param ex the exception
     * @return error body with the exception's status
     */
    @ExceptionHandler(FeedbackSystemException.class)
    public ResponseEntity<Map<String, Object>> handleDomain(FeedbackSystemException ex) {
        Map<String, String> fields = ex instanceof ValidationException v ? v.getFieldErrors() : Map.of();
        LOG.info("Request rejected: {}", ex.getMessage());
        return body(ex.getStatus(), ex.getMessage(), fields);
    }

    /**
     * Handles bean-validation failures on request bodies.
     *
     * @param ex the exception
     * @return 400 with one message per invalid field
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleInvalid(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return body(HttpStatus.BAD_REQUEST, "Please correct the highlighted fields.", fields);
    }

    /**
     * Handles setter validation in the model (e.g. a module level of 7).
     *
     * @param ex the exception
     * @return 400 with the message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegal(IllegalArgumentException ex) {
        return body(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    /**
     * Handles access to another user's data.
     *
     * @param ex the exception
     * @return 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleDenied(AccessDeniedException ex) {
        return body(HttpStatus.FORBIDDEN, "You do not have access to this item.", Map.of());
    }

    /**
     * Last-resort handler: logs the error and returns a generic message.
     *
     * @param ex the exception
     * @return 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        LOG.error("Unexpected error", ex);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.", Map.of());
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message, Map<String, String> fields) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", status.value());
        map.put("message", message);
        map.put("fieldErrors", fields);
        map.put("date", LocalDate.now().toString());
        return ResponseEntity.status(status).body(map);
    }
}
