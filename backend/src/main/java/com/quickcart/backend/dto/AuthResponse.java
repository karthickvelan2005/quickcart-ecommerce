package com.quickcart.backend.dto;

/**
 * AuthResponse DTO - Represents successful authentication response
 * Contains JWT token and user details
 */
public class AuthResponse {

    private String token;
    private String email;
    private String role;
    private String name;
    private Long userId;
    private String message;

    // DEFAULT CONSTRUCTOR
    public AuthResponse() {
    }

    // PARAMETERIZED CONSTRUCTOR
    public AuthResponse(
            String token,
            String email,
            String role,
            String name,
            Long userId,
            String message
    ) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.name = name;
        this.userId = userId;
        this.message = message;
    }

    // GETTER - TOKEN
    public String getToken() {
        return token;
    }

    // SETTER - TOKEN
    public void setToken(String token) {
        this.token = token;
    }

    // GETTER - EMAIL
    public String getEmail() {
        return email;
    }

    // SETTER - EMAIL
    public void setEmail(String email) {
        this.email = email;
    }

    // GETTER - ROLE
    public String getRole() {
        return role;
    }

    // SETTER - ROLE
    public void setRole(String role) {
        this.role = role;
    }

    // GETTER - NAME
    public String getName() {
        return name;
    }

    // SETTER - NAME
    public void setName(String name) {
        this.name = name;
    }

    // GETTER - USER ID
    public Long getUserId() {
        return userId;
    }

    // SETTER - USER ID
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // GETTER - MESSAGE
    public String getMessage() {
        return message;
    }

    // SETTER - MESSAGE
    public void setMessage(String message) {
        this.message = message;
    }
}
