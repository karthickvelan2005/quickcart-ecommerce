package com.quickcart.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * SecurityConfig - Configures Spring Security with role-based access control
 * Implements JWT authentication filter and session management
 * All endpoints are stateless - session is maintained via JWT tokens
 */
@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    /**
     * Configure security filter chain with role-based access control
     * @param http HttpSecurity object
     * @return SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Disable CSRF - stateless API doesn't need CSRF protection
                .csrf(csrf -> csrf.disable())
                
                // Configure exception handling
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                
                // Use stateless session policy - each request must have valid JWT
                .sessionManagement(sessionManagement -> sessionManagement
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                
                // Configure authorization for different endpoints
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - no authentication required
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/public/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        
                        // Superadmin endpoints - requires SUPERADMIN role
                        .requestMatchers("/api/superadmin/**").hasRole("SUPERADMIN")
                        
                        // Admin endpoints - requires ADMIN role
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        
                        // Vendor endpoints - requires VENDOR role
                        .requestMatchers("/api/vendor/**").hasRole("VENDOR")
                        
                        // User endpoints - requires USER role (customer/user)
                        .requestMatchers("/api/user/**").hasRole("USER")
                        
                        // All other requests require authentication
                        .anyRequest().authenticated()
                );

        // Add JWT authentication filter before UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Password encoder bean - uses BCrypt for secure password hashing
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}