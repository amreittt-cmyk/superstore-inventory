package com.superstore.inventory.service;

import com.superstore.inventory.dto.ProductRequest;
import com.superstore.inventory.exception.DuplicateResourceException;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.StockChangeType;
import com.superstore.inventory.model.StockHistory;
import com.superstore.inventory.repository.ProductRepository;
import com.superstore.inventory.repository.StockHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierService supplierService;
    private final StockHistoryRepository stockHistoryRepository;

    public ProductService(ProductRepository productRepository,
                          SupplierService supplierService,
                          StockHistoryRepository stockHistoryRepository) {
        this.productRepository = productRepository;
        this.supplierService = supplierService;
        this.stockHistoryRepository = stockHistoryRepository;
    }

    public List<Product> findAll(String query) {
        if (query == null || query.isBlank()) {
            return productRepository.findAll();
        }
        return productRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(query, query);
    }

    public List<Product> findLowStockProducts() {
        return productRepository.findAll().stream()
            .filter(product -> product.getQuantity().compareTo(product.getLowStockThreshold()) <= 0)
            .toList();
    }

    public List<Product> findUrgentRestockProducts() {
        return productRepository.findAll().stream()
            .filter(product -> product.getQuantity().compareTo(product.getLowStockThreshold().divide(new BigDecimal("2.0"), 3, java.math.RoundingMode.HALF_UP).max(new BigDecimal("1.000"))) <= 0)
            .toList();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public Product lookupByScanCode(String code) {
        if (code == null || code.isBlank()) {
            throw new ResourceNotFoundException("Barcode or SKU is required");
        }

        return productRepository.findByBarcode(code.trim())
            .or(() -> productRepository.findBySkuIgnoreCase(code.trim()))
            .orElseThrow(() -> new ResourceNotFoundException("Product not found for scan code: " + code));
    }

    public Product create(ProductRequest request) {
        validateBarcode(request.barcode(), null);
        validateSku(request.sku(), null);
        Product product = new Product();
        applyRequest(product, request);
        Product saved = productRepository.save(product);
        recordStockChange(saved, StockChangeType.MANUAL_ADJUSTMENT, saved.getQuantity(), "Initial stock");
        return saved;
    }

    public Product update(Long id, ProductRequest request) {
        Product product = getById(id);
        validateBarcode(request.barcode(), id);
        validateSku(request.sku(), id);
        BigDecimal previousQuantity = product.getQuantity();
        applyRequest(product, request);
        Product saved = productRepository.save(product);
        BigDecimal difference = saved.getQuantity().subtract(previousQuantity);
        if (difference.compareTo(BigDecimal.ZERO) != 0) {
            recordStockChange(saved, StockChangeType.MANUAL_ADJUSTMENT, difference, "Product update");
        }
        return saved;
    }

    public void delete(Long id) {
        productRepository.delete(getById(id));
    }

    @Transactional
    public void adjustStock(Product product, BigDecimal quantityDelta, StockChangeType changeType, String referenceNote) {
        product.setQuantity(product.getQuantity().add(quantityDelta));
        productRepository.save(product);
        recordStockChange(product, changeType, quantityDelta, referenceNote);
    }

    public List<StockHistory> getRecentStockHistory() {
        return stockHistoryRepository.findTop20ByOrderByCreatedAtDesc();
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setSku(request.sku());
        product.setBrand(request.brand());
        product.setCategory(request.category());
        product.setUnit(request.unit());
        product.setAisle(request.aisle());
        product.setPrice(request.price());
        product.setCostPrice(request.costPrice());
        product.setQuantity(request.quantity());
        product.setLowStockThreshold(request.lowStockThreshold());
        product.setReorderQuantity(request.reorderQuantity());
        product.setBarcode(request.barcode());
        product.setActive(request.active());
        product.setSupplier(supplierService.getById(request.supplierId()));
    }

    private void validateBarcode(String barcode, Long productId) {
        if (barcode == null || barcode.isBlank()) {
            return;
        }
        boolean exists = productRepository.existsByBarcode(barcode);
        if (exists && (productId == null || !barcode.equals(getById(productId).getBarcode()))) {
            throw new DuplicateResourceException("Barcode already exists: " + barcode);
        }
    }

    private void validateSku(String sku, Long productId) {
        boolean exists = productRepository.existsBySku(sku);
        if (exists && (productId == null || !sku.equals(getById(productId).getSku()))) {
            throw new DuplicateResourceException("SKU already exists: " + sku);
        }
    }

    private void recordStockChange(Product product, StockChangeType changeType, BigDecimal quantityDelta, String referenceNote) {
        StockHistory history = new StockHistory();
        history.setProduct(product);
        history.setChangeType(changeType);
        history.setQuantityChanged(quantityDelta);
        history.setQuantityAfterChange(product.getQuantity());
        history.setReferenceNote(referenceNote);
        stockHistoryRepository.save(history);
    }
}
