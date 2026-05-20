package com.quickcart.backend.repository;

import com.quickcart.backend.model.SuperadminPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SuperadminPasswordRepository extends JpaRepository<SuperadminPassword, Long> {
    Optional<SuperadminPassword> findByUserId(Long userId);
}
