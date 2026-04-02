package com.superstore.inventory.service;

import com.superstore.inventory.dto.ReportSummary;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.repository.SaleRepository;
import com.superstore.inventory.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductService productService;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void shouldBuildSummaryWithLowStockNames() {
        Sale sale = new Sale();
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotalAmount(new BigDecimal("50.00"));

        Product lowStock = new Product();
        lowStock.setName("Milk");
        lowStock.setQuantity(new BigDecimal("3.000"));
        lowStock.setLowStockThreshold(new BigDecimal("5.000"));
        lowStock.setCostPrice(new BigDecimal("2.00"));
        lowStock.setPrice(new BigDecimal("3.50"));

        when(saleRepository.findBySaleDateBetween(any(), any())).thenReturn(List.of(sale));
        when(saleRepository.count()).thenReturn(1L);
        when(productService.findLowStockProducts()).thenReturn(List.of(lowStock));
        when(productService.findAll(null)).thenReturn(List.of(lowStock));

        ReportSummary summary = reportService.getReportSummary();

        assertEquals(new BigDecimal("50.00"), summary.dailySales());
        assertEquals(List.of("Milk"), summary.lowStockProducts());
    }
}
