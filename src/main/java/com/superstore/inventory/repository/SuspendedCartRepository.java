package com.superstore.inventory.repository;

import com.superstore.inventory.model.SuspendedCart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuspendedCartRepository extends JpaRepository<SuspendedCart, Long> {

    List<SuspendedCart> findTop10ByResumedFalseOrderByCreatedAtDesc();
}
