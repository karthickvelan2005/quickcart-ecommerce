package com.quickcart.backend.controller;

import com.quickcart.backend.model.Orders;

import com.quickcart.backend.service.OrdersService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin("*")
public class OrdersController {

    @Autowired
    private OrdersService service;

    // PLACE ORDER
    @PostMapping
    public Orders placeOrder(
            @RequestBody Orders order
    ) {

        return service.placeOrder(order);
    }

    // GET USER ORDERS
    @GetMapping("/user/{userId}")
    public List<Orders> getUserOrders(
            @PathVariable Long userId
    ) {

        return service.getUserOrders(userId);
    }

    // GET ALL ORDERS
    @GetMapping
    public List<Orders> getAllOrders() {

        return service.getAllOrders();
    }

    // CANCEL ORDER
    @PutMapping("/cancel/{id}")
    public Orders cancelOrder(
            @PathVariable Long id
    ) {

        return service.cancelOrder(id);
    }
}