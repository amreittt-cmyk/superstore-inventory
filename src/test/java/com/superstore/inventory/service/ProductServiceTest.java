package com.superstore.inventory.service;

import com.superstore.inventory.dto.ProductRequest;
import com.superstore.inventory.exception.DuplicateResourceException;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Supplier;
import com.superstore.inventory.repository.ProductRepository;
import com.superstore.inventory.repository.StockHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SupplierService supplierService;

    @Mock
    private StockHistoryRepository stockHistoryRepository;

    @InjectMocks
    private ProductService productService;

    private Supplier supplier;

    @BeforeEach
    void setUp() {
        supplier = new Supplier();
        supplier.setId(1L);
        supplier.setName("Supplier A");
    }

    @Test
    void shouldRejectDuplicateBarcodeWhenCreatingProduct() {
        when(productRepository.existsByBarcode("1234567890")).thenReturn(true);

        ProductRequest request = new ProductRequest(
            "Soap",
            "HOU-SOP-001",
            "CleanCo",
            "Household",
            "pack",
            "H2",
            new BigDecimal("4.50"),
            new BigDecimal("2.40"),
            new BigDecimal("20.000"),
            new BigDecimal("5.000"),
            new BigDecimal("24.000"),
            "1234567890",
            true,
            1L
        );

        assertThrows(DuplicateResourceException.class, () -> productService.create(request));
    }

    @Test
    void shouldCreateProductAndRecordInitialStockHistory() {
        when(productRepository.existsByBarcode("123")).thenReturn(false);
        when(productRepository.existsBySku("CLN-DTG-001")).thenReturn(false);
        when(supplierService.getById(1L)).thenReturn(supplier);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(11L);
            return product;
        });

        ProductRequest request = new ProductRequest(
            "Detergent",
            "CLN-DTG-001",
            "Sparkle",
            "Cleaning",
            "bottle",
            "H5",
            new BigDecimal("8.99"),
            new BigDecimal("5.10"),
            new BigDecimal("30.000"),
            new BigDecimal("10.000"),
            new BigDecimal("18.000"),
            "123",
            true,
            1L
        );

        productService.create(request);

        verify(productRepository).save(any(Product.class));
        verify(stockHistoryRepository).save(any());
    }
}
