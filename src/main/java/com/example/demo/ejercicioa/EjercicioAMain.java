package com.example.demo.ejercicioa;

import java.math.BigDecimal;
import java.util.List;

public class EjercicioAMain {

    public static void main(String[] args) {
        AuditLogger consoleLogger = (amount, commission) -> System.out.printf("[AUDIT] Monto: %s -> Comision: %s%n", amount, commission);

        CommissionService commissionService = new CommissionService(consoleLogger);

        List<BigDecimal> sampleAmounts = List.of(
                new BigDecimal("0.00"),
                new BigDecimal("100.00"),
                new BigDecimal("100.01"),
                new BigDecimal("123.50"),
                new BigDecimal("500.00"),
                new BigDecimal("500.01"),
                new BigDecimal("1000.00")
        );

        System.out.println("=== Ejercicio A: Calculo de Comisiones ===");
        for (BigDecimal amount : sampleAmounts) {
            BigDecimal commission = commissionService.calculateCommission(amount);
            System.out.printf("Resultado -> Monto: %s, Comision: %s%n", amount, commission);
        }
    }
}
