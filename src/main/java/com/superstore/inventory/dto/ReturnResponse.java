package com.superstore.inventory.dto;

import com.superstore.inventory.model.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReturnResponse(
    Long id,
    Long originalSaleId,
    String originalInvoiceNumber,
    LocalDateTime processedAt,
    String cashierName,
    String customerName,
    String reason,
    PaymentMethod refundMethod,
    BigDecimal refundTotal,
    List<ReturnLineResponse> items
) {
}
