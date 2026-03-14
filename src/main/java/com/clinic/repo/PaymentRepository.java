package com.clinic.repo;

import com.clinic.model.Payment;
import com.clinic.model.PaymentStatus;
import com.clinic.model.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByTypeAndStatus(PaymentType type, PaymentStatus status);
}

