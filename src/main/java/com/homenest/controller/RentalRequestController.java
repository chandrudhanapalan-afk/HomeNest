package com.homenest.controller;

import com.homenest.entity.RentalRequest;
import com.homenest.service.RentalRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    public RentalRequestController(
            RentalRequestService rentalRequestService) {
        this.rentalRequestService = rentalRequestService;
    }

    @PostMapping("/api/tenant/properties/{propertyId}/requests")
    public ResponseEntity<RentalRequest> createRequest(
            @PathVariable Long propertyId,
            @RequestBody RentalRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                rentalRequestService.createRequest(
                        propertyId,
                        request,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/tenant/requests")
    public ResponseEntity<List<RentalRequest>> getTenantRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                rentalRequestService.getTenantRequests(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/owner/requests")
    public ResponseEntity<List<RentalRequest>> getOwnerRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                rentalRequestService.getOwnerRequests(
                        authentication.getName()
                )
        );
    }

    @PutMapping("/api/owner/requests/{requestId}/status")
    public ResponseEntity<RentalRequest> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        return ResponseEntity.ok(
                rentalRequestService.updateRequestStatus(
                        requestId,
                        body.get("status"),
                        authentication.getName()
                )
        );
    }
}