package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReportSummary(
    BigDecimal dailySales,
    BigDecimal weeklySales,
    BigDecimal monthlySales,
    BigDecimal inventoryValue,
    BigDecimal projectedRevenue,
    BigDecimal projectedMargin,
    long totalTransactions,
    List<String> lowStockProducts
) {
}
