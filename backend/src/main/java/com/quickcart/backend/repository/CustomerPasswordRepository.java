package com.quickcart.backend.repository;

import com.quickcart.backend.model.CustomerPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerPasswordRepository extends JpaRepository<CustomerPassword, Long> {
    Optional<CustomerPassword> findByUserId(Long userId);
}
