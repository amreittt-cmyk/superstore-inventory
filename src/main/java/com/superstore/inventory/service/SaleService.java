package com.superstore.inventory.service;

import com.superstore.inventory.dto.SaleItemRequest;
import com.superstore.inventory.dto.SaleRequest;
import com.superstore.inventory.exception.InsufficientStockException;
import com.superstore.inventory.model.PaymentMethod;
import com.superstore.inventory.model.PaymentStatus;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.model.SaleItem;
import com.superstore.inventory.model.StockChangeType;
import com.superstore.inventory.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductService productService;

    public SaleService(SaleRepository saleRepository, ProductService productService) {
        this.saleRepository = saleRepository;
        this.productService = productService;
    }

    public List<Sale> findAll() {
        return saleRepository.findAll();
    }

    @Transactional
    public Sale createSale(SaleRequest request) {
        Sale sale = new Sale();
        BigDecimal subtotalAmount = BigDecimal.ZERO;

        for (SaleItemRequest itemRequest : request.items()) {
            Product product = productService.getById(itemRequest.productId());
            if (product.getQuantity().compareTo(itemRequest.quantity()) < 0) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
            }

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setPrice(product.getPrice());
            item.setWeighedItem(Boolean.TRUE.equals(itemRequest.weighedItem()));
            item.setMeasurementSource(itemRequest.measurementSource());
            BigDecimal lineTotal = product.getPrice().multiply(itemRequest.quantity()).setScale(2, RoundingMode.HALF_UP);
            item.setLineTotal(lineTotal);
            sale.getItems().add(item);

            subtotalAmount = subtotalAmount.add(lineTotal);
            productService.adjustStock(product, itemRequest.quantity().negate(), StockChangeType.SALE, "Sale processed");
        }

        BigDecimal discountAmount = safe(request.discountAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = safe(request.taxAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotalAmount.subtract(discountAmount).add(taxAmount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal amountTendered = resolveAmountTendered(request.amountTendered(), request.paymentMethod(), totalAmount);
        BigDecimal changeDue = request.paymentMethod() == PaymentMethod.CASH
            ? amountTendered.subtract(totalAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (request.paymentMethod() == PaymentMethod.CASH && amountTendered.compareTo(totalAmount) < 0) {
            throw new InsufficientStockException("Cash tendered is less than the invoice total.");
        }

        sale.setInvoiceNumber(generateInvoiceNumber());
        sale.setSaleDate(LocalDateTime.now());
        sale.setCustomerName(blankToNull(request.customerName()));
        sale.setCashierName(blankToNull(request.cashierName()) == null ? "Front Desk" : request.cashierName());
        sale.setSubtotalAmount(subtotalAmount.setScale(2, RoundingMode.HALF_UP));
        sale.setTaxAmount(taxAmount);
        sale.setDiscountAmount(discountAmount);
        sale.setTotalAmount(totalAmount);
        sale.setAmountTendered(amountTendered);
        sale.setChangeDue(changeDue);
        sale.setPaymentMethod(request.paymentMethod());
        sale.setPaymentStatus(PaymentStatus.APPROVED);
        sale.setPaymentReference(resolvePaymentReference(request.paymentReference(), request.paymentMethod()));
        sale.setTerminalLabel(blankToNull(request.terminalLabel()) == null ? "Simulated POS Terminal" : request.terminalLabel());
        sale.setScaleConnected(Boolean.TRUE.equals(request.scaleConnected()));
        sale.setScaleMode(blankToNull(request.scaleMode()) == null ? "MANUAL" : request.scaleMode());
        sale.setNotes(blankToNull(request.notes()));
        return saleRepository.save(sale);
    }

    public Sale getById(Long id) {
        return saleRepository.findById(id)
            .orElseThrow(() -> new com.superstore.inventory.exception.ResourceNotFoundException("Sale not found: " + id));
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal resolveAmountTendered(BigDecimal amountTendered, PaymentMethod paymentMethod, BigDecimal totalAmount) {
        if (paymentMethod == PaymentMethod.CASH) {
            return safe(amountTendered).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal resolved = safe(amountTendered);
        if (resolved.compareTo(BigDecimal.ZERO) <= 0) {
            resolved = totalAmount;
        }
        return resolved.setScale(2, RoundingMode.HALF_UP);
    }

    private String resolvePaymentReference(String paymentReference, PaymentMethod paymentMethod) {
        if (paymentReference != null && !paymentReference.isBlank()) {
            return paymentReference;
        }
        return switch (paymentMethod) {
            case TAP_TO_CARD -> "TAP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            case INSERT_CARD_TO_POS -> "POS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            case CASH -> "CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        };
    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
