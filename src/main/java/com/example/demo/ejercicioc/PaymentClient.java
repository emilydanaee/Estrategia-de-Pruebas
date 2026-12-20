package com.example.demo.ejercicioc;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public PaymentResponse authorize(String cardNumber, BigDecimal amount) {
        return restClient.post()
                .uri("/payments/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(new PaymentRequest(cardNumber, amount))
                .retrieve()
                .body(PaymentResponse.class);
    }
}
