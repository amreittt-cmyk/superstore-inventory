package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record ReturnLineResponse(
    Long saleItemId,
    String productName,
    BigDecimal quantityReturned,
    BigDecimal refundAmount
) {
}
