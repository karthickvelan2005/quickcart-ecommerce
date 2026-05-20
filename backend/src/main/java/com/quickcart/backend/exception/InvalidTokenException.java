package com.quickcart.backend.exception;

/**
 * InvalidTokenException - Thrown when JWT token is invalid, expired, or malformed
 * HTTP Status: 401 Unauthorized
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
