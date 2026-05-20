package com.quickcart.backend.service;

import com.quickcart.backend.model.Orders;

import com.quickcart.backend.repository.OrdersRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.util.List;

import java.util.UUID;

@Service
public class OrdersService {

    @Autowired
    private OrdersRepository repository;

    // PLACE ORDER
    public Orders placeOrder(Orders order) {

        // GENERATE UNIQUE ORDER ID
        String generatedOrderId =

                "QC" +

                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        // SET ORDER ID
        order.setOrderId(generatedOrderId);

        // SET DEFAULT STATUS
        order.setOrderStatus(
                "ORDER PLACED"
        );

        // SAVE ORDER
        return repository.save(order);
    }

    // GET USER ORDERS
    public List<Orders> getUserOrders(
            Long userId
    ) {

        return repository.findByUserId(userId);
    }

    // GET ALL ORDERS
    public List<Orders> getAllOrders() {

        return repository.findAll();
    }

    // CANCEL ORDER
    public Orders cancelOrder(
            Long id
    ) {

        Orders order =

                repository.findById(id)
                        .orElse(null);

        // IF ORDER EXISTS
        if (order != null) {

            order.setOrderStatus(
                    "ORDER CANCELLED"
            );

            return repository.save(order);
        }

        return null;
    }
}