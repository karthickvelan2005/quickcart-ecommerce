package com.quickcart.backend.repository;

import com.quickcart.backend.model.VendorPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VendorPasswordRepository extends JpaRepository<VendorPassword, Long> {
    Optional<VendorPassword> findByUserId(Long userId);
}
