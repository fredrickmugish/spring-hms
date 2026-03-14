package com.clinic.repo;

import com.clinic.model.Visit;
import com.clinic.model.VisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {
    List<Visit> findByStatus(VisitStatus status);
    List<Visit> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}

