package com.superstore.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
    @NotBlank(message = "Supplier name is required")
    @Size(max = 120)
    String name,
    @NotBlank(message = "Contact is required")
    @Size(max = 80)
    String contact,
    @NotBlank(message = "Address is required")
    @Size(max = 255)
    String address
) {
}
