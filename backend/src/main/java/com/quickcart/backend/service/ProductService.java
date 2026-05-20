package com.quickcart.backend.service;

import com.quickcart.backend.model.Product;

import com.quickcart.backend.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    // ADD PRODUCT
    public Product addProduct(Product product) {

        return repository.save(product);
    }

    // GET ALL PRODUCTS
    public List<Product> getAllProducts() {

        return repository.findAll();
    }

    // GET PRODUCT BY ID
    public Product getProductById(Long id) {

        return repository.findById(id)
                .orElse(null);
    }

    // UPDATE PRODUCT
    public Product updateProduct(
            Long id,

            Product product
    ) {

        Product existing =
                repository.findById(id)
                        .orElse(null);

        if (existing != null) {

            existing.setName(product.getName());

            existing.setDescription(
                    product.getDescription()
            );

            existing.setPrice(product.getPrice());

            existing.setStock(product.getStock());

            existing.setImageUrl(
                    product.getImageUrl()
            );

            return repository.save(existing);
        }

        return null;
    }

    // DELETE PRODUCT
    public String deleteProduct(Long id) {

        repository.deleteById(id);

        return "Product Deleted Successfully";
    }
}