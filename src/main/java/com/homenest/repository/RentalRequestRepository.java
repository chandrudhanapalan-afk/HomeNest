package com.homenest.repository;

import com.homenest.entity.RentalRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRequestRepository
        extends JpaRepository<RentalRequest, Long> {

    List<RentalRequest> findByTenant_Email(String email);

    List<RentalRequest> findByProperty_Owner_Email(String email);

    List<RentalRequest> findByProperty_PropertyId(Long propertyId);
}