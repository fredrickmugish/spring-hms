package com.clinic.web;

import com.clinic.model.Patient;
import com.clinic.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/patients")
public class PatientController {
    private final PatientService patientService;
    private static final double CONSULTATION_FEE = 50.0;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        try {
            List<Patient> patients = patientService.search(q);
            model.addAttribute("patients", patients);
            model.addAttribute("q", q);
            return "patients/list";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading patients: " + e.getMessage());
            return "index";
        }
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("patient") Patient p, BindingResult br) {
        if (br.hasErrors()) return "patients/form";
        try {
            patientService.registerNew(p, CONSULTATION_FEE);
            return "redirect:/patients";
        } catch (Exception e) {
            return "patients/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Patient p = patientService.get(id);
        if (p == null) return "redirect:/patients";
        model.addAttribute("patient", p);
        return "patients/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("patient") Patient p, BindingResult br) {
        if (br.hasErrors()) return "patients/form";
        try {
            p.setId(id);
            patientService.save(p);
            return "redirect:/patients";
        } catch (Exception e) {
            return "patients/form";
        }
    }

    @GetMapping("/{id}/visits")
    public String visits(@PathVariable Long id, Model model) {
        Patient p = patientService.get(id);
        if (p == null) return "redirect:/patients";
        model.addAttribute("patient", p);
        model.addAttribute("visits", patientService.visits(id));
        return "patients/visits";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        try {
            patientService.delete(id);
        } catch (Exception e) {
            // Log error
        }
        return "redirect:/patients";
    }
}
