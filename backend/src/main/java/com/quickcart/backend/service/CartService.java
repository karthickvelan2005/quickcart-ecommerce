package com.quickcart.backend.service;

import com.quickcart.backend.model.Cart;

import com.quickcart.backend.repository.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartRepository repository;

    // ADD TO CART
    public Cart addToCart(
            Cart cart
    ) {

        return repository.save(cart);
    }

    // VIEW USER CART
    public List<Cart> getUserCart(
            Long userId
    ) {

        return repository.findByUserId(userId);
    }

    // UPDATE CART QUANTITY
    public Cart updateCart(
            Long id,
            Cart cart
    ) {

        Cart existingCart =

                repository.findById(id)
                        .orElse(null);

        // IF CART EXISTS
        if (existingCart != null) {

            existingCart.setQuantity(
                    cart.getQuantity()
            );

            return repository.save(existingCart);
        }

        return null;
    }

    // REMOVE CART ITEM
    public String removeCartItem(
            Long id
    ) {

        repository.deleteById(id);

        return "Item Removed From Cart";
    }
}