package com.quickcart.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JwtUtil Component - Handles JWT token generation, validation, and claim extraction
 * Provides secure token management for role-based authentication
 */
@Component
public class JwtUtil {

    // Secret key for signing JWT tokens - should be at least 32 bytes for HS256
    private final String SECRET = "quickcartsecretkeyquickcartsecretkeylonger";

    // Token expiration time: 24 hours (in milliseconds)
    private final long TOKEN_EXPIRATION = 1000L * 60 * 60 * 24;

    /**
     * Generate signing key from secret string
     * @return Key object for JWT signing
     */
    private Key getSignKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    /**
     * Generate JWT token with email and role
     * @param email User email
     * @param role User role (SUPERADMIN, ADMIN, VENDOR, USER)
     * @return JWT token string
     */
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Generate JWT token with only email
     * @param email User email
     * @return JWT token string
     */
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Generate JWT token with role
     * @param email User email
     * @param role User role
     * @return JWT token string
     */
    public String generateTokenWithRole(String email, String role) {
        return generateToken(email, role);
    }

    /**
     * Extract all claims from JWT token
     * @param token JWT token string
     * @return Claims object containing all token data
     */
    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSignKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException | SignatureException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Extract email (subject) from JWT token
     * @param token JWT token string
     * @return Email extracted from token
     */
    public String extractEmail(String token) {
        Claims claims = extractAllClaims(token);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }

    /**
     * Extract role from JWT token claims
     * @param token JWT token string
     * @return Role extracted from token
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        if (claims != null) {
            return claims.get("role", String.class);
        }
        return null;
    }

    /**
     * Check if JWT token is expired
     * @param token JWT token string
     * @return true if token is expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = extractAllClaims(token);
            if (claims != null) {
                return claims.getExpiration().before(new Date());
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Validate JWT token
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSignKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (SignatureException | ExpiredJwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate JWT token against email
     * @param token JWT token string
     * @param email Expected email
     * @return true if token is valid and matches email, false otherwise
     */
    public boolean validateToken(String token, String email) {
        try {
            String extractedEmail = extractEmail(token);
            return extractedEmail != null && extractedEmail.equals(email) && validateToken(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get token expiration time in milliseconds
     * @return Token expiration duration
     */
    public long getTokenExpiration() {
        return TOKEN_EXPIRATION;
    }
}