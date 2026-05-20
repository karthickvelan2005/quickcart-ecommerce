package com.quickcart.backend.service;

import com.quickcart.backend.config.JwtUtil;
import com.quickcart.backend.model.*;
import com.quickcart.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private CustomerPasswordRepository customerPasswordRepository;

    @Autowired
    private VendorPasswordRepository vendorPasswordRepository;

    @Autowired
    private AdminPasswordRepository adminPasswordRepository;

    @Autowired
    private SuperadminPasswordRepository superadminPasswordRepository;

    // REGISTER USER
    public String registerUser(User user, String plainPassword) {

        // VALIDATE INPUT
        if (user == null) {
            return "User data is required";
        }
        if (plainPassword == null || plainPassword.isEmpty()) {
            return "Password is required";
        }
        if (user.getName() == null || user.getName().isEmpty()) {
            return "Name is required";
        }
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return "Email is required";
        }
        if (user.getMobileNumber() == null || user.getMobileNumber().isEmpty()) {
            return "Mobile Number is required";
        }

        // VALIDATE ROLE
        String role = user.getRole();
        if (role == null || (!role.equals("CUSTOMER") && 
                !role.equals("VENDOR") && 
                !role.equals("ADMIN") && 
                !role.equals("SUPERADMIN"))) {
            return "Invalid Role. Allowed: CUSTOMER, VENDOR, ADMIN, SUPERADMIN";
        }

        // CHECK EXISTING EMAIL
        User existingUser = repository.findByEmail(user.getEmail());

        if (existingUser != null) {
            return "Email Already Exists";
        }

        // EMAIL VALIDATION
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@gmail\\.com$")) {
            return "Email must contain @gmail.com";
        }

        // MOBILE VALIDATION
        if (!user.getMobileNumber().matches("^[0-9]{10}$")) {
            return "Mobile number must be exactly 10 digits";
        }

        // PASSWORD VALIDATION
        if (!plainPassword.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&]).{8,}$")) {
            return "Password must contain uppercase, lowercase, number, special character and minimum 8 characters";
        }

        // SAVE USER (WITHOUT PASSWORD)
        User savedUser = repository.save(user);

        // HASH PASSWORD AND SAVE TO APPROPRIATE TABLE
        String hashedPassword = passwordService.hashPassword(plainPassword);

        try {
            switch (role) {
                case "CUSTOMER":
                    CustomerPassword customerPassword = new CustomerPassword(savedUser.getId(), hashedPassword);
                    customerPasswordRepository.save(customerPassword);
                    break;
                case "VENDOR":
                    VendorPassword vendorPassword = new VendorPassword(savedUser.getId(), hashedPassword);
                    vendorPasswordRepository.save(vendorPassword);
                    break;
                case "ADMIN":
                    AdminPassword adminPassword = new AdminPassword(savedUser.getId(), hashedPassword);
                    adminPasswordRepository.save(adminPassword);
                    break;
                case "SUPERADMIN":
                    SuperadminPassword superadminPassword = new SuperadminPassword(savedUser.getId(), hashedPassword);
                    superadminPasswordRepository.save(superadminPassword);
                    break;
            }
        } catch (Exception e) {
            // If password saving fails, delete the user
            repository.deleteById(savedUser.getId());
            return "Error saving password. Registration failed.";
        }

        return "User Registered Successfully";
    }

    // LOGIN USER
    public String loginUser(String email, String plainPassword) {

        User existingUser = repository.findByEmail(email);

        if (existingUser == null) {
            return "Invalid Email or Password";
        }

        String role = existingUser.getRole();
        boolean passwordValid = false;

        // RETRIEVE HASHED PASSWORD FROM APPROPRIATE TABLE AND VERIFY
        try {
            switch (role) {
                case "CUSTOMER":
                    var customerPwd = customerPasswordRepository.findByUserId(existingUser.getId());
                    if (customerPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, customerPwd.get().getHashedPassword());
                    }
                    break;
                case "VENDOR":
                    var vendorPwd = vendorPasswordRepository.findByUserId(existingUser.getId());
                    if (vendorPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, vendorPwd.get().getHashedPassword());
                    }
                    break;
                case "ADMIN":
                    var adminPwd = adminPasswordRepository.findByUserId(existingUser.getId());
                    if (adminPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, adminPwd.get().getHashedPassword());
                    }
                    break;
                case "SUPERADMIN":
                    var superadminPwd = superadminPasswordRepository.findByUserId(existingUser.getId());
                    if (superadminPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, superadminPwd.get().getHashedPassword());
                    }
                    break;
            }
        } catch (Exception e) {
            return "Error verifying password";
        }

        if (passwordValid) {
            // GENERATE JWT TOKEN WITH ROLE
            return jwtUtil.generateTokenWithRole(email, role);
        }

        return "Invalid Email or Password";
    }

    // LOGIN USER BY ROLE
    public String loginUserByRole(String email, String plainPassword, String role) {

        User existingUser = repository.findByEmail(email);

        if (existingUser == null || !existingUser.getRole().equals(role)) {
            return "Invalid Email, Password, or Role";
        }

        boolean passwordValid = false;

        // RETRIEVE HASHED PASSWORD FROM APPROPRIATE TABLE AND VERIFY
        try {
            switch (role) {
                case "CUSTOMER":
                    var customerPwd = customerPasswordRepository.findByUserId(existingUser.getId());
                    if (customerPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, customerPwd.get().getHashedPassword());
                    }
                    break;
                case "VENDOR":
                    var vendorPwd = vendorPasswordRepository.findByUserId(existingUser.getId());
                    if (vendorPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, vendorPwd.get().getHashedPassword());
                    }
                    break;
                case "ADMIN":
                    var adminPwd = adminPasswordRepository.findByUserId(existingUser.getId());
                    if (adminPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, adminPwd.get().getHashedPassword());
                    }
                    break;
                case "SUPERADMIN":
                    var superadminPwd = superadminPasswordRepository.findByUserId(existingUser.getId());
                    if (superadminPwd.isPresent()) {
                        passwordValid = passwordService.verifyPassword(plainPassword, superadminPwd.get().getHashedPassword());
                    }
                    break;
            }
        } catch (Exception e) {
            return "Error verifying password";
        }

        if (passwordValid) {
            // GENERATE JWT TOKEN WITH ROLE
            return jwtUtil.generateTokenWithRole(email, role);
        }

        return "Invalid Email, Password, or Role";
    }

    // GET USER BY EMAIL
    public User getUserByEmail(String email) {
        return repository.findByEmail(email);
    }
}