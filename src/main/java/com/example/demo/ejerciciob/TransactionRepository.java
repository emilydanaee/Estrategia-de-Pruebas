package com.example.demo.ejerciciob;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
