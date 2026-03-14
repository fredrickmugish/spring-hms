package com.clinic.service;

import com.clinic.model.LabTestOrder;
import com.clinic.model.Payment;
import com.clinic.model.PaymentType;
import com.clinic.model.Visit;
import com.clinic.repo.LabTestOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LabService {
    private final LabTestOrderRepository labRepo;
    private final PaymentService paymentService;

    public LabService(LabTestOrderRepository labRepo, PaymentService paymentService) {
        this.labRepo = labRepo;
        this.paymentService = paymentService;
    }

    public LabTestOrder get(Long id) { return labRepo.findById(id).orElseThrow(); }

    public LabTestOrder save(LabTestOrder o) { return labRepo.save(o); }

    @Transactional
    public LabTestOrder setResult(Long id, String result) {
        LabTestOrder order = get(id);
        order.setResult(result);
        order.setResultReady(true);
        return labRepo.save(order);
    }
}

