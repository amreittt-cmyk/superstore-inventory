package com.superstore.inventory.service;

import com.superstore.inventory.dto.SaleItemRequest;
import com.superstore.inventory.dto.SaleRequest;
import com.superstore.inventory.exception.InsufficientStockException;
import com.superstore.inventory.model.PaymentMethod;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Sale;
import com.superstore.inventory.repository.SaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private SaleService saleService;

    @Test
    void shouldCreateSaleAndReduceStock() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Rice");
        product.setPrice(new BigDecimal("12.00"));
        product.setQuantity(new BigDecimal("15.000"));

        when(productService.getById(1L)).thenReturn(product);
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Sale sale = saleService.createSale(new SaleRequest(
            "Walk-in Customer",
            "Cashier 1",
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            new BigDecimal("24.00"),
            PaymentMethod.INSERT_CARD_TO_POS,
            "Lane 01",
            "POS-1001",
            false,
            "MANUAL",
            null,
            List.of(new SaleItemRequest(1L, new BigDecimal("2.000"), false, "MANUAL"))
        ));

        assertEquals(new BigDecimal("24.00"), sale.getTotalAmount());
        verify(productService).adjustStock(product, new BigDecimal("-2.000"), com.superstore.inventory.model.StockChangeType.SALE, "Sale processed");
    }

    @Test
    void shouldThrowWhenStockIsInsufficient() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Rice");
        product.setPrice(new BigDecimal("12.00"));
        product.setQuantity(new BigDecimal("1.000"));

        when(productService.getById(1L)).thenReturn(product);

        assertThrows(InsufficientStockException.class,
            () -> saleService.createSale(new SaleRequest(
                "Walk-in Customer",
                "Cashier 1",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("36.00"),
                PaymentMethod.INSERT_CARD_TO_POS,
                "Lane 01",
                "POS-1002",
                false,
                "MANUAL",
                null,
                List.of(new SaleItemRequest(1L, new BigDecimal("3.000"), false, "MANUAL"))
            )));
    }
}
