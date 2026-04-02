package com.superstore.inventory.repository;

import com.superstore.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String name, String category);

    List<Product> findByQuantityLessThanEqual(BigDecimal quantity);

    Optional<Product> findByBarcode(String barcode);

    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsByBarcode(String barcode);

    boolean existsBySku(String sku);
}
