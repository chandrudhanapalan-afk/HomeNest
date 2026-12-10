package com.homenest.repository;

import com.homenest.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository
        extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByTenant_Email(String email);

    Optional<Wishlist> findByTenant_EmailAndProperty_PropertyId(
            String email, Long propertyId);

    boolean existsByTenant_EmailAndProperty_PropertyId(
            String email, Long propertyId);
}