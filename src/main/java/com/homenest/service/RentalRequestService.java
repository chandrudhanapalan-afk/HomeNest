package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.RentalRequest;
import com.homenest.entity.User;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.RentalRequestRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RentalRequestService {

    private final RentalRequestRepository rentalRequestRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public RentalRequestService(
            RentalRequestRepository rentalRequestRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.rentalRequestRepository = rentalRequestRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public RentalRequest createRequest(
            Long propertyId,
            RentalRequest request,
            String email) {

        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"TENANT".equals(tenant.getRole())) {
            throw new RuntimeException(
                    "Only tenants can request properties");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        if (!Boolean.TRUE.equals(property.getIsAvailable())) {
            throw new RuntimeException("Property is not available");
        }

        if (request.getRequestedStartDate() == null
                || request.getRequestedEndDate() == null
                || !request.getRequestedEndDate()
                .isAfter(request.getRequestedStartDate())
                || request.getRequestedStartDate()
                .isBefore(LocalDate.now())) {

            throw new RuntimeException("Invalid rental dates");
        }

        request.setProperty(property);
        request.setTenant(tenant);
        request.setStatus("PENDING");

        RentalRequest savedRequest =
                rentalRequestRepository.save(request);

        notificationService.createNotification(
                property.getOwner().getEmail(),
                "You received a new rental request for "
                        + property.getTitle()
        );

        return savedRequest;
    }

    public List<RentalRequest> getTenantRequests(String email) {
        return rentalRequestRepository.findByTenant_Email(email);
    }

    public List<RentalRequest> getOwnerRequests(String email) {
        return rentalRequestRepository
                .findByProperty_Owner_Email(email);
    }

    @Transactional
    public RentalRequest updateRequestStatus(
            Long requestId,
            String status,
            String email) {

        RentalRequest request = rentalRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        Property property = request.getProperty();

        if (!property.getOwner().getEmail().equals(email)) {
            throw new RuntimeException(
                    "You cannot manage this request");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException(
                    "Request has already been processed");
        }

        if ("ACCEPTED".equals(status)) {

            if (!Boolean.TRUE.equals(property.getIsAvailable())) {
                throw new RuntimeException(
                        "Property is not available");
            }

            property.setIsAvailable(false);
            propertyRepository.save(property);

        } else if (!"REJECTED".equals(status)) {

            throw new RuntimeException("Invalid request status");
        }

        request.setStatus(status);

        RentalRequest savedRequest =
                rentalRequestRepository.save(request);

        notificationService.createNotification(
                request.getTenant().getEmail(),
                "Your rental request for "
                        + property.getTitle()
                        + " has been "
                        + status.toLowerCase()
        );

        return savedRequest;
    }
}