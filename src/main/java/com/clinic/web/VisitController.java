package com.clinic.web;

import com.clinic.model.VisitStatus;
import com.clinic.service.VisitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/visits")
public class VisitController {
    private final VisitService visitService;

    public VisitController(VisitService visitService) { this.visitService = visitService; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("waitingConsultation", visitService.byStatus(VisitStatus.CONSULTATION_PAID));
        model.addAttribute("inProgress", visitService.byStatus(VisitStatus.IN_PROGRESS));
        model.addAttribute("completed", visitService.byStatus(VisitStatus.COMPLETED));
        return "visits/list";
        }
}
