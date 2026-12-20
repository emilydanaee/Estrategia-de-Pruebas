package com.example.demo.ejercicioc;

import java.math.BigDecimal;

public record PaymentRequest(String cardNumber, BigDecimal amount) {
}
