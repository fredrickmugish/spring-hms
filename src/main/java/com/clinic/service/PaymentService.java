package com.clinic.service;

import com.clinic.model.*;
import com.clinic.repo.LabTestOrderRepository;
import com.clinic.repo.PaymentRepository;
import com.clinic.repo.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final VisitRepository visitRepository;
    private final LabTestOrderRepository labRepo;

    public PaymentService(PaymentRepository paymentRepository, VisitRepository visitRepository, LabTestOrderRepository labRepo) {
        this.paymentRepository = paymentRepository;
        this.visitRepository = visitRepository;
        this.labRepo = labRepo;
    }

    public Payment create(Payment p) { return paymentRepository.save(p); }
    public List<Payment> pending() { return paymentRepository.findByStatus(PaymentStatus.PENDING); }
    public Payment get(Long id) { return paymentRepository.findById(id).orElseThrow(); }

    @Transactional
    public Payment markPaid(Long id) {
        Payment p = get(id);
        p.setStatus(PaymentStatus.PAID);
        Payment saved = paymentRepository.save(p);
        if ("VISIT".equals(p.getReferenceType()) && p.getReferenceId() != null) {
            Visit v = visitRepository.findById(p.getReferenceId()).orElse(null);
            if (v != null) {
                if (p.getType() == PaymentType.CONSULTATION) {
                    v.setStatus(VisitStatus.CONSULTATION_PAID);
                    visitRepository.save(v);
                } else if (p.getType() == PaymentType.MEDICINE) {
                    v.setStatus(VisitStatus.PHARMACY_PAID);
                    visitRepository.save(v);
                }
            }
        } else if (p.getType() == PaymentType.LAB_TEST && "LAB".equals(p.getReferenceType()) && p.getReferenceId() != null) {
            LabTestOrder order = labRepo.findById(p.getReferenceId()).orElse(null);
            if (order != null) {
                Visit v = order.getVisit();
                if (v != null) {
                    v.setStatus(VisitStatus.LAB_PAID);
                    visitRepository.save(v);
                }
            }
        }
        return saved;
    }
}
