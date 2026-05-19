package com.auth.jwt.exception;

/**
 * Exception thrown when a refresh or access token is invalid or revoked.
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
