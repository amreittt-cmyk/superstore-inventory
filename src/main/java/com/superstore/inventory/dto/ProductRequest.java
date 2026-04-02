package com.superstore.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank(message = "Product name is required")
    @Size(max = 120)
    String name,
    @NotBlank(message = "SKU is required")
    @Size(max = 40)
    String sku,
    @Size(max = 80)
    String brand,
    @NotBlank(message = "Category is required")
    @Size(max = 80)
    String category,
    @NotBlank(message = "Unit is required")
    @Size(max = 20)
    String unit,
    @Size(max = 40)
    String aisle,
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    BigDecimal price,
    @NotNull(message = "Cost price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cost price must be greater than 0")
    BigDecimal costPrice,
    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Quantity cannot be negative")
    BigDecimal quantity,
    @NotNull(message = "Low stock threshold is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Low stock threshold cannot be negative")
    BigDecimal lowStockThreshold,
    @NotNull(message = "Reorder quantity is required")
    @DecimalMin(value = "0.001", inclusive = true, message = "Reorder quantity must be at least 0.001")
    BigDecimal reorderQuantity,
    String barcode,
    @NotNull(message = "Active status is required")
    Boolean active,
    @NotNull(message = "Supplier is required")
    Long supplierId
) {
}
