package com.clinic.web;

import com.clinic.model.PrescriptionItem;
import com.clinic.model.Visit;
import com.clinic.model.VisitStatus;
import com.clinic.service.PaymentService;
import com.clinic.service.PharmacyService;
import com.clinic.service.VisitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/pharmacy")
public class PharmacyController {
    private final VisitService visitService;
    private final PharmacyService pharmacyService;
    private final PaymentService paymentService;

    public PharmacyController(VisitService visitService, PharmacyService pharmacyService, PaymentService paymentService) {
        this.visitService = visitService;
        this.pharmacyService = pharmacyService;
        this.paymentService = paymentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pendingPricing", visitService.byStatus(VisitStatus.PHARMACY_REQUIRED));
        model.addAttribute("paid", visitService.byStatus(VisitStatus.PHARMACY_PAID));
        return "pharmacy/list";
    }

    @GetMapping("/visit/{id}")
    public String pharmacy(@PathVariable Long id, Model model) {
        Visit v = visitService.get(id);
        List<PrescriptionItem> items = pharmacyService.itemsForVisit(v);
        model.addAttribute("visit", v);
        model.addAttribute("items", items);
        double total = items.stream().mapToDouble(PrescriptionItem::getTotalPrice).sum();
        model.addAttribute("total", total);
        return "pharmacy/visit_details";
    }

    @PostMapping("/item/{id}/price")
    public String setPrice(@PathVariable Long id, @RequestParam double unitPrice) {
        pharmacyService.setItemPrice(id, unitPrice);
        PrescriptionItem item = pharmacyService.getItem(id);
        return "redirect:/pharmacy/visit/" + item.getVisit().getId();
    }

    @PostMapping("/visit/{id}/charge")
    public String generateCharge(@PathVariable Long id) {
        Visit v = visitService.get(id);
        pharmacyService.generatePharmacyPayment(v);
        // We don't change status here, the Cashier will change it to PHARMACY_PAID upon payment.
        // But we should probably mark it as "Wait for Payment" if we had such a status.
        // For now, it stays in PHARMACY_REQUIRED but the Cashier will see the pending payment.
        return "redirect:/pharmacy";
    }

    @PostMapping("/visit/{id}/dispense")
    public String dispense(@PathVariable Long id) {
        Visit v = visitService.get(id);
        v.setStatus(VisitStatus.COMPLETED);
        visitService.save(v);
        return "redirect:/pharmacy";
    }
}
