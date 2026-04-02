package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record ShiftSummaryResponse(
    String cashierName,
    long completedSales,
    long refundTransactions,
    BigDecimal grossSales,
    BigDecimal refundsIssued,
    BigDecimal netSales,
    List<String> suspendedCartCodes
) {
}
