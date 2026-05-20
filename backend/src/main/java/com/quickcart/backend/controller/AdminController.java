package com.quickcart.backend.controller;

import com.quickcart.backend.model.*;
import com.quickcart.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@CrossOrigin("*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ========== ORDER MANAGEMENT ==========

    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        return adminService.getAllOrders();
    }

    @GetMapping("/orders/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return adminService.getOrdersByStatus(status);
    }

    @PutMapping("/order/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        return adminService.updateOrderStatus(id, status);
    }

    @PutMapping("/order/{id}/shipping")
    public String updateShippingStatus(@PathVariable Long id, @RequestParam String trackingNumber) {
        return adminService.updateShippingStatus(id, trackingNumber);
    }

    // ========== PRODUCT APPROVAL ==========

    @GetMapping("/products/pending")
    public List<Product> getPendingProducts() {
        return adminService.getPendingProducts();
    }

    @PostMapping("/product/{id}/approve")
    public String approveProduct(@PathVariable Long id) {
        return adminService.approveProduct(id);
    }

    @PostMapping("/product/{id}/reject")
    public String rejectProduct(@PathVariable Long id, @RequestParam String reason) {
        return adminService.rejectProduct(id, reason);
    }

    // ========== REFUND MANAGEMENT ==========

    @GetMapping("/refunds/requests")
    public List<Order> getRefundRequests() {
        return adminService.getRefundRequests();
    }

    @PostMapping("/refund/{id}/approve")
    public String approveRefund(@PathVariable Long id) {
        return adminService.approveRefund(id);
    }

    @PostMapping("/refund/{id}/reject")
    public String rejectRefund(@PathVariable Long id, @RequestParam String reason) {
        return adminService.rejectRefund(id, reason);
    }

    // ========== COMPLAINT MANAGEMENT ==========

    @GetMapping("/complaints")
    public List<Complaint> getAllComplaints() {
        return adminService.getAllComplaints();
    }

    @GetMapping("/complaints/{status}")
    public List<Complaint> getComplaintsByStatus(@PathVariable String status) {
        return adminService.getComplaintsByStatus(status);
    }

    @PostMapping("/complaint/{id}/handle")
    public String handleComplaint(@PathVariable Long id, @RequestParam String resolution) {
        return adminService.handleComplaint(id, resolution);
    }

    // ========== INVENTORY MANAGEMENT ==========

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return adminService.getAllProducts();
    }

    @PutMapping("/product/{id}/stock")
    public String updateProductStock(@PathVariable Long id, @RequestParam Integer quantity) {
        return adminService.updateProductStock(id, quantity);
    }

    @GetMapping("/products/low-stock")
    public List<Product> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        return adminService.getLowStockProducts(threshold);
    }

    // ========== CATEGORY MANAGEMENT ==========

    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return adminService.getAllCategories();
    }

    @PostMapping("/category/create")
    public String createCategory(@RequestBody Category category) {
        return adminService.createCategory(category);
    }

    @PutMapping("/category/{id}")
    public String updateCategory(@PathVariable Long id, @RequestBody Category category) {
        return adminService.updateCategory(id, category);
    }

    // ========== ANALYTICS ==========

    @GetMapping("/analytics/orders")
    public String getOrderAnalytics() {
        return adminService.getOrderAnalytics();
    }
}
