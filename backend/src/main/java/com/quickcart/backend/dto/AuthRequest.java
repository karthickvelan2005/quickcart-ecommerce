package com.quickcart.backend.dto;

/**
 * AuthRequest DTO - Captures login credentials
 * Used for user authentication with email and password
 */
public class AuthRequest {

    private String email;
    private String password;

    // DEFAULT CONSTRUCTOR
    public AuthRequest() {
    }

    // PARAMETERIZED CONSTRUCTOR
    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // GETTER - EMAIL
    public String getEmail() {
        return email;
    }

    // SETTER - EMAIL
    public void setEmail(String email) {
        this.email = email;
    }

    // GETTER - PASSWORD
    public String getPassword() {
        return password;
    }

    // SETTER - PASSWORD
    public void setPassword(String password) {
        this.password = password;
    }
}
