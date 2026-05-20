package com.quickcart.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * ErrorResponse DTO - Standardized error response format
 * Used for all error scenarios (401, 403, 400, etc.)
 */
public class ErrorResponse {

    private int status;
    private String message;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    // DEFAULT CONSTRUCTOR
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    // PARAMETERIZED CONSTRUCTOR
    public ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // GETTER - STATUS
    public int getStatus() {
        return status;
    }

    // SETTER - STATUS
    public void setStatus(int status) {
        this.status = status;
    }

    // GETTER - MESSAGE
    public String getMessage() {
        return message;
    }

    // SETTER - MESSAGE
    public void setMessage(String message) {
        this.message = message;
    }

    // GETTER - TIMESTAMP
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // SETTER - TIMESTAMP
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
