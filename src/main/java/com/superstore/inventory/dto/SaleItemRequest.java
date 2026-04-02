package com.superstore.inventory.dto;

import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record SaleItemRequest(
    @NotNull(message = "Product is required")
    Long productId,
    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.001", inclusive = true, message = "Quantity must be at least 0.001")
    BigDecimal quantity,
    Boolean weighedItem,
    String measurementSource
) {
}
