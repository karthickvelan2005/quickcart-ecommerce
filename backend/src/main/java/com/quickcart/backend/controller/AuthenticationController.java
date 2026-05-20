package com.quickcart.backend.controller;

import com.quickcart.backend.config.JwtUtil;
import com.quickcart.backend.dto.AuthRequest;
import com.quickcart.backend.dto.AuthResponse;
import com.quickcart.backend.dto.RegistrationRequest;
import com.quickcart.backend.exception.AccessDeniedException;
import com.quickcart.backend.exception.UnauthorizedException;
import com.quickcart.backend.model.User;
import com.quickcart.backend.repository.UserRepository;
import com.quickcart.backend.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * AuthenticationController - Handles user authentication (login/logout)
 * Manages JWT token generation and session tracking
 * Endpoints: /api/auth/login, /api/auth/register, /api/auth/logout
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * User login endpoint
     * Validates credentials and generates JWT token
     * Implements single-tab session protection by invalidating previous token
     * 
     * @param authRequest Contains email and password
     * @return AuthResponse with JWT token and user details
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        try {
            // Validate input
            if (authRequest.getEmail() == null || authRequest.getEmail().trim().isEmpty()) {
                throw new UnauthorizedException("Email is required");
            }
            if (authRequest.getPassword() == null || authRequest.getPassword().trim().isEmpty()) {
                throw new UnauthorizedException("Password is required");
            }

            // Find user by email
            User user = userRepository.findByEmail(authRequest.getEmail());
            if (user == null) {
                throw new UnauthorizedException("Invalid email or password");
            }

            // Validate password using BCrypt
            String result = authenticationService.loginUser(authRequest.getEmail(), authRequest.getPassword());
            if (result == null || result.equals("Invalid email or password")) {
                throw new UnauthorizedException("Invalid email or password");
            }

            // Generate new JWT token with role
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

            // Update user's active token - single-tab session protection
            // This invalidates any previous tokens
            user.setActiveToken(token);
            user.setLastLoginTime(LocalDateTime.now());
            userRepository.save(user);

            // Return success response with token and user details
            AuthResponse authResponse = new AuthResponse(
                    token,
                    user.getEmail(),
                    user.getRole(),
                    user.getName(),
                    user.getId(),
                    "Login successful"
            );
            return ResponseEntity.ok(authResponse);

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Login failed: " + e.getMessage());
        }
    }

    /**
     * User registration endpoint
     * Creates new user account with specified role
     * 
     * @param registrationRequest Contains user details and password
     * @return AuthResponse with success message
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegistrationRequest registrationRequest) {
        try {
            // Validate input
            if (registrationRequest.getName() == null || registrationRequest.getName().trim().isEmpty()) {
                throw new UnauthorizedException("Name is required");
            }
            if (registrationRequest.getEmail() == null || registrationRequest.getEmail().trim().isEmpty()) {
                throw new UnauthorizedException("Email is required");
            }
            if (registrationRequest.getPassword() == null || registrationRequest.getPassword().trim().isEmpty()) {
                throw new UnauthorizedException("Password is required");
            }
            if (registrationRequest.getMobileNumber() == null || registrationRequest.getMobileNumber().trim().isEmpty()) {
                throw new UnauthorizedException("Mobile Number is required");
            }
            if (registrationRequest.getRole() == null || registrationRequest.getRole().trim().isEmpty()) {
                throw new UnauthorizedException("Role is required");
            }

            // Check if email already exists
            User existingUser = userRepository.findByEmail(registrationRequest.getEmail());
            if (existingUser != null) {
                throw new UnauthorizedException("Email already registered");
            }

            // Call service to register user
            String result = authenticationService.registerUser(registrationRequest);
            if (result == null || result.contains("already")) {
                throw new UnauthorizedException(result);
            }

            AuthResponse authResponse = new AuthResponse();
            authResponse.setMessage("Registration successful. Please login.");
            return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Registration failed: " + e.getMessage());
        }
    }

    /**
     * User logout endpoint
     * Clears the active token from database
     * Requires valid JWT token in Authorization header
     * 
     * @param authHeader Authorization header containing Bearer token
     * @return AuthResponse with success message
     */
    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new UnauthorizedException("Token is required");
            }

            String token = authHeader.substring(7);
            String email = jwtUtil.extractEmail(token);

            if (email == null) {
                throw new UnauthorizedException("Invalid token");
            }

            User user = userRepository.findByEmail(email);
            if (user == null) {
                throw new UnauthorizedException("User not found");
            }

            // Clear active token from database
            user.setActiveToken(null);
            user.setLastLoginTime(LocalDateTime.now());
            userRepository.save(user);

            AuthResponse authResponse = new AuthResponse();
            authResponse.setMessage("Logout successful");
            return ResponseEntity.ok(authResponse);

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Logout failed: " + e.getMessage());
        }
    }

    /**
     * Validate token endpoint
     * Checks if provided token is valid and returns user information
     * 
     * @param authHeader Authorization header containing Bearer token
     * @return AuthResponse with user details if token is valid
     */
    @GetMapping("/validate")
    public ResponseEntity<AuthResponse> validateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new UnauthorizedException("Token is required");
            }

            String token = authHeader.substring(7);
            
            // Validate token
            if (!jwtUtil.validateToken(token)) {
                throw new UnauthorizedException("Invalid or expired token");
            }

            String email = jwtUtil.extractEmail(token);
            if (email == null) {
                throw new UnauthorizedException("Invalid token");
            }

            User user = userRepository.findByEmail(email);
            if (user == null) {
                throw new UnauthorizedException("User not found");
            }

            // Check if token matches active token (single-tab protection)
            if (!user.getActiveToken().equals(token)) {
                throw new UnauthorizedException("Session expired. Please login again");
            }

            AuthResponse authResponse = new AuthResponse(
                    token,
                    user.getEmail(),
                    user.getRole(),
                    user.getName(),
                    user.getId(),
                    "Token is valid"
            );
            return ResponseEntity.ok(authResponse);

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Token validation failed: " + e.getMessage());
        }
    }
}
