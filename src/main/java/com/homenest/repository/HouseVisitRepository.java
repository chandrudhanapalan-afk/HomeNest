package com.homenest.repository;

import com.homenest.entity.HouseVisit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HouseVisitRepository
        extends JpaRepository<HouseVisit, Long> {

    List<HouseVisit> findByTenant_Email(String email);

    List<HouseVisit> findByProperty_Owner_Email(String email);
}