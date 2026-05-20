package com.quickcart.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickcart.backend.dto.ErrorResponse;
import com.quickcart.backend.exception.InvalidTokenException;
import com.quickcart.backend.repository.UserRepository;
import com.quickcart.backend.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

/**
 * JwtAuthenticationFilter - Validates JWT token on every request
 * Checks token validity and single-tab session protection
 * Implements OncePerRequestFilter to ensure filter runs only once per request
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            // Extract JWT token from Authorization header
            String authHeader = request.getHeader("Authorization");
            String token = null;
            String email = null;

            // Extract token from "Bearer <token>" format
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
                email = jwtUtil.extractEmail(token);
            }

            // If token and email are extracted, validate them
            if (token != null && email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Check if token is valid
                if (!jwtUtil.validateToken(token)) {
                    sendUnauthorizedError(response, "Invalid or expired token");
                    return;
                }

                // Fetch user from database
                User user = userRepository.findByEmail(email);
                if (user == null) {
                    sendUnauthorizedError(response, "User not found");
                    return;
                }

                // Check if the token matches the active token (single-tab session protection)
                if (user.getActiveToken() == null || !user.getActiveToken().equals(token)) {
                    sendUnauthorizedError(response, "Session expired. Please login again");
                    return;
                }

                // Extract role from token
                String role = jwtUtil.extractRole(token);
                if (role == null) {
                    sendUnauthorizedError(response, "Role not found in token");
                    return;
                }

                // Create authorities collection with user's role
                Collection<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));

                // Create authentication token
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(
                                email, 
                                null, 
                                authorities
                        );
                
                // Set request details
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            // Continue with filter chain
            filterChain.doFilter(request, response);

        } catch (InvalidTokenException e) {
            sendUnauthorizedError(response, e.getMessage());
        } catch (Exception e) {
            logger.error("Authentication Filter Error: " + e.getMessage(), e);
            sendUnauthorizedError(response, "Authentication failed");
        }
    }

    /**
     * Send 401 Unauthorized error response
     * @param response HttpServletResponse
     * @param message Error message
     */
    private void sendUnauthorizedError(
            HttpServletResponse response,
            String message
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        
        ErrorResponse errorResponse = new ErrorResponse(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
