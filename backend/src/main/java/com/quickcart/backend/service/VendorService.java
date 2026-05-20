package com.quickcart.backend.service;

import com.quickcart.backend.model.Order;
import com.quickcart.backend.model.Product;
import com.quickcart.backend.repository.OrderRepository;
import com.quickcart.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VendorService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    // ========== PRODUCT MANAGEMENT ==========

    // Get all products of vendor
    public List<Product> getVendorProducts(Long vendorId) {
        return productRepository.findByVendorId(vendorId);
    }

    // Add new product
    public String addProduct(Product product, Long vendorId) {
        product.setVendorId(vendorId);
        product.setStatus("PENDING_APPROVAL");
        productRepository.save(product);
        return "Product added successfully, awaiting admin approval";
    }

    // Edit product
    public String editProduct(Long productId, Product updatedProduct, Long vendorId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && product.getVendorId().equals(vendorId)) {
            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setStock(updatedProduct.getStock());
            product.setCategory(updatedProduct.getCategory());
            productRepository.save(product);
            return "Product updated successfully";
        }
        return "Product not found or unauthorized";
    }

    // Delete product
    public String deleteProduct(Long productId, Long vendorId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && product.getVendorId().equals(vendorId)) {
            productRepository.delete(product);
            return "Product deleted successfully";
        }
        return "Product not found or unauthorized";
    }

    // ========== INVENTORY MANAGEMENT ==========

    // Update product stock
    public String updateStock(Long productId, Integer quantity, Long vendorId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && product.getVendorId().equals(vendorId)) {
            product.setStock(quantity);
            productRepository.save(product);
            return "Stock updated successfully";
        }
        return "Product not found or unauthorized";
    }

    // Get products with low stock
    public List<Product> getLowStockProducts(Long vendorId, Integer threshold) {
        return productRepository.findByVendorId(vendorId).stream()
                .filter(p -> p.getStock() < threshold)
                .toList();
    }

    // ========== ORDER MANAGEMENT ==========

    // Get all orders for vendor's products
    public List<Order> getVendorOrders(Long vendorId) {
        // Get all products of vendor
        List<Product> vendorProducts = productRepository.findByVendorId(vendorId);
        List<Long> productIds = vendorProducts.stream()
                .map(Product::getId)
                .toList();

        // Get orders for these products
        return orderRepository.findAll().stream()
                .filter(o -> productIds.contains(o.getProductId()))
                .toList();
    }

    // Update order shipping status
    public String updateShippingStatus(Long orderId, String trackingNumber, Long vendorId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            // Verify vendor owns this order's product
            Product product = productRepository.findById(order.getProductId()).orElse(null);
            if (product != null && product.getVendorId().equals(vendorId)) {
                order.setTrackingNumber(trackingNumber);
                order.setStatus("SHIPPED");
                orderRepository.save(order);
                return "Shipping status updated";
            }
        }
        return "Order not found or unauthorized";
    }

    // ========== SALES REPORTS ==========

    // Get sales report for vendor
    public String getSalesReport(Long vendorId) {
        List<Order> vendorOrders = getVendorOrders(vendorId);
        long totalOrders = vendorOrders.size();
        double totalRevenue = vendorOrders.stream()
                .filter(o -> o.getStatus().equals("DELIVERED"))
                .mapToDouble(Order::getTotalPrice)
                .sum();

        long completedOrders = vendorOrders.stream()
                .filter(o -> o.getStatus().equals("DELIVERED"))
                .count();

        return "Total Orders: " + totalOrders + ", Completed: " + completedOrders +
                ", Total Revenue: $" + totalRevenue;
    }

    // Get revenue by product
    public String getRevenueByProduct(Long vendorId, Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && product.getVendorId().equals(vendorId)) {
            List<Order> orders = orderRepository.findByProductId(productId).stream()
                    .filter(o -> o.getStatus().equals("DELIVERED"))
                    .toList();

            double revenue = orders.stream()
                    .mapToDouble(Order::getTotalPrice)
                    .sum();

            return "Product: " + product.getName() + ", Orders: " + orders.size() +
                    ", Revenue: $" + revenue;
        }
        return "Product not found or unauthorized";
    }

    // ========== REVIEWS & RATINGS ==========

    // Get product reviews
    public String getProductReviews(Long productId, Long vendorId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null && product.getVendorId().equals(vendorId)) {
            return "Rating: " + product.getRating() + "/5, Reviews: " + product.getReviews();
        }
        return "Product not found";
    }

    // Respond to review
    public String respondToReview(Long productId, String response) {
        // TODO: Implement review response functionality
        return "Response added to review";
    }

    // ========== VENDOR DASHBOARD ==========

    // Get dashboard summary
    public String getDashboardSummary(Long vendorId) {
        List<Product> products = productRepository.findByVendorId(vendorId);
        List<Order> orders = getVendorOrders(vendorId);

        long activeProducts = products.stream()
                .filter(p -> p.getStatus().equals("APPROVED"))
                .count();

        long pendingProducts = products.stream()
                .filter(p -> p.getStatus().equals("PENDING_APPROVAL"))
                .count();

        long pendingOrders = orders.stream()
                .filter(o -> o.getStatus().equals("PENDING"))
                .count();

        return "Active Products: " + activeProducts + ", Pending Products: " +
                pendingProducts + ", Pending Orders: " + pendingOrders;
    }
}
