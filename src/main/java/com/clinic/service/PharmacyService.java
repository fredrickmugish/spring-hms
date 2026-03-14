package com.clinic.service;

import com.clinic.model.Payment;
import com.clinic.model.PaymentType;
import com.clinic.model.PrescriptionItem;
import com.clinic.model.Visit;
import com.clinic.repo.PrescriptionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PharmacyService {
    private final PrescriptionItemRepository itemRepo;
    private final PaymentService paymentService;

    public PharmacyService(PrescriptionItemRepository itemRepo, PaymentService paymentService) {
        this.itemRepo = itemRepo;
        this.paymentService = paymentService;
    }

    public List<PrescriptionItem> itemsForVisit(Visit v) {
        return itemRepo.findByVisit(v);
    }

    @Transactional
    public void setItemPrice(Long itemId, double unitPrice) {
        PrescriptionItem item = itemRepo.findById(itemId).orElseThrow();
        item.setUnitPrice(unitPrice);
        itemRepo.save(item);
    }

    public PrescriptionItem getItem(Long id) {
        return itemRepo.findById(id).orElseThrow();
    }

    @Transactional
    public Payment generatePharmacyPayment(Visit visit) {
        List<PrescriptionItem> items = itemRepo.findByVisit(visit);
        double total = items.stream().mapToDouble(PrescriptionItem::getTotalPrice).sum();
        Payment pay = new Payment();
        pay.setPatient(visit.getPatient());
        pay.setType(PaymentType.MEDICINE);
        pay.setAmount(total);
        pay.setDescription("Medicine for visit #" + visit.getId());
        pay.setReferenceType("VISIT");
        pay.setReferenceId(visit.getId());
        return paymentService.create(pay);
    }
}
