package com.superstore.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PurchaseRequest(
    @Valid
    @NotEmpty(message = "At least one purchase item is required")
    List<PurchaseItemRequest> items
) {
}
