package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SuspendedCartResponse(
    Long id,
    String cartCode,
    String customerName,
    String cashierName,
    String payloadJson,
    BigDecimal estimatedTotal,
    LocalDateTime createdAt,
    Boolean resumed
) {
}
