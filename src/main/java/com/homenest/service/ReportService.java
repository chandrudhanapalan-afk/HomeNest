package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.Report;
import com.homenest.entity.User;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.ReportRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReportService(
            ReportRepository reportRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.reportRepository = reportRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Report createReport(
            Long propertyId, String reason, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (reason == null || reason.isBlank()) {
            throw new RuntimeException(
                    "Report reason is required");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        Report report = new Report();
        report.setReportedBy(user);
        report.setProperty(property);
        report.setReason(reason);
        report.setStatus("PENDING");

        Report savedReport = reportRepository.save(report);

        List<User> admins = userRepository.findAll()
                .stream()
                .filter(admin -> "ADMIN".equals(admin.getRole()))
                .toList();

        for (User admin : admins) {
            notificationService.createNotification(
                    admin.getEmail(),
                    "A new report has been submitted for property: "
                            + property.getTitle()
            );
        }

        return savedReport;
    }

    public List<Report> getMyReports(String email) {
        return reportRepository.findByReportedBy_Email(email);
    }

    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    public Report updateReportStatus(
            Long reportId, String status) {

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() ->
                        new RuntimeException("Report not found"));

        if (!"RESOLVED".equals(status)
                && !"REJECTED".equals(status)) {
            throw new RuntimeException(
                    "Invalid report status");
        }

        report.setStatus(status);

        return reportRepository.save(report);
    }
}