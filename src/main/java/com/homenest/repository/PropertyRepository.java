package com.homenest.repository;

import com.homenest.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findAllByOwner_Email(String email);

    Optional<Property> findByPropertyIdAndOwner_Email(
            Long propertyId, String email);

    List<Property> findByIsAvailableTrue();

    List<Property> findByCityContainingIgnoreCaseAndIsAvailableTrue(
            String city);
}