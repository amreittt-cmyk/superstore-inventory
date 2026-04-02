package com.superstore.inventory.dto;

import com.superstore.inventory.model.PaymentMethod;

import java.math.BigDecimal;

public record PaymentBreakdownSummary(
    PaymentMethod paymentMethod,
    long transactionCount,
    BigDecimal totalAmount
) {
}
