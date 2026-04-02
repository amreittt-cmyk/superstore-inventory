package com.superstore.inventory.service;

import com.superstore.inventory.dto.CashDrawerSummary;
import com.superstore.inventory.dto.DashboardSummary;
import com.superstore.inventory.dto.PaymentBreakdownSummary;
import com.superstore.inventory.dto.ReportSummary;
import com.superstore.inventory.dto.RefundSummary;
import com.superstore.inventory.model.PaymentMethod;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.ReturnTransaction;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.repository.ReturnTransactionRepository;
import com.superstore.inventory.repository.SaleRepository;
import com.superstore.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final ReturnTransactionRepository returnTransactionRepository;
    private final ProductService productService;
    private final SupplierRepository supplierRepository;

    public ReportService(SaleRepository saleRepository,
                         ReturnTransactionRepository returnTransactionRepository,
                         ProductService productService,
                         SupplierRepository supplierRepository) {
        this.saleRepository = saleRepository;
        this.returnTransactionRepository = returnTransactionRepository;
        this.productService = productService;
        this.supplierRepository = supplierRepository;
    }

    public DashboardSummary getDashboardSummary() {
        List<Product> products = productService.findAll(null);
        return new DashboardSummary(
            products.size(),
            supplierRepository.count(),
            productService.findLowStockProducts().size(),
            productService.findUrgentRestockProducts().size(),
            getSalesTotalBetween(LocalDate.now(), LocalDate.now()),
            getSalesTotalBetween(LocalDate.now().minusDays(6), LocalDate.now()),
            getSalesTotalBetween(LocalDate.now().withDayOfMonth(1), LocalDate.now()),
            getInventoryValue(products),
            getProjectedRevenue(products)
        );
    }

    public ReportSummary getReportSummary() {
        List<Product> lowStockProducts = productService.findLowStockProducts();
        List<Product> products = productService.findAll(null);
        BigDecimal inventoryValue = getInventoryValue(products);
        BigDecimal projectedRevenue = getProjectedRevenue(products);
        return new ReportSummary(
            getSalesTotalBetween(LocalDate.now(), LocalDate.now()),
            getSalesTotalBetween(LocalDate.now().minusDays(6), LocalDate.now()),
            getSalesTotalBetween(LocalDate.now().withDayOfMonth(1), LocalDate.now()),
            inventoryValue,
            projectedRevenue,
            projectedRevenue.subtract(inventoryValue),
            saleRepository.count(),
            lowStockProducts.stream().map(Product::getName).toList()
        );
    }

    public List<Product> getInventoryStatus() {
        return productService.findAll(null);
    }

    public List<Sale> getSalesBetween(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        return saleRepository.findBySaleDateBetween(start, end);
    }

    public List<ReturnTransaction> getReturnsBetween(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        return returnTransactionRepository.findByProcessedAtBetween(start, end);
    }

    public BigDecimal getSalesTotal(List<Sale> sales) {
        return sales.stream()
            .map(Sale::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<PaymentBreakdownSummary> getPaymentBreakdown(LocalDate startDate, LocalDate endDate) {
        List<Sale> sales = getSalesBetween(startDate, endDate);
        return Arrays.stream(PaymentMethod.values())
            .map(method -> new PaymentBreakdownSummary(
                method,
                sales.stream().filter(sale -> sale.getPaymentMethod() == method).count(),
                sales.stream()
                    .filter(sale -> sale.getPaymentMethod() == method)
                    .map(Sale::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
            ))
            .toList();
    }

    public RefundSummary getRefundSummary(LocalDate startDate, LocalDate endDate) {
        List<ReturnTransaction> returns = getReturnsBetween(startDate, endDate);
        BigDecimal total = returns.stream().map(ReturnTransaction::getRefundTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cash = returns.stream()
            .filter(item -> item.getRefundMethod() == PaymentMethod.CASH)
            .map(ReturnTransaction::getRefundTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal card = total.subtract(cash);
        return new RefundSummary(returns.size(), total, cash, card);
    }

    public CashDrawerSummary getCashDrawerSummary(LocalDate businessDate, String cashierName) {
        List<Sale> sales = filterByCashier(getSalesBetween(businessDate, businessDate), cashierName);
        List<ReturnTransaction> returns = filterReturnsByCashier(getReturnsBetween(businessDate, businessDate), cashierName);

        List<Sale> cashSales = sales.stream()
            .filter(sale -> sale.getPaymentMethod() == PaymentMethod.CASH)
            .toList();
        List<Sale> cardSales = sales.stream()
            .filter(sale -> sale.getPaymentMethod() != PaymentMethod.CASH)
            .toList();
        List<ReturnTransaction> cashRefunds = returns.stream()
            .filter(item -> item.getRefundMethod() == PaymentMethod.CASH)
            .toList();

        BigDecimal cashSalesTotal = cashSales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cashTendered = cashSales.stream().map(Sale::getAmountTendered).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal changeGiven = cashSales.stream().map(Sale::getChangeDue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cashRefundTotal = cashRefunds.stream().map(ReturnTransaction::getRefundTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cardSalesTotal = cardSales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expectedDrawerBalance = cashTendered.subtract(changeGiven).subtract(cashRefundTotal);

        return new CashDrawerSummary(
            businessDate,
            cashierName == null || cashierName.isBlank() ? "All cashiers" : cashierName,
            cashSales.size(),
            cashSalesTotal,
            cashTendered,
            changeGiven,
            cashRefunds.size(),
            cashRefundTotal,
            cardSalesTotal,
            expectedDrawerBalance
        );
    }

    private BigDecimal getInventoryValue(List<Product> products) {
        return products.stream()
            .map(product -> safe(product.getCostPrice()).multiply(safeQuantity(product.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal getProjectedRevenue(List<Product> products) {
        return products.stream()
            .map(product -> safe(product.getPrice()).multiply(safeQuantity(product.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal safeQuantity(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal getSalesTotalBetween(LocalDate startDate, LocalDate endDate) {
        return getSalesTotal(getSalesBetween(startDate, endDate));
    }

    private List<Sale> filterByCashier(List<Sale> sales, String cashierName) {
        if (cashierName == null || cashierName.isBlank()) {
            return sales;
        }
        return sales.stream()
            .filter(sale -> sale.getCashierName() != null && sale.getCashierName().equalsIgnoreCase(cashierName))
            .toList();
    }

    private List<ReturnTransaction> filterReturnsByCashier(List<ReturnTransaction> returns, String cashierName) {
        if (cashierName == null || cashierName.isBlank()) {
            return returns;
        }
        return returns.stream()
            .filter(item -> item.getCashierName() != null && item.getCashierName().equalsIgnoreCase(cashierName))
            .toList();
    }
}
