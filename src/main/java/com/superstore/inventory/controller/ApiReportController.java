package com.superstore.inventory.controller;

import com.superstore.inventory.dto.CashDrawerSummary;
import com.superstore.inventory.dto.PaymentBreakdownSummary;
import com.superstore.inventory.dto.ProductResponse;
import com.superstore.inventory.dto.ReportSummary;
import com.superstore.inventory.dto.RefundSummary;
import com.superstore.inventory.dto.SaleResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = {"/api/reports", "/reports"}, produces = MediaType.APPLICATION_JSON_VALUE)
public class ApiReportController {

    private final ReportService reportService;
    private final DtoMapperService dtoMapperService;

    public ApiReportController(ReportService reportService, DtoMapperService dtoMapperService) {
        this.reportService = reportService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public ReportSummary getReportSummary() {
        return reportService.getReportSummary();
    }

    @GetMapping("/inventory")
    public List<ProductResponse> getInventoryReport() {
        return reportService.getInventoryStatus().stream().map(dtoMapperService::toProductResponse).toList();
    }

    @GetMapping("/sales")
    public List<SaleResponse> getSalesReport(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reportService.getSalesBetween(startDate, endDate).stream()
            .map(dtoMapperService::toSaleResponse)
            .toList();
    }

    @GetMapping("/payments")
    public List<PaymentBreakdownSummary> getPaymentBreakdown(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reportService.getPaymentBreakdown(startDate, endDate);
    }

    @GetMapping("/refunds")
    public RefundSummary getRefundSummary(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reportService.getRefundSummary(startDate, endDate);
    }

    @GetMapping("/cash-drawer")
    public CashDrawerSummary getCashDrawerSummary(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate businessDate,
        @RequestParam(required = false) String cashier) {
        return reportService.getCashDrawerSummary(businessDate, cashier);
    }

    @GetMapping(value = "/inventory/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportInventoryCsv() {
        StringBuilder csv = new StringBuilder("ID,SKU,Name,Brand,Category,Aisle,Unit,CostPrice,Price,Quantity,Active,Supplier\n");
        reportService.getInventoryStatus().forEach(product -> csv.append(product.getId()).append(",")
            .append(nullSafe(product.getSku())).append(",")
            .append(product.getName()).append(",")
            .append(nullSafe(product.getBrand())).append(",")
            .append(product.getCategory()).append(",")
            .append(nullSafe(product.getAisle())).append(",")
            .append(nullSafe(product.getUnit())).append(",")
            .append(product.getCostPrice()).append(",")
            .append(product.getPrice()).append(",")
            .append(product.getQuantity()).append(",")
            .append(product.getActive()).append(",")
            .append(product.getSupplier().getName()).append("\n"));

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventory-report.csv")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/sales/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportSalesCsv(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StringBuilder csv = new StringBuilder("Invoice,Date,Customer,Cashier,PaymentMethod,Status,Subtotal,Tax,Discount,Total,AmountTendered,ChangeDue,Reference\n");
        reportService.getSalesBetween(startDate, endDate).forEach(sale -> csv
            .append(sale.getInvoiceNumber()).append(",")
            .append(sale.getSaleDate()).append(",")
            .append(csvSafe(sale.getCustomerName())).append(",")
            .append(csvSafe(sale.getCashierName())).append(",")
            .append(sale.getPaymentMethod()).append(",")
            .append(sale.getPaymentStatus()).append(",")
            .append(sale.getSubtotalAmount()).append(",")
            .append(sale.getTaxAmount()).append(",")
            .append(sale.getDiscountAmount()).append(",")
            .append(sale.getTotalAmount()).append(",")
            .append(sale.getAmountTendered()).append(",")
            .append(sale.getChangeDue()).append(",")
            .append(csvSafe(sale.getPaymentReference())).append("\n"));

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sales-report.csv")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/returns/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportReturnsCsv(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StringBuilder csv = new StringBuilder("ProcessedAt,Invoice,Cashier,Customer,RefundMethod,RefundTotal,Reason\n");
        reportService.getReturnsBetween(startDate, endDate).forEach(item -> csv
            .append(item.getProcessedAt()).append(",")
            .append(item.getOriginalSale().getInvoiceNumber()).append(",")
            .append(csvSafe(item.getCashierName())).append(",")
            .append(csvSafe(item.getCustomerName())).append(",")
            .append(item.getRefundMethod()).append(",")
            .append(item.getRefundTotal()).append(",")
            .append(csvSafe(item.getReason())).append("\n"));

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=returns-report.csv")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/cash-drawer/export", produces = "text/csv")
    public ResponseEntity<byte[]> exportCashDrawerCsv(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate businessDate,
        @RequestParam(required = false) String cashier) {
        CashDrawerSummary summary = reportService.getCashDrawerSummary(businessDate, cashier);
        String csv = """
            BusinessDate,Cashier,CashSalesCount,CashSalesTotal,CashTendered,ChangeGiven,CashRefundCount,CashRefundTotal,CardSalesTotal,ExpectedDrawerBalance
            %s,%s,%d,%s,%s,%s,%d,%s,%s,%s
            """.formatted(
            summary.businessDate(),
            csvSafe(summary.cashierName()),
            summary.cashSalesCount(),
            summary.cashSalesTotal(),
            summary.cashTendered(),
            summary.changeGiven(),
            summary.cashRefundCount(),
            summary.cashRefundTotal(),
            summary.cardSalesTotal(),
            summary.expectedDrawerBalance()
        );

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cash-drawer-report.csv")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private String csvSafe(String value) {
        return value == null ? "" : "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
