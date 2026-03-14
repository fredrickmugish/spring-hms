package com.clinic.repo;

import com.clinic.model.PrescriptionItem;
import com.clinic.model.Visit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, Long> {
    List<PrescriptionItem> findByVisit(Visit visit);
}

