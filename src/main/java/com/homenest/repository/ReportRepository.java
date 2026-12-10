package com.homenest.repository;

import com.homenest.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository
        extends JpaRepository<Report, Long> {

    List<Report> findByReportedBy_Email(String email);

    List<Report> findByStatus(String status);
}