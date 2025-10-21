package com.example.paytechdemo.dto;

public record CreatePaymentResponse(
        String timestamp,
        int status,
        Result result
) {
    public record Result(
            String id,
            String paymentType,
            String state,
            String currency,
            String redirectUrl
    ) {}
}
