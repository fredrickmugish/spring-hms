package com.clinic.web;

import com.clinic.service.PaymentService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Set;

@Controller
public class HomeController {
    private final PaymentService paymentService;

    public HomeController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    public String index(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
            if (roles.contains("ROLE_RECEPTION")) {
                return "redirect:/patients";
            } else if (roles.contains("ROLE_CASHIER")) {
                return "redirect:/cashier";
            } else if (roles.contains("ROLE_DOCTOR")) {
                return "redirect:/visits";
            } else if (roles.contains("ROLE_LAB_TECH")) {
                return "redirect:/lab";
            } else if (roles.contains("ROLE_PHARMACIST")) {
                return "redirect:/pharmacy";
            }
        }
        model.addAttribute("pendingPayments", paymentService.pending().size());
        return "index";
    }
}

