package com.clinic.web;

import com.clinic.model.Visit;
import com.clinic.model.VisitStatus;
import com.clinic.service.VisitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/doctor")
public class DoctorController {
    private final VisitService visitService;

    public DoctorController(VisitService visitService) { this.visitService = visitService; }

    @GetMapping("/visit/{id}")
    public String consult(@PathVariable Long id, Model model) {
        Visit v = visitService.get(id);
        if (v.getStatus() == VisitStatus.CONSULTATION_PAID) {
            v.setStatus(VisitStatus.IN_PROGRESS);
            visitService.save(v);
        }
        model.addAttribute("visit", v);
        model.addAttribute("items", visitService.prescriptionItems(id));
        model.addAttribute("labTests", visitService.labTests(id));
        return "doctor/consult";
    }

    @PostMapping("/visit/{id}/note")
    public String addNotes(@PathVariable Long id, @RequestParam String notes) {
        Visit v = visitService.get(id);
        v.setDoctorNotes(notes);
        visitService.save(v);
        return "redirect:/doctor/visit/" + id;
    }

    @PostMapping("/visit/{id}/prescriptions")
    public String addPrescription(@PathVariable Long id,
                                  @RequestParam String medicineName,
                                  @RequestParam(required = false) String dosage,
                                  @RequestParam(defaultValue = "1") int quantity) {
        visitService.addPrescriptionItem(id, medicineName, dosage, quantity);
        return "redirect:/doctor/visit/" + id;
    }

    @PostMapping("/prescriptions/{itemId}/delete")
    public String deletePrescription(@PathVariable Long itemId, @RequestParam Long visitId) {
        visitService.deletePrescriptionItem(itemId);
        return "redirect:/doctor/visit/" + visitId;
    }

    @PostMapping("/visit/{id}/lab")
    public String addLab(@PathVariable Long id, @RequestParam String testName, @RequestParam(required = false) Double price) {
        visitService.createLabTest(id, testName, price == null ? 0.0 : price);
        return "redirect:/doctor/visit/" + id;
    }

    @PostMapping("/visit/{id}/complete")
    public String complete(@PathVariable Long id) {
        var v = visitService.get(id);
        v.setStatus(com.clinic.model.VisitStatus.COMPLETED);
        v.setOutcome(com.clinic.model.OutcomeType.COMPLETED);
        visitService.save(v);
        return "redirect:/visits";
    }

    @PostMapping("/visit/{id}/finish")
    public String finish(@PathVariable Long id) {
        Visit v = visitService.get(id);
        v.setStatus(VisitStatus.COMPLETED);
        visitService.save(v);
        return "redirect:/visits";
    }
}
