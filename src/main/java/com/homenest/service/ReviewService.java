package com.homenest.service;

import com.homenest.entity.Property;
import com.homenest.entity.Review;
import com.homenest.entity.User;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.ReviewRepository;
import com.homenest.repository.RentalRequestRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final RentalRequestRepository rentalRequestRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository,
            RentalRequestRepository rentalRequestRepository) {

        this.reviewRepository = reviewRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.rentalRequestRepository = rentalRequestRepository;
    }

    public Review addReview(
            Long propertyId, Review review, String email) {

        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"TENANT".equals(tenant.getRole())) {
            throw new RuntimeException(
                    "Only tenants can add reviews");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        if (review.getRating() == null
                || review.getRating() < 1
                || review.getRating() > 5) {
            throw new RuntimeException(
                    "Rating must be between 1 and 5");
        }

        boolean hasAcceptedRequest =
                rentalRequestRepository.findByTenant_Email(email)
                        .stream()
                        .anyMatch(request ->
                                request.getProperty().getPropertyId()
                                        .equals(propertyId)
                                        && "ACCEPTED".equals(request.getStatus()));

        if (!hasAcceptedRequest) {
            throw new RuntimeException(
                    "Only tenants with an accepted rental request can review");
        }

        if (reviewRepository
                .findByTenant_EmailAndProperty_PropertyId(
                        email, propertyId).isPresent()) {
            throw new RuntimeException(
                    "You have already reviewed this property");
        }

        review.setTenant(tenant);
        review.setProperty(property);

        return reviewRepository.save(review);
    }

    public List<Review> getPropertyReviews(Long propertyId) {

        if (!propertyRepository.existsById(propertyId)) {
            throw new RuntimeException("Property not found");
        }

        return reviewRepository
                .findByProperty_PropertyId(propertyId);
    }
}