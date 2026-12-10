package com.homenest.controller;

import com.homenest.entity.HouseVisit;
import com.homenest.service.HouseVisitService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class HouseVisitController {

    private final HouseVisitService houseVisitService;

    public HouseVisitController(
            HouseVisitService houseVisitService) {
        this.houseVisitService = houseVisitService;
    }

    @PostMapping("/api/tenant/properties/{propertyId}/visits")
    public ResponseEntity<HouseVisit> createVisit(
            @PathVariable Long propertyId,
            @RequestBody HouseVisit visit,
            Authentication authentication) {

        return ResponseEntity.ok(
                houseVisitService.createVisit(
                        propertyId,
                        visit,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/tenant/visits")
    public ResponseEntity<List<HouseVisit>> getTenantVisits(
            Authentication authentication) {

        return ResponseEntity.ok(
                houseVisitService.getTenantVisits(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/owner/visits")
    public ResponseEntity<List<HouseVisit>> getOwnerVisits(
            Authentication authentication) {

        return ResponseEntity.ok(
                houseVisitService.getOwnerVisits(
                        authentication.getName()
                )
        );
    }

    @PutMapping("/api/owner/visits/{visitId}/status")
    public ResponseEntity<HouseVisit> updateVisitStatus(
            @PathVariable Long visitId,
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        return ResponseEntity.ok(
                houseVisitService.updateVisitStatus(
                        visitId,
                        body.get("status"),
                        authentication.getName()
                )
        );
    }
}