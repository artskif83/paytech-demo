package com.example.paytechdemo.controller;

import com.example.paytechdemo.service.PaymentService;
import com.example.paytechdemo.service.PaymentService.PaymentException;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
public class PaymentController {

    private record AmountForm(
            @DecimalMin(value = "0.01", message = "Сумма должна быть больше 0.00001")
            @Digits(integer = 12, fraction = 2, message = "Не более 2 знаков после запятой")
            BigDecimal amount) {}

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("form", new AmountForm(new BigDecimal("10.00")));
        return "index";
    }

    @PostMapping("/pay")
    public String pay(@ModelAttribute("form") AmountForm form, BindingResult br, Model model) {
        if (br.hasErrors() || form.amount() == null) {
            model.addAttribute("error", "Проверьте корректность суммы.");
            return "index";
        }
        try {
            String redirectUrl = paymentService.createDeposit(form.amount());
            return "redirect:" + redirectUrl;
        } catch (PaymentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "error";
        }
    }
}
