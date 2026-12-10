package com.homenest.controller;

import com.homenest.entity.User;
import com.homenest.entity.Property;
import com.homenest.repository.UserRepository;
import com.homenest.repository.PropertyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;

    public AdminController(
            UserRepository userRepository,
            PropertyRepository propertyRepository) {
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/properties")
    public ResponseEntity<List<Property>> getAllProperties() {
        return ResponseEntity.ok(propertyRepository.findAll());
    }

    @PutMapping("/users/{userId}/status")
    public ResponseEntity<User> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam Boolean isActive) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setIsActive(isActive);

        return ResponseEntity.ok(userRepository.save(user));
    }

    @DeleteMapping("/properties/{propertyId}")
    public ResponseEntity<String> deleteProperty(
            @PathVariable Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        propertyRepository.delete(property);

        return ResponseEntity.ok(
                "Property deleted successfully");
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Long>> getDashboard() {

        long totalUsers = userRepository.count();
        long totalProperties = propertyRepository.count();

        return ResponseEntity.ok(
                Map.of(
                        "totalUsers", totalUsers,
                        "totalProperties", totalProperties
                )
        );
    }
}