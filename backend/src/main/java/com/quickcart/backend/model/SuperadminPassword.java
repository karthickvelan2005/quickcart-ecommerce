package com.quickcart.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "superadmin_password")
public class SuperadminPassword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String hashedPassword;

    @Column(nullable = false)
    private Long createdAt;

    @Column(nullable = true)
    private Long updatedAt;

    // DEFAULT CONSTRUCTOR
    public SuperadminPassword() {
    }

    // PARAMETERIZED CONSTRUCTOR
    public SuperadminPassword(Long userId, String hashedPassword) {
        this.userId = userId;
        this.hashedPassword = hashedPassword;
        this.createdAt = System.currentTimeMillis();
    }

    // GETTERS AND SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
        this.updatedAt = System.currentTimeMillis();
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
