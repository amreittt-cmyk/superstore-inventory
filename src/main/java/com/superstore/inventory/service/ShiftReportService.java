package com.superstore.inventory.service;

import com.superstore.inventory.dto.ShiftSummaryResponse;
import com.superstore.inventory.model.ReturnTransaction;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.model.SuspendedCart;
import com.superstore.inventory.repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ShiftReportService {

    private final SaleRepository saleRepository;
    private final ReturnService returnService;
    private final SuspendedCartService suspendedCartService;

    public ShiftReportService(SaleRepository saleRepository,
                              ReturnService returnService,
                              SuspendedCartService suspendedCartService) {
        this.saleRepository = saleRepository;
        this.returnService = returnService;
        this.suspendedCartService = suspendedCartService;
    }

    public ShiftSummaryResponse getShiftSummary(String cashierName) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        List<Sale> sales = saleRepository.findByCashierNameIgnoreCaseAndSaleDateBetween(cashierName, start, end);
        List<ReturnTransaction> returns = returnService.findBetween(start, end).stream()
            .filter(returnTransaction -> cashierName.equalsIgnoreCase(returnTransaction.getCashierName()))
            .toList();
        List<SuspendedCart> suspendedCarts = suspendedCartService.findActive().stream()
            .filter(cart -> cart.getCashierName() != null && cashierName.equalsIgnoreCase(cart.getCashierName()))
            .toList();

        BigDecimal gross = sales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refunds = returns.stream().map(ReturnTransaction::getRefundTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ShiftSummaryResponse(
            cashierName,
            sales.size(),
            returns.size(),
            gross,
            refunds,
            gross.subtract(refunds),
            suspendedCarts.stream().map(SuspendedCart::getCartCode).toList()
        );
    }
}
