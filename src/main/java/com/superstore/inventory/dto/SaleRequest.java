package com.superstore.inventory.dto;

import com.superstore.inventory.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record SaleRequest(
    @Size(max = 120, message = "Customer name is too long")
    String customerName,
    @Size(max = 120, message = "Cashier name is too long")
    String cashierName,
    @NotNull(message = "Discount amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Discount amount cannot be negative")
    BigDecimal discountAmount,
    @NotNull(message = "Tax amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Tax amount cannot be negative")
    BigDecimal taxAmount,
    @NotNull(message = "Amount tendered is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Amount tendered cannot be negative")
    BigDecimal amountTendered,
    @NotNull(message = "Payment method is required")
    PaymentMethod paymentMethod,
    String terminalLabel,
    String paymentReference,
    Boolean scaleConnected,
    String scaleMode,
    String notes,
    @Valid
    @NotEmpty(message = "At least one sale item is required")
    List<SaleItemRequest> items
) {
}
