package com.quickcart.backend.controller;

import com.quickcart.backend.model.User;
import com.quickcart.backend.dto.RegistrationRequest;
import com.quickcart.backend.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserService service;

    // REGISTER USER
    @PostMapping("/register")
    public String registerUser(
            @RequestBody RegistrationRequest request
    ) {
        // Validate required fields
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return "Name is required";
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return "Email is required";
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return "Password is required";
        }
        if (request.getMobileNumber() == null || request.getMobileNumber().trim().isEmpty()) {
            return "Mobile Number is required";
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        // Default to CUSTOMER if role not specified
        String role = request.getRole();
        if (role == null || role.trim().isEmpty()) {
            role = "CUSTOMER";
        }
        user.setRole(role);

        return service.registerUser(user, request.getPassword());
    }

    // LOGIN USER
    @PostMapping("/login")
    public String loginUser(
            @RequestBody Map<String, String> loginData
    ) {

        String email =
                loginData.get("email");

        String password =
                loginData.get("password");

        return service.loginUser(
                email,
                password
        );
    }

    // LOGIN USER BY ROLE
    @PostMapping("/login/{role}")
    public String loginUserByRole(
            @PathVariable String role,
            @RequestBody Map<String, String> loginData
    ) {

        String email =
                loginData.get("email");

        String password =
                loginData.get("password");

        return service.loginUserByRole(
                email,
                password,
                role
        );
    }

    // REGISTER CUSTOMER
    @PostMapping("/register/customer")
    public String registerCustomer(
            @RequestBody RegistrationRequest request
    ) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setRole("CUSTOMER");

        return service.registerUser(user, request.getPassword());
    }

    // REGISTER VENDOR
    @PostMapping("/register/vendor")
    public String registerVendor(
            @RequestBody RegistrationRequest request
    ) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setRole("VENDOR");

        return service.registerUser(user, request.getPassword());
    }

    // REGISTER ADMIN
    @PostMapping("/register/admin")
    public String registerAdmin(
            @RequestBody RegistrationRequest request
    ) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setRole("ADMIN");

        return service.registerUser(user, request.getPassword());
    }

    // REGISTER SUPERADMIN
    @PostMapping("/register/superadmin")
    public String registerSuperadmin(
            @RequestBody RegistrationRequest request
    ) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setRole("SUPERADMIN");

        return service.registerUser(user, request.getPassword());
    }
}