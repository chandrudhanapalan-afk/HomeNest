package com.homenest.controller;

import com.homenest.entity.Report;
import com.homenest.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/api/reports/properties/{propertyId}")
    public ResponseEntity<Report> createReport(
            @PathVariable Long propertyId,
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        return ResponseEntity.ok(
                reportService.createReport(
                        propertyId,
                        body.get("reason"),
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/reports/my-reports")
    public ResponseEntity<List<Report>> getMyReports(
            Authentication authentication) {

        return ResponseEntity.ok(
                reportService.getMyReports(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/admin/reports")
    public ResponseEntity<List<Report>> getAllReports() {
        return ResponseEntity.ok(
                reportService.getAllReports()
        );
    }

    @PutMapping("/api/admin/reports/{reportId}/status")
    public ResponseEntity<Report> updateReportStatus(
            @PathVariable Long reportId,
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(
                reportService.updateReportStatus(
                        reportId,
                        body.get("status")
                )
        );
    }
}