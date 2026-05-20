package com.quickcart.backend.service;

import com.quickcart.backend.model.Address;

import com.quickcart.backend.repository.AddressRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository repository;

    // ADD ADDRESS
    public Address addAddress(
            Address address
    ) {

        return repository.save(address);
    }

    // GET USER ADDRESSES
    public List<Address> getUserAddresses(
            Long userId
    ) {

        return repository.findByUserId(userId);
    }

    // DELETE ADDRESS
    public String deleteAddress(
            Long id
    ) {

        repository.deleteById(id);

        return "Address Deleted";
    }
}