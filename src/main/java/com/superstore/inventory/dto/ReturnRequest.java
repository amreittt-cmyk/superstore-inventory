package com.superstore.inventory.dto;

import com.superstore.inventory.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReturnRequest(
    @NotNull(message = "Original sale is required")
    Long originalSaleId,
    String cashierName,
    String reason,
    @NotNull(message = "Refund method is required")
    PaymentMethod refundMethod,
    @Valid
    @NotEmpty(message = "At least one return item is required")
    List<ReturnItemRequest> items
) {
}
