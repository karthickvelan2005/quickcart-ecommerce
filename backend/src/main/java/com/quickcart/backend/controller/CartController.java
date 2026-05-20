package com.quickcart.backend.controller;

import com.quickcart.backend.model.Cart;

import com.quickcart.backend.service.CartService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@CrossOrigin("*")
public class CartController {

    @Autowired
    private CartService service;

    // ADD TO CART
    @PostMapping
    public Cart addToCart(
            @RequestBody Cart cart
    ) {

        return service.addToCart(cart);
    }

    // VIEW USER CART
    @GetMapping("/{userId}")
    public List<Cart> getUserCart(
            @PathVariable Long userId
    ) {

        return service.getUserCart(userId);
    }

    // UPDATE CART QUANTITY
    @PutMapping("/{id}")
    public Cart updateCart(
            @PathVariable Long id,
            @RequestBody Cart cart
    ) {

        return service.updateCart(id, cart);
    }

    // REMOVE CART ITEM
    @DeleteMapping("/{id}")
    public String removeCartItem(
            @PathVariable Long id
    ) {

        return service.removeCartItem(id);
    }
}