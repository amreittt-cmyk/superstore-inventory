package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record PurchaseLineResponse(
    Long productId,
    String productName,
    BigDecimal quantity,
    BigDecimal cost
) {
}
