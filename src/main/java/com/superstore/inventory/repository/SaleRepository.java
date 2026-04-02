package com.superstore.inventory.repository;

import com.superstore.inventory.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);

    List<Sale> findByCashierNameIgnoreCaseAndSaleDateBetween(String cashierName, LocalDateTime start, LocalDateTime end);
}
