package com.superstore.inventory.dto;

import com.superstore.inventory.model.StockChangeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockHistoryResponse(
    Long id,
    Long productId,
    String productName,
    StockChangeType changeType,
    BigDecimal quantityChanged,
    BigDecimal quantityAfterChange,
    String referenceNote,
    LocalDateTime createdAt
) {
}
