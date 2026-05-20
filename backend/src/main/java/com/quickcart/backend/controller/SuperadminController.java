package com.quickcart.backend.controller;

import com.quickcart.backend.model.User;
import com.quickcart.backend.service.SuperadminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/superadmin")
@CrossOrigin("*")
public class SuperadminController {

    @Autowired
    private SuperadminService superadminService;

    // ========== USER MANAGEMENT ==========

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return superadminService.getAllUsers();
    }

    @GetMapping("/users/{role}")
    public List<User> getUsersByRole(@PathVariable String role) {
        return superadminService.getUsersByRole(role);
    }

    @GetMapping("/user/{id}")
    public User getUserById(@PathVariable Long id) {
        return superadminService.getUserById(id);
    }

    @DeleteMapping("/user/{id}")
    public String deleteUser(@PathVariable Long id) {
        return superadminService.deleteUser(id);
    }

    // ========== ADMIN MANAGEMENT ==========

    @GetMapping("/admins")
    public List<User> getAllAdmins() {
        return superadminService.getAllAdmins();
    }

    @PostMapping("/admin/create")
    public String createAdmin(@RequestBody User admin) {
        return superadminService.createAdmin(admin);
    }

    @PostMapping("/admin/remove/{id}")
    public String removeAdmin(@PathVariable Long id) {
        return superadminService.removeAdmin(id);
    }

    // ========== VENDOR APPROVAL ==========

    @GetMapping("/vendors")
    public List<User> getAllVendors() {
        return superadminService.getAllVendors();
    }

    @PostMapping("/vendor/approve/{id}")
    public String approveVendor(@PathVariable Long id) {
        return superadminService.approveVendor(id);
    }

    @PostMapping("/vendor/reject/{id}")
    public String rejectVendor(@PathVariable Long id) {
        return superadminService.rejectVendor(id);
    }

    // ========== ANALYTICS & REPORTS ==========

    @GetMapping("/stats")
    public String getPlatformStats() {
        return superadminService.getPlatformStats();
    }

    @GetMapping("/analytics/report")
    public String generateAnalyticsReport() {
        return superadminService.generateAnalyticsReport();
    }

    // ========== COMMISSION MANAGEMENT ==========

    @PostMapping("/commission/set")
    public String setCommission(@RequestParam Long categoryId, @RequestParam Double commission) {
        return superadminService.setCommission(categoryId, commission);
    }

    @GetMapping("/commission/details")
    public String getCommissionDetails() {
        return superadminService.getCommissionDetails();
    }

    // ========== DISPUTE HANDLING ==========

    @GetMapping("/disputes")
    public String getAllDisputes() {
        return superadminService.getAllDisputes();
    }

    @PostMapping("/dispute/resolve/{id}")
    public String resolveDispute(@PathVariable Long id, @RequestParam String resolution) {
        return superadminService.resolveDispute(id, resolution);
    }
}
