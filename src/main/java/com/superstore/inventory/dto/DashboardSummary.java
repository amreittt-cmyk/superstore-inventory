package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record DashboardSummary(
    long totalProducts,
    long totalSuppliers,
    long lowStockItems,
    long urgentRestockItems,
    BigDecimal todaySales,
    BigDecimal weeklySales,
    BigDecimal monthlySales,
    BigDecimal inventoryValue,
    BigDecimal projectedRevenue
) {
}
