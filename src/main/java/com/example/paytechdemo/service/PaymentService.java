package com.example.paytechdemo.service;

import com.example.paytechdemo.dto.CreatePaymentRequest;
import com.example.paytechdemo.dto.CreatePaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final RestClient restClient;
    private final String baseUrl;

    public PaymentService(
            RestClient.Builder builder,
            @Value("${paytech.base-url}") String baseUrl,
            @Value("${paytech.token}") String token
    ) {
        this.baseUrl = baseUrl;
        this.restClient = builder
                .defaultHeader("Authorization", "Bearer " + token)
                .baseUrl(baseUrl)
                .build();
    }

    public String createDeposit(BigDecimal amount) throws PaymentException {
        try {
            CreatePaymentResponse response = restClient.post()
                    .uri("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreatePaymentRequest(amount))
                    .retrieve()
                    .body(CreatePaymentResponse.class);

            if (response != null &&
                    response.result() != null &&
                    response.result().redirectUrl() != null &&
                    !response.result().redirectUrl().isBlank()) {

                return response.result().redirectUrl();
            }

            throw new PaymentException("Некорректный ответ платежного API.");
        } catch (HttpStatusCodeException ex) {
            String details = ex.getResponseBodyAsString();
            throw new PaymentException("Ошибка платежного API: " + ex.getStatusCode()
                    + (details != null ? " — " + details : ""));
        } catch (RestClientException ex) {
            throw new PaymentException("Техническая ошибка: " + ex.getMessage());
        }
    }

    public static class PaymentException extends Exception {
        public PaymentException(String message) { super(message); }
    }
}
