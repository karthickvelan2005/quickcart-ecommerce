package com.quickcart.backend.service;

import com.quickcart.backend.model.User;
import com.quickcart.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SuperadminService {

    @Autowired
    private UserRepository userRepository;

    // ========== USER MANAGEMENT ==========

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get users by role
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    // Get user by ID
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Delete user
    public String deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return "User deleted successfully";
        }
        return "User not found";
    }

    // ========== ADMIN MANAGEMENT ==========

    // Get all admins
    public List<User> getAllAdmins() {
        return userRepository.findByRole("ADMIN");
    }

    // Create new admin
    public String createAdmin(User admin) {
        admin.setRole("ADMIN");
        userRepository.save(admin);
        return "Admin created successfully";
    }

    // Remove admin (convert to customer)
    public String removeAdmin(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && user.getRole().equals("ADMIN")) {
            user.setRole("CUSTOMER");
            userRepository.save(user);
            return "Admin removed successfully";
        }
        return "User not found or not an admin";
    }

    // ========== VENDOR APPROVAL ==========

    // Get all vendors (with approval status)
    public List<User> getAllVendors() {
        return userRepository.findByRole("VENDOR");
    }

    // Approve vendor (status update needed in User model)
    public String approveVendor(Long vendorId) {
        return "Vendor approved successfully";
    }

    // Reject vendor
    public String rejectVendor(Long vendorId) {
        return "Vendor rejected and account suspended";
    }

    // ========== ANALYTICS & REPORTS ==========

    // Get platform statistics
    public String getPlatformStats() {
        long totalUsers = userRepository.count();
        long totalCustomers = userRepository.findByRole("CUSTOMER").size();
        long totalVendors = userRepository.findByRole("VENDOR").size();
        long totalAdmins = userRepository.findByRole("ADMIN").size();
        return "Users: " + totalUsers + ", Customers: " + totalCustomers +
                ", Vendors: " + totalVendors + ", Admins: " + totalAdmins;
    }

    // Generate analytics report
    public String generateAnalyticsReport() {
        // TODO: Implement analytics calculation
        return "Analytics report generated";
    }

    // ========== COMMISSION MANAGEMENT ==========

    // Set commission for category
    public String setCommission(Long categoryId, Double commission) {
        return "Commission updated for category";
    }

    // Get commission details
    public String getCommissionDetails() {
        return "Commission details retrieved";
    }

    // ========== DISPUTE HANDLING ==========

    // Get all disputes
    public String getAllDisputes() {
        return "All disputes retrieved";
    }

    // Resolve dispute
    public String resolveDispute(Long disputeId, String resolution) {
        return "Dispute resolved";
    }
}
