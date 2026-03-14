package com.clinic.web;

import com.clinic.model.Payment;
import com.clinic.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cashier")
public class CashierController {
    private final PaymentService paymentService;

    public CashierController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public String pending(Model model) {
        model.addAttribute("payments", paymentService.pending());
        return "cashier/list";
    }

    @PostMapping("/{id}/pay")
    public String markPaid(@PathVariable Long id) {
        paymentService.markPaid(id);
        return "redirect:/cashier";
    }

    @GetMapping("/{id}/receipt")
    public String receipt(@PathVariable Long id, Model model) {
        Payment p = paymentService.get(id);
        model.addAttribute("payment", p);
        return "cashier/receipt";
    }
}

