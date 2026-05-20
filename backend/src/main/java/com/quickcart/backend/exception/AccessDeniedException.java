package com.quickcart.backend.exception;

/**
 * AccessDeniedException - Thrown when user is authenticated but lacks required role/permissions
 * HTTP Status: 403 Forbidden
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}
