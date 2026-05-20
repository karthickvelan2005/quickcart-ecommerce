package com.quickcart.backend.service;

import com.quickcart.backend.dto.RegistrationRequest;
import com.quickcart.backend.exception.UnauthorizedException;
import com.quickcart.backend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * AuthenticationService - Handles user authentication logic
 * Delegates to UserService for core authentication operations
 * Provides a clean interface for authentication controller
 */
@Service
public class AuthenticationService {

    @Autowired
    private UserService userService;

    /**
     * Register new user
     * @param registrationRequest Contains user details and password
     * @return Success message or error message
     */
    public String registerUser(RegistrationRequest registrationRequest) {
        try {
            // Create user object from registration request
            User user = new User();
            user.setName(registrationRequest.getName());
            user.setEmail(registrationRequest.getEmail());
            user.setMobileNumber(registrationRequest.getMobileNumber());
            user.setRole(registrationRequest.getRole());

            // Call UserService to register
            return userService.registerUser(user, registrationRequest.getPassword());

        } catch (Exception e) {
            throw new UnauthorizedException("Registration failed: " + e.getMessage());
        }
    }

    /**
     * Login user with email and password
     * @param email User email
     * @param password User password (plain text)
     * @return Success message or error message
     */
    public String loginUser(String email, String password) {
        try {
            // Call UserService to login
            return userService.loginUser(email, password);

        } catch (Exception e) {
            throw new UnauthorizedException("Login failed: " + e.getMessage());
        }
    }

    /**
     * Validate user credentials for a specific role
     * @param email User email
     * @param password User password
     * @param expectedRole Expected user role
     * @return true if credentials match and role is correct, false otherwise
     */
    public boolean validateUserByRole(String email, String password, String expectedRole) {
        try {
            String result = loginUser(email, password);
            if (result == null || result.contains("Invalid")) {
                return false;
            }

            // Check if user role matches expected role
            User user = userService.getUserByEmail(email);
            return user != null && user.getRole().equals(expectedRole);

        } catch (Exception e) {
            return false;
        }
    }
}
