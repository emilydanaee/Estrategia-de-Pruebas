package com.example.demo.ejercicioa;

import java.math.BigDecimal;

public interface AuditLogger {

    void logCalculation(BigDecimal amount, BigDecimal commission);
}
