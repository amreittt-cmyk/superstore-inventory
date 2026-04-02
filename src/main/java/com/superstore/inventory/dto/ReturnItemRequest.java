package com.superstore.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ReturnItemRequest(
    @NotNull(message = "Sale item is required")
    Long saleItemId,
    @NotNull(message = "Quantity returned is required")
    @DecimalMin(value = "0.001", inclusive = true, message = "Return quantity must be at least 0.001")
    BigDecimal quantityReturned
) {
}
