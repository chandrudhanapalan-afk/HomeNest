package com.homenest.controller;

import com.homenest.entity.Property;
import com.homenest.repository.PropertyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant/properties")
public class TenantPropertyController {

    private final PropertyRepository propertyRepository;

    public TenantPropertyController(
            PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @GetMapping
    public ResponseEntity<List<Property>> getAvailableProperties() {
        return ResponseEntity.ok(
                propertyRepository.findByIsAvailableTrue()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<Property>> searchByCity(
            @RequestParam String city) {

        return ResponseEntity.ok(
                propertyRepository
                        .findByCityContainingIgnoreCaseAndIsAvailableTrue(city)
        );
    }
}