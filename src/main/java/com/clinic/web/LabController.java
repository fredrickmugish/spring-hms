package com.clinic.web;

import com.clinic.model.LabTestOrder;
import com.clinic.model.VisitStatus;
import com.clinic.service.LabService;
import com.clinic.service.VisitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/lab")
public class LabController {
    private final VisitService visitService;
    private final LabService labService;

    public LabController(VisitService visitService, LabService labService) {
        this.visitService = visitService;
        this.labService = labService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("paidVisits", visitService.byStatus(VisitStatus.LAB_PAID));
        return "lab/list";
    }

    @GetMapping("/visit/{id}")
    public String labForVisit(@PathVariable Long id, Model model) {
        model.addAttribute("visit", visitService.get(id));
        model.addAttribute("tests", visitService.labTests(id));
        return "lab/list_details";
    }

    @GetMapping("/order/{id}")
    public String order(@PathVariable Long id, Model model) {
        LabTestOrder order = labService.get(id);
        model.addAttribute("order", order);
        return "lab/order";
    }

    @PostMapping("/order/{id}/result")
    public String setResult(@PathVariable Long id, @RequestParam String result) {
        labService.setResult(id, result);
        LabTestOrder order = labService.get(id);
        var visit = order.getVisit();
        boolean allDone = visit.getLabTests().stream().allMatch(LabTestOrder::isResultReady);
        if (allDone) {
            visit.setStatus(VisitStatus.IN_PROGRESS);
            visitService.save(visit);
        }
        return "redirect:/lab";
    }
}

