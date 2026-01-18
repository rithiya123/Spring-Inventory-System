package com.auth.controller;

import com.auth.entity.User;
import com.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String token) {
        String jwt = token.substring(7);
        // You would extract user info from JWT or from SecurityContext
        return ResponseEntity.ok("Current user endpoint");
    }

    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdminUser() {
        User admin = userService.createAdminUser();
        return ResponseEntity.ok("Admin user created: " + admin.getUsername());
    }
}