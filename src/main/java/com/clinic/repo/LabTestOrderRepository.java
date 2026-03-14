package com.clinic.repo;

import com.clinic.model.LabTestOrder;
import com.clinic.model.Visit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LabTestOrderRepository extends JpaRepository<LabTestOrder, Long> {
    List<LabTestOrder> findByVisit(Visit visit);
}

