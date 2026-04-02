package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseResponse(
    Long id,
    LocalDateTime purchaseDate,
    BigDecimal totalAmount,
    List<PurchaseLineResponse> items
) {
}
