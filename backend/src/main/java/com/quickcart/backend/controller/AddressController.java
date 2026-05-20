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
    @PostMapping
    public Address addAddress(
            @RequestBody Address address
    ) {

        return service.addAddress(address);
    }
    @GetMapping("/{userId}")
    public List<Address> getUserAddresses(
            @PathVariable Long userId
    ) {

        return service.getUserAddresses(userId);
    }
    @DeleteMapping("/{id}")
    public String deleteAddress(
            @PathVariable Long id
    ) {

        return service.deleteAddress(id);
    }
}