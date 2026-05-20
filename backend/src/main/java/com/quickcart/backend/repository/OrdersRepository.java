package com.quickcart.backend.repository;

import com.quickcart.backend.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdersRepository
        extends JpaRepository<Orders, Long> {

    List<Orders> findByUserId(Long userId);
}