package com.clinic.service;

import com.clinic.model.*;
import com.clinic.repo.PrescriptionItemRepository;
import com.clinic.repo.LabTestOrderRepository;
import com.clinic.repo.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VisitService {
    private final VisitRepository visitRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final LabTestOrderRepository labTestOrderRepository;
    private final PaymentService paymentService;

    public VisitService(VisitRepository visitRepository,
                        PrescriptionItemRepository prescriptionItemRepository,
                        LabTestOrderRepository labTestOrderRepository,
                        PaymentService paymentService) {
        this.visitRepository = visitRepository;
        this.prescriptionItemRepository = prescriptionItemRepository;
        this.labTestOrderRepository = labTestOrderRepository;
        this.paymentService = paymentService;
    }

    public Visit get(Long id) { return visitRepository.findById(id).orElseThrow(); }
    public List<Visit> byStatus(VisitStatus status) { return visitRepository.findByStatus(status); }

    public Visit save(Visit v) { return visitRepository.save(v); }

    @Transactional
    public PrescriptionItem addPrescriptionItem(Long visitId, String name, String dosage, int qty) {
        Visit v = get(visitId);
        v.setOutcome(OutcomeType.PRESCRIPTION);
        v.setStatus(VisitStatus.PHARMACY_REQUIRED);
        visitRepository.save(v);
        PrescriptionItem item = new PrescriptionItem();
        item.setVisit(v);
        item.setMedicineName(name);
        item.setDosage(dosage);
        item.setQuantity(qty);
        return prescriptionItemRepository.save(item);
    }

    @Transactional
    public LabTestOrder createLabTest(Long visitId, String testName, Double price) {
        Visit v = get(visitId);
        v.setOutcome(OutcomeType.LAB_TEST);
        v.setStatus(VisitStatus.LAB_REQUIRED);
        visitRepository.save(v);
        LabTestOrder order = new LabTestOrder();
        order.setVisit(v);
        order.setTestName(testName);
        order.setPrice(price);
        LabTestOrder saved = labTestOrderRepository.save(order);
        Payment pay = new Payment();
        pay.setPatient(v.getPatient());
        pay.setType(PaymentType.LAB_TEST);
        pay.setAmount(price != null ? price : 0.0);
        pay.setDescription("Lab: " + testName + " for visit #" + v.getId());
        pay.setReferenceType("LAB");
        pay.setReferenceId(saved.getId());
        paymentService.create(pay);
        return saved;
    }

    public List<PrescriptionItem> prescriptionItems(Long visitId) {
        return prescriptionItemRepository.findByVisit(get(visitId));
    }

    public List<LabTestOrder> labTests(Long visitId) {
        return labTestOrderRepository.findByVisit(get(visitId));
    }

    @Transactional
    public void deletePrescriptionItem(Long itemId) {
        prescriptionItemRepository.deleteById(itemId);
    }
}
