package com.homenest.controller;

import com.homenest.entity.Review;
import com.homenest.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/tenant/properties/{propertyId}/reviews")
    public ResponseEntity<Review> addReview(
            @PathVariable Long propertyId,
            @RequestBody Review review,
            Authentication authentication) {

        return ResponseEntity.ok(
                reviewService.addReview(
                        propertyId,
                        review,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/api/properties/{propertyId}/reviews")
    public ResponseEntity<List<Review>> getPropertyReviews(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reviewService.getPropertyReviews(propertyId)
        );
    }
}