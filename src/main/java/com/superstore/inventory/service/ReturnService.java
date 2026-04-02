package com.superstore.inventory.service;

import com.superstore.inventory.dto.ReturnItemRequest;
import com.superstore.inventory.dto.ReturnRequest;
import com.superstore.inventory.exception.InsufficientStockException;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.ReturnItem;
import com.superstore.inventory.model.ReturnTransaction;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.model.SaleItem;
import com.superstore.inventory.model.StockChangeType;
import com.superstore.inventory.repository.ReturnTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReturnService {

    private final ReturnTransactionRepository returnTransactionRepository;
    private final SaleService saleService;
    private final ProductService productService;

    public ReturnService(ReturnTransactionRepository returnTransactionRepository,
                         SaleService saleService,
                         ProductService productService) {
        this.returnTransactionRepository = returnTransactionRepository;
        this.saleService = saleService;
        this.productService = productService;
    }

    public List<ReturnTransaction> findAll() {
        return returnTransactionRepository.findAll();
    }

    public List<ReturnTransaction> findBetween(LocalDateTime start, LocalDateTime end) {
        return returnTransactionRepository.findByProcessedAtBetween(start, end);
    }

    @Transactional
    public ReturnTransaction processReturn(ReturnRequest request) {
        Sale originalSale = saleService.getById(request.originalSaleId());
        ReturnTransaction transaction = new ReturnTransaction();
        transaction.setOriginalSale(originalSale);
        transaction.setProcessedAt(LocalDateTime.now());
        transaction.setCashierName(blankToNull(request.cashierName()) == null ? "Front Desk" : request.cashierName());
        transaction.setCustomerName(originalSale.getCustomerName());
        transaction.setReason(blankToNull(request.reason()));
        transaction.setRefundMethod(request.refundMethod());

        BigDecimal refundTotal = BigDecimal.ZERO;
        for (ReturnItemRequest itemRequest : request.items()) {
            SaleItem saleItem = originalSale.getItems().stream()
                .filter(item -> item.getId().equals(itemRequest.saleItemId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sale item not found: " + itemRequest.saleItemId()));

            if (itemRequest.quantityReturned().compareTo(saleItem.getQuantity()) > 0) {
                throw new InsufficientStockException("Return quantity exceeds sold quantity for " + saleItem.getProduct().getName());
            }

            ReturnItem returnItem = new ReturnItem();
            returnItem.setReturnTransaction(transaction);
            returnItem.setSaleItem(saleItem);
            returnItem.setQuantityReturned(itemRequest.quantityReturned());
            BigDecimal refundAmount = saleItem.getPrice().multiply(itemRequest.quantityReturned()).setScale(2, RoundingMode.HALF_UP);
            returnItem.setRefundAmount(refundAmount);
            transaction.getItems().add(returnItem);
            refundTotal = refundTotal.add(refundAmount);

            productService.adjustStock(saleItem.getProduct(), itemRequest.quantityReturned(), StockChangeType.MANUAL_ADJUSTMENT, "Return processed");
        }

        transaction.setRefundTotal(refundTotal.setScale(2, RoundingMode.HALF_UP));
        return returnTransactionRepository.save(transaction);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
