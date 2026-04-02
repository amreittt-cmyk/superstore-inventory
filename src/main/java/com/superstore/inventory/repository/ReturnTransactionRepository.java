package com.superstore.inventory.repository;

import com.superstore.inventory.model.ReturnTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReturnTransactionRepository extends JpaRepository<ReturnTransaction, Long> {

    List<ReturnTransaction> findByProcessedAtBetween(LocalDateTime start, LocalDateTime end);
}
