package com.quickcart.backend.service;

import com.quickcart.backend.model.*;
import com.quickcart.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // ========== ORDER MANAGEMENT ==========

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get orders by status
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }

    // Update order status
    public String updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(newStatus);
            orderRepository.save(order);
            return "Order status updated to: " + newStatus;
        }
        return "Order not found";
    }

    // Update shipping status
    public String updateShippingStatus(Long orderId, String trackingNumber) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setTrackingNumber(trackingNumber);
            order.setStatus("SHIPPED");
            orderRepository.save(order);
            return "Shipping information updated";
        }
        return "Order not found";
    }

    // ========== PRODUCT APPROVAL ==========

    // Get pending products
    public List<Product> getPendingProducts() {
        return productRepository.findByStatus("PENDING_APPROVAL");
    }

    // Approve product
    public String approveProduct(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStatus("APPROVED");
            productRepository.save(product);
            return "Product approved successfully";
        }
        return "Product not found";
    }

    // Reject product
    public String rejectProduct(Long productId, String reason) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStatus("REJECTED");
            productRepository.save(product);
            return "Product rejected: " + reason;
        }
        return "Product not found";
    }

    // ========== REFUND & RETURN MANAGEMENT ==========

    // Get refund requests
    public List<Order> getRefundRequests() {
        return orderRepository.findByRefundStatus("REQUESTED");
    }

    // Approve refund
    public String approveRefund(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setRefundStatus("APPROVED");
            order.setStatus("REFUNDED");
            orderRepository.save(order);
            return "Refund approved";
        }
        return "Order not found";
    }

    // Reject refund
    public String rejectRefund(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setRefundStatus("REJECTED");
            orderRepository.save(order);
            return "Refund rejected: " + reason;
        }
        return "Order not found";
    }

    // ========== COMPLAINT MANAGEMENT ==========

    // Get all complaints
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Get complaints by status
    public List<Complaint> getComplaintsByStatus(String status) {
        return complaintRepository.findByStatus(status);
    }

    // Handle complaint
    public String handleComplaint(Long complaintId, String resolution) {
        Complaint complaint = complaintRepository.findById(complaintId).orElse(null);
        if (complaint != null) {
            complaint.setStatus("RESOLVED");
            complaint.setResolution(resolution);
            complaintRepository.save(complaint);
            return "Complaint resolved";
        }
        return "Complaint not found";
    }

    // ========== INVENTORY MANAGEMENT ==========

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Update product stock
    public String updateProductStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStock(quantity);
            productRepository.save(product);
            return "Product stock updated";
        }
        return "Product not found";
    }

    // Get low stock products
    public List<Product> getLowStockProducts(Integer threshold) {
        return productRepository.findAll().stream()
                .filter(p -> p.getStock() < threshold)
                .toList();
    }

    // ========== CATEGORY MANAGEMENT ==========

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Create category
    public String createCategory(Category category) {
        categoryRepository.save(category);
        return "Category created successfully";
    }

    // Update category
    public String updateCategory(Long categoryId, Category category) {
        Category existing = categoryRepository.findById(categoryId).orElse(null);
        if (existing != null) {
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());
            existing.setCommission(category.getCommission());
            categoryRepository.save(existing);
            return "Category updated";
        }
        return "Category not found";
    }

    // ========== ANALYTICS ==========

    // Get order analytics
    public String getOrderAnalytics() {
        long totalOrders = orderRepository.count();
        long completedOrders = orderRepository.findByStatus("DELIVERED").size();
        long pendingOrders = orderRepository.findByStatus("PENDING").size();
        long refundedOrders = orderRepository.findByStatus("REFUNDED").size();

        return "Total Orders: " + totalOrders + ", Completed: " + completedOrders +
                ", Pending: " + pendingOrders + ", Refunded: " + refundedOrders;
    }
}
