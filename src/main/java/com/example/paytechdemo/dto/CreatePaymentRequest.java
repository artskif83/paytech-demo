package com.example.paytechdemo.dto;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        String paymentType,
        BigDecimal amount,
        String currency
) {
    public CreatePaymentRequest(BigDecimal amount) {
        this("DEPOSIT", amount, "EUR");
    }
}
