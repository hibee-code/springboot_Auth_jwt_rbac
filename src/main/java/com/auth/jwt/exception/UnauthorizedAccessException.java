package com.auth.jwt.exception;

/**
 * Exception thrown when a user attempts unauthorized access
 */
public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
