package com.example.demo.ejercicioc;

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@WireMockTest
class PaymentWireMockTest {

    @Test
    void authorize_WhenPaymentSucceeds_ReturnsAuthorizedResponse(WireMockRuntimeInfo wmRuntimeInfo) {
        // Arrange
        stubFor(post(urlEqualTo("/payments/authorize"))
                .withRequestBody(equalToJson("""
                        {
                          "cardNumber": "4111111111111111",
                          "amount": 150.00
                        }
                        """))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "status": "AUTHORIZED",
                                  "authCode": "AUTH-202501"
                                }
                                """)));

        PaymentClient client = new PaymentClient(wmRuntimeInfo.getHttpBaseUrl());

        // Act
        PaymentResponse response = client.authorize("4111111111111111", new BigDecimal("150.00"));

        // Assert
        assertNotNull(response);
        assertEquals("AUTHORIZED", response.status());
        assertEquals("AUTH-202501", response.authCode());
        verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }

    @Test
    void authorize_WhenPaymentIsDeclined_ThrowsPaymentRequiredException(WireMockRuntimeInfo wmRuntimeInfo) {
        // Arrange
        stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse()
                        .withStatus(402)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "status": "DECLINED",
                                  "authCode": null
                                }
                                """)));

        PaymentClient client = new PaymentClient(wmRuntimeInfo.getHttpBaseUrl());

        // Act & Assert
        HttpClientErrorException exception = assertThrows(
                HttpClientErrorException.class,
                () -> client.authorize("4111111111110000", new BigDecimal("999.99"))
        );
        assertEquals(HttpStatus.PAYMENT_REQUIRED, exception.getStatusCode());
        verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }
}
