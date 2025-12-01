package com.example.erp.controller;

import com.example.erp.model.User;
import com.example.erp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"})
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // Simple login: lookup by email and compare plain-text password
    // In production, replace with password hashing and JWT/session management
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            String password = payload.get("password");
            if (email == null || password == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email and password are required");
            }

            User user = userRepository.findByEmail(email);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
            }
            if (!password.equals(user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("id", user.getId());
            resp.put("name", user.getFirstName() + " " + user.getLastName());
            resp.put("email", user.getEmail());
            resp.put("role", user.getRole());
            resp.put("firstLogin", user.getFirstLogin() != null ? user.getFirstLogin() : Boolean.TRUE);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Login error: " + e.getMessage());
        }
    }

    @PostMapping("/set-password")
    public ResponseEntity<?> setPassword(@RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            String newPassword = payload.get("newPassword");
            if (email == null || newPassword == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email and newPassword are required");
            }

            User user = userRepository.findByEmail(email);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            user.setPassword(newPassword);
            user.setFirstLogin(false);
            userRepository.save(user);

            Map<String, Object> resp = new HashMap<>();
            resp.put("message", "Password updated");
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error setting password: " + e.getMessage());
        }
    }

    // Optional convenience endpoint to update only role by id (for super admin usage)
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String role = payload.get("role");
            if (role == null || role.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Role is required");
            }

            var optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            User u = optionalUser.get();
            u.setRole(role);
            userRepository.save(u);

            Map<String, Object> resp = new HashMap<>();
            resp.put("id", u.getId());
            resp.put("role", u.getRole());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating role: " + e.getMessage());
        }
    }
}


