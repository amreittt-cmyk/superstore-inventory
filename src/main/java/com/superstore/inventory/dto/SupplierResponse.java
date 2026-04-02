package com.superstore.inventory.dto;

public record SupplierResponse(
    Long id,
    String name,
    String contact,
    String address
) {
}
