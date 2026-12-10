package com.homenest.service;

import com.homenest.entity.HouseVisit;
import com.homenest.entity.Property;
import com.homenest.entity.User;
import com.homenest.repository.HouseVisitRepository;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class HouseVisitService {

    private final HouseVisitRepository houseVisitRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public HouseVisitService(
            HouseVisitRepository houseVisitRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.houseVisitRepository = houseVisitRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public HouseVisit createVisit(
            Long propertyId,
            HouseVisit visit,
            String email) {

        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"TENANT".equals(tenant.getRole())) {
            throw new RuntimeException(
                    "Only tenants can schedule visits");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        if (!Boolean.TRUE.equals(property.getIsAvailable())) {
            throw new RuntimeException("Property is not available");
        }

        if (visit.getVisitDate() == null
                || visit.getVisitTime() == null
                || visit.getVisitDate().isBefore(LocalDate.now())) {

            throw new RuntimeException("Invalid visit date or time");
        }

        visit.setProperty(property);
        visit.setTenant(tenant);
        visit.setStatus("PENDING");

        HouseVisit savedVisit = houseVisitRepository.save(visit);

        notificationService.createNotification(
                property.getOwner().getEmail(),
                "New house visit request for " + property.getTitle()
        );

        return savedVisit;
    }

    public List<HouseVisit> getTenantVisits(String email) {
        return houseVisitRepository.findByTenant_Email(email);
    }

    public List<HouseVisit> getOwnerVisits(String email) {
        return houseVisitRepository.findByProperty_Owner_Email(email);
    }

    public HouseVisit updateVisitStatus(
            Long visitId,
            String status,
            String email) {

        HouseVisit visit = houseVisitRepository.findById(visitId)
                .orElseThrow(() ->
                        new RuntimeException("Visit not found"));

        if (!visit.getProperty().getOwner()
                .getEmail().equals(email)) {

            throw new RuntimeException(
                    "You cannot manage this visit");
        }

        if (!"PENDING".equals(visit.getStatus())) {
            throw new RuntimeException(
                    "Visit has already been processed");
        }

        if (!"APPROVED".equals(status)
                && !"REJECTED".equals(status)) {

            throw new RuntimeException("Invalid visit status");
        }

        visit.setStatus(status);

        HouseVisit savedVisit = houseVisitRepository.save(visit);

        notificationService.createNotification(
                visit.getTenant().getEmail(),
                "Your house visit for "
                        + visit.getProperty().getTitle()
                        + " has been "
                        + status.toLowerCase()
        );

        return savedVisit;
    }
}