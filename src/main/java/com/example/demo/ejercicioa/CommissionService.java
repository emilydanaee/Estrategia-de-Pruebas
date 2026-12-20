package com.example.demo.ejercicioa;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {

    private static final BigDecimal TIER_ONE_LIMIT = new BigDecimal("100.00");
    private static final BigDecimal TIER_TWO_LIMIT = new BigDecimal("500.00");
    private static final BigDecimal TIER_TWO_RATE = new BigDecimal("0.05");
    private static final BigDecimal TIER_THREE_RATE = new BigDecimal("0.10");

    private final AuditLogger auditLogger;

    public CommissionService(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    public BigDecimal calculateCommission(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must not be null or negative");
        }

        BigDecimal rate = resolveRate(amount);
        BigDecimal commission = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        auditLogger.logCalculation(amount, commission);
        return commission;
    }

    private BigDecimal resolveRate(BigDecimal amount) {
        if (amount.compareTo(TIER_ONE_LIMIT) <= 0) {
            return BigDecimal.ZERO;
        }
        if (amount.compareTo(TIER_TWO_LIMIT) <= 0) {
            return TIER_TWO_RATE;
        }
        return TIER_THREE_RATE;
    }
}
