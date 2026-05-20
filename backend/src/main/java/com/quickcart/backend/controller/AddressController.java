package com.quickcart.backend.controller;

import com.quickcart.backend.model.Address;

import com.quickcart.backend.service.AddressService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
@CrossOrigin("*")
public class AddressController {

    @Autowired
    private AddressService service;

    // ADD ADDRESS
    @PostMapping
    public Address addAddress(
            @RequestBody Address address
    ) {

        return service.addAddress(address);
    }

    // GET USER ADDRESSES
    @GetMapping("/{userId}")
    public List<Address> getUserAddresses(
            @PathVariable Long userId
    ) {

        return service.getUserAddresses(userId);
    }

    // DELETE ADDRESS
    @DeleteMapping("/{id}")
    public String deleteAddress(
            @PathVariable Long id
    ) {

        return service.deleteAddress(id);
    }
}