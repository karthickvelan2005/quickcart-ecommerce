package com.quickcart.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * User Entity - Represents a user in the e-commerce platform
 * Supports role-based access control (SUPERADMIN, ADMIN, VENDOR, USER)
 * Includes single-tab session protection via activeToken tracking
 */
@Entity
@Table(name = "userapi")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NAME
    private String name;

    // EMAIL - Unique identifier
    @Column(unique = true, nullable = false)
    private String email;

    // MOBILE NUMBER
    private String mobileNumber;

    // ROLE - SUPERADMIN, ADMIN, VENDOR, USER
    @Column(nullable = false)
    private String role;

    // ACTIVE TOKEN - Stores the latest valid JWT token for this user
    // Used for single-tab session protection
    @Column(columnDefinition = "LONGTEXT")
    private String activeToken;

    // LAST LOGIN TIMESTAMP - Track when user last logged in
    private LocalDateTime lastLoginTime;

    // DEFAULT CONSTRUCTOR
    public User() {
    }

    // PARAMETERIZED CONSTRUCTOR
    public User(
            Long id,
            String name,
            String email,
            String mobileNumber,
            String role
    ) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.role = role;
    }

    // GETTER - ID
    public Long getId() {
        return id;
    }

    // SETTER - ID
    public void setId(Long id) {
        this.id = id;
    }

    // GETTER - NAME
    public String getName() {
        return name;
    }

    // SETTER - NAME
    public void setName(String name) {
        this.name = name;
    }

    // GETTER - EMAIL
    public String getEmail() {
        return email;
    }

    // SETTER - EMAIL
    public void setEmail(String email) {
        this.email = email;
    }

    // GETTER - MOBILE NUMBER
    public String getMobileNumber() {
        return mobileNumber;
    }

    // SETTER - MOBILE NUMBER
    public void setMobileNumber(
            String mobileNumber
    ) {
        this.mobileNumber = mobileNumber;
    }

    // GETTER - ROLE
    public String getRole() {
        return role;
    }

    // SETTER - ROLE
    public void setRole(String role) {
        this.role = role;
    }

    // GETTER - ACTIVE TOKEN
    public String getActiveToken() {
        return activeToken;
    }

    // SETTER - ACTIVE TOKEN
    public void setActiveToken(String activeToken) {
        this.activeToken = activeToken;
    }

    // GETTER - LAST LOGIN TIME
    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    // SETTER - LAST LOGIN TIME
    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
}