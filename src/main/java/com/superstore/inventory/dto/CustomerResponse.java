package com.superstore.inventory.dto;

public record CustomerResponse(
    Long id,
    String customerCode,
    String name,
    String phone,
    String email,
    Integer loyaltyPoints,
    Boolean active
) {
}
