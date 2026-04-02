package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record RefundSummary(
    long refundCount,
    BigDecimal refundTotal,
    BigDecimal cashRefundTotal,
    BigDecimal cardRefundTotal
) {
}
