package com.homenest.controller;

import com.homenest.entity.PropertyImage;
import com.homenest.service.PropertyImageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner/properties")
public class PropertyImageController {

    private final PropertyImageService propertyImageService;

    public PropertyImageController(
            PropertyImageService propertyImageService) {
        this.propertyImageService = propertyImageService;
    }

    @PostMapping("/{propertyId}/images")
    public ResponseEntity<PropertyImage> addImage(
            @PathVariable Long propertyId,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        PropertyImage image = propertyImageService.addImage(
                propertyId,
                request.get("imageUrl"),
                authentication.getName()
        );

        return ResponseEntity.ok(image);
    }

    @GetMapping("/{propertyId}/images")
    public ResponseEntity<List<PropertyImage>> getPropertyImages(
            @PathVariable Long propertyId,
            Authentication authentication) {

        return ResponseEntity.ok(
                propertyImageService.getPropertyImages(
                        propertyId,
                        authentication.getName()
                )
        );
    }
}