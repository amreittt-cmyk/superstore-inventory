package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record SaleLineResponse(
    Long saleItemId,
    Long productId,
    String productName,
    BigDecimal quantity,
    BigDecimal price,
    Boolean weighedItem,
    String measurementSource,
    BigDecimal lineTotal
) {
}
