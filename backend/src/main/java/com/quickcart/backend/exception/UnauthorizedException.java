package com.quickcart.backend.exception;

/**
 * UnauthorizedException - Thrown when user is not authenticated
 * HTTP Status: 401 Unauthorized
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
