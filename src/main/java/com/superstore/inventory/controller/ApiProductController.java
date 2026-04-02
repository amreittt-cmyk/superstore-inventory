package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ProductRequest;
import com.superstore.inventory.dto.ProductResponse;
import com.superstore.inventory.dto.StockHistoryResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = {"/api/products", "/products"}, produces = MediaType.APPLICATION_JSON_VALUE)
public class ApiProductController {

    private final ProductService productService;
    private final DtoMapperService dtoMapperService;

    public ApiProductController(ProductService productService, DtoMapperService dtoMapperService) {
        this.productService = productService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<ProductResponse> getProducts(@RequestParam(required = false) String q) {
        return productService.findAll(q).stream().map(dtoMapperService::toProductResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return dtoMapperService.toProductResponse(productService.getById(id));
    }

    @GetMapping("/lookup")
    public ProductResponse lookupProduct(@RequestParam String code) {
        return dtoMapperService.toProductResponse(productService.lookupByScanCode(code));
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> getLowStockProducts() {
        return productService.findLowStockProducts().stream().map(dtoMapperService::toProductResponse).toList();
    }

    @GetMapping("/stock-history")
    public List<StockHistoryResponse> getStockHistory() {
        return productService.getRecentStockHistory().stream().map(dtoMapperService::toStockHistoryResponse).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toProductResponse(productService.create(request)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return dtoMapperService.toProductResponse(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
