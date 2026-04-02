package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    String sku,
    String brand,
    String category,
    String unit,
    String aisle,
    BigDecimal price,
    BigDecimal costPrice,
    BigDecimal quantity,
    BigDecimal lowStockThreshold,
    BigDecimal reorderQuantity,
    String barcode,
    Boolean active,
    Long supplierId,
    String supplierName
) {
}
