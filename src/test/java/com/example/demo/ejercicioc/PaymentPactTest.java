package com.example.demo.ejercicioc;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "PaymentProvider", pactVersion = PactSpecVersion.V3)
class PaymentPactTest {

    @Pact(consumer = "PaymentConsumer")
    public RequestResponsePact authorizePaymentPact(PactDslWithProvider builder) {
        return builder
                .given("a valid payment card with sufficient funds")
                .uponReceiving("a payment authorization request")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringType("cardNumber", "4111111111111111")
                        .decimalType("amount", 100.50))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringType("status", "AUTHORIZED")
                        .stringType("authCode", "AUTH-12345"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "authorizePaymentPact")
    void authorize_MatchesProviderContract(MockServer mockServer) {
        // Arrange
        PaymentClient client = new PaymentClient(mockServer.getUrl());

        // Act
        PaymentResponse response = client.authorize("4111111111111111", new BigDecimal("100.50"));

        // Assert
        assertNotNull(response);
        assertEquals("AUTHORIZED", response.status());
        assertEquals("AUTH-12345", response.authCode());
    }
}
