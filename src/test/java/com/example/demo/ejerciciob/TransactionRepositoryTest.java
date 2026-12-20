package com.example.demo.ejerciciob;

import com.example.demo.DemoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = DemoApplication.class)
class TransactionRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void findByCreatedAtBetween_ReturnsOnlyTransactionsWithinRange() {
        // Arrange
        LocalDateTime outOfRangeBefore = LocalDateTime.of(2025, 1, 5, 10, 0);
        LocalDateTime inRangeFirst = LocalDateTime.of(2025, 1, 15, 12, 0);
        LocalDateTime inRangeSecond = LocalDateTime.of(2025, 1, 20, 16, 30);
        LocalDateTime outOfRangeAfter = LocalDateTime.of(2025, 2, 1, 8, 0);

        transactionRepository.saveAll(List.of(
                new Transaction(new BigDecimal("50.00"), outOfRangeBefore),
                new Transaction(new BigDecimal("150.00"), inRangeFirst),
                new Transaction(new BigDecimal("300.00"), inRangeSecond),
                new Transaction(new BigDecimal("400.00"), outOfRangeAfter)
        ));

        LocalDateTime start = LocalDateTime.of(2025, 1, 10, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 25, 23, 59);

        // Act
        List<Transaction> results = transactionRepository.findByCreatedAtBetween(start, end);

        // Assert
        assertThat(results)
                .hasSize(2)
                .extracting(Transaction::getAmount)
                .containsExactlyInAnyOrder(
                        new BigDecimal("150.00"),
                        new BigDecimal("300.00")
                );
    }
}
