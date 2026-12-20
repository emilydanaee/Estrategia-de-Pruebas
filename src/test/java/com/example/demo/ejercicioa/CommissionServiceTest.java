package com.example.demo.ejercicioa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private AuditLogger auditLogger;

    @InjectMocks
    private CommissionService commissionService;

    @Test
    void calculateCommission_WhenAmountIsZero_ReturnsZero() {
        // Arrange
        BigDecimal amount = new BigDecimal("0.00");
        BigDecimal expected = new BigDecimal("0.00");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenAmountIsUpperLimitOfTierOne_ReturnsZero() {
        // Arrange
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expected = new BigDecimal("0.00");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenAmountIsLowerLimitOfTierTwo_ReturnsFivePercentRounded() {
        // Arrange
        BigDecimal amount = new BigDecimal("100.01");
        BigDecimal expected = new BigDecimal("5.00");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenAmountIsUpperLimitOfTierTwo_ReturnsFivePercent() {
        // Arrange
        BigDecimal amount = new BigDecimal("500.00");
        BigDecimal expected = new BigDecimal("25.00");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenAmountIsLowerLimitOfTierThree_ReturnsTenPercentRounded() {
        // Arrange
        BigDecimal amount = new BigDecimal("500.01");
        BigDecimal expected = new BigDecimal("50.00");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenTierTwoRequiresHalfUpRounding_RoundsHalfUp() {
        // Arrange
        BigDecimal amount = new BigDecimal("123.50");
        BigDecimal expected = new BigDecimal("6.18");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenTierThreeRequiresHalfUpRounding_RoundsHalfUp() {
        // Arrange
        BigDecimal amount = new BigDecimal("555.55");
        BigDecimal expected = new BigDecimal("55.56");

        // Act
        BigDecimal result = commissionService.calculateCommission(amount);

        // Assert
        assertEquals(expected, result);
        verify(auditLogger).logCalculation(amount, expected);
    }

    @Test
    void calculateCommission_WhenAmountIsNegative_ThrowsIllegalArgumentException() {
        // Arrange
        BigDecimal amount = new BigDecimal("-0.01");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> commissionService.calculateCommission(amount));
        verifyNoInteractions(auditLogger);
    }

    @Test
    void calculateCommission_WhenAmountIsNull_ThrowsIllegalArgumentException() {
        // Arrange
        BigDecimal amount = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> commissionService.calculateCommission(amount));
        verifyNoInteractions(auditLogger);
    }
}
