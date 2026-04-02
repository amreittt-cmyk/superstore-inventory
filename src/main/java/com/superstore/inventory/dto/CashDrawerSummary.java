package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CashDrawerSummary(
    LocalDate businessDate,
    String cashierName,
    long cashSalesCount,
    BigDecimal cashSalesTotal,
    BigDecimal cashTendered,
    BigDecimal changeGiven,
    long cashRefundCount,
    BigDecimal cashRefundTotal,
    BigDecimal cardSalesTotal,
    BigDecimal expectedDrawerBalance
) {
}
