package com.quickcart.backend.controller;

import com.quickcart.backend.model.Product;
import com.quickcart.backend.service.ProductService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@CrossOrigin("*")
public class ProductController {

    @Autowired
    private ProductService service;

    // ADD PRODUCT
    @PostMapping
    public Product addProduct(
            @RequestBody Product product
    ) {

        return service.addProduct(product);
    }

    // GET ALL PRODUCTS
    @GetMapping
    public List<Product> getProducts() {

        return service.getAllProducts();
    }

    // GET PRODUCT BY ID
    @GetMapping("/{id}")
    public Product getProductById(
            @PathVariable Long id
    ) {

        return service.getProductById(id);
    }

    // UPDATE PRODUCT
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,

            @RequestBody Product product
    ) {

        return service.updateProduct(id, product);
    }

    // DELETE PRODUCT
    @DeleteMapping("/{id}")
    public String deleteProduct(
            @PathVariable Long id
    ) {

        return service.deleteProduct(id);
    }
}