package com.quickcart.backend.controller;

import com.quickcart.backend.model.Order;
import com.quickcart.backend.model.Product;
import com.quickcart.backend.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendor")
@CrossOrigin("*")
public class VendorController {

    @Autowired
    private VendorService vendorService;

    // ========== PRODUCT MANAGEMENT ==========

    @GetMapping("/products/{vendorId}")
    public List<Product> getVendorProducts(@PathVariable Long vendorId) {
        return vendorService.getVendorProducts(vendorId);
    }

    @PostMapping("/product/add")
    public String addProduct(@RequestBody Product product, @RequestParam Long vendorId) {
        return vendorService.addProduct(product, vendorId);
    }

    @PutMapping("/product/{id}")
    public String editProduct(@PathVariable Long id, @RequestBody Product product, @RequestParam Long vendorId) {
        return vendorService.editProduct(id, product, vendorId);
    }

    @DeleteMapping("/product/{id}")
    public String deleteProduct(@PathVariable Long id, @RequestParam Long vendorId) {
        return vendorService.deleteProduct(id, vendorId);
    }

    // ========== INVENTORY MANAGEMENT ==========

    @PutMapping("/product/{id}/stock")
    public String updateStock(@PathVariable Long id, @RequestParam Integer quantity, @RequestParam Long vendorId) {
        return vendorService.updateStock(id, quantity, vendorId);
    }

    @GetMapping("/products/{vendorId}/low-stock")
    public List<Product> getLowStockProducts(@PathVariable Long vendorId, @RequestParam(defaultValue = "5") Integer threshold) {
        return vendorService.getLowStockProducts(vendorId, threshold);
    }

    // ========== ORDER MANAGEMENT ==========

    @GetMapping("/orders/{vendorId}")
    public List<Order> getVendorOrders(@PathVariable Long vendorId) {
        return vendorService.getVendorOrders(vendorId);
    }

    @PutMapping("/order/{id}/ship")
    public String updateShippingStatus(@PathVariable Long id, @RequestParam String trackingNumber, @RequestParam Long vendorId) {
        return vendorService.updateShippingStatus(id, trackingNumber, vendorId);
    }

    // ========== SALES REPORTS ==========

    @GetMapping("/sales-report/{vendorId}")
    public String getSalesReport(@PathVariable Long vendorId) {
        return vendorService.getSalesReport(vendorId);
    }

    @GetMapping("/revenue/{vendorId}/{productId}")
    public String getRevenueByProduct(@PathVariable Long vendorId, @PathVariable Long productId) {
        return vendorService.getRevenueByProduct(vendorId, productId);
    }

    // ========== REVIEWS & RATINGS ==========

    @GetMapping("/reviews/{productId}/{vendorId}")
    public String getProductReviews(@PathVariable Long productId, @PathVariable Long vendorId) {
        return vendorService.getProductReviews(productId, vendorId);
    }

    @PostMapping("/review/{productId}/respond")
    public String respondToReview(@PathVariable Long productId, @RequestParam String response) {
        return vendorService.respondToReview(productId, response);
    }

    // ========== DASHBOARD ==========

    @GetMapping("/dashboard/{vendorId}")
    public String getDashboardSummary(@PathVariable Long vendorId) {
        return vendorService.getDashboardSummary(vendorId);
    }
}
