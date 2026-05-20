package com.quickcart.backend.repository;

import com.quickcart.backend.model.AdminPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminPasswordRepository extends JpaRepository<AdminPassword, Long> {
    Optional<AdminPassword> findByUserId(Long userId);
}
