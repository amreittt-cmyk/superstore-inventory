package com.superstore.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SuspendedCartRequest(
    String customerName,
    String cashierName,
    @NotBlank(message = "Checkout payload is required")
    String payloadJson,
    @NotNull(message = "Estimated total is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Estimated total cannot be negative")
    BigDecimal estimatedTotal
) {
}
