package com.example.demo.ejerciciob;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
public class EjercicioBMain implements CommandLineRunner {

    private final TransactionRepository transactionRepository;

    public EjercicioBMain(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(EjercicioBMain.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.run(args);
    }

    @Override
    public void run(String... args) {
        LocalDateTime t1Date = LocalDateTime.of(2025, 1, 10, 9, 0);
        LocalDateTime t2Date = LocalDateTime.of(2025, 1, 15, 12, 30);
        LocalDateTime t3Date = LocalDateTime.of(2025, 1, 25, 18, 45);

        transactionRepository.saveAll(List.of(
                new Transaction(new BigDecimal("150.00"), t1Date),
                new Transaction(new BigDecimal("320.50"), t2Date),
                new Transaction(new BigDecimal("89.99"), t3Date)
        ));

        LocalDateTime start = LocalDateTime.of(2025, 1, 12, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 31, 23, 59);
        List<Transaction> found = transactionRepository.findByCreatedAtBetween(start, end);

        System.out.println("=== Ejercicio B: Transacciones encontradas entre " + start + " y " + end + " ===");
        found.forEach(System.out::println);
    }
}
