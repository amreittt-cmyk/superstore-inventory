package com.superstore.inventory.repository;

import com.superstore.inventory.model.StockHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockHistoryRepository extends JpaRepository<StockHistory, Long> {

    List<StockHistory> findTop20ByOrderByCreatedAtDesc();
}
