package com.homenest.repository;

import com.homenest.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review> findByProperty_PropertyId(Long propertyId);

    Optional<Review> findByTenant_EmailAndProperty_PropertyId(
            String email, Long propertyId);
}