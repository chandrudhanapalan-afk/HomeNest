package com.homenest.controller;

import com.homenest.entity.Property;
import com.homenest.service.PropertyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owner/properties")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    public ResponseEntity<Property> createProperty(
            @RequestBody Property property,
            Authentication authentication) {

        return ResponseEntity.ok(
                propertyService.saveProperty(
                        property, authentication.getName())
        );
    }

    @GetMapping
    public ResponseEntity<List<Property>> getAllProperties(
            Authentication authentication) {

        return ResponseEntity.ok(
                propertyService.getAllProperties(
                        authentication.getName())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Property> getPropertyById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                propertyService.getPropertyById(
                        id, authentication.getName())
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(
            @PathVariable Long id,
            @RequestBody Property property,
            Authentication authentication) {

        return ResponseEntity.ok(
                propertyService.updateProperty(
                        id, property, authentication.getName())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProperty(
            @PathVariable Long id,
            Authentication authentication) {

        propertyService.deleteProperty(
                id, authentication.getName());

        return ResponseEntity.ok("Property deleted successfully");
    }
}