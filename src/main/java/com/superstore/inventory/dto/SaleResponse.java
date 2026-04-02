package com.superstore.inventory.dto;

import com.superstore.inventory.model.PaymentMethod;
import com.superstore.inventory.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
    Long id,
    String invoiceNumber,
    LocalDateTime saleDate,
    String customerName,
    String cashierName,
    BigDecimal subtotalAmount,
    BigDecimal taxAmount,
    BigDecimal discountAmount,
    BigDecimal totalAmount,
    BigDecimal amountTendered,
    BigDecimal changeDue,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    String paymentReference,
    String terminalLabel,
    Boolean scaleConnected,
    String scaleMode,
    String notes,
    List<SaleLineResponse> items
) {
}
