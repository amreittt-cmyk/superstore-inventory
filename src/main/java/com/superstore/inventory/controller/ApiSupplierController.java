package com.superstore.inventory.controller;

import com.superstore.inventory.dto.SupplierRequest;
import com.superstore.inventory.dto.SupplierResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.SupplierService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = {"/api/suppliers", "/suppliers"}, produces = MediaType.APPLICATION_JSON_VALUE)
public class ApiSupplierController {

    private final SupplierService supplierService;
    private final DtoMapperService dtoMapperService;

    public ApiSupplierController(SupplierService supplierService, DtoMapperService dtoMapperService) {
        this.supplierService = supplierService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<SupplierResponse> getSuppliers() {
        return supplierService.findAll().stream().map(dtoMapperService::toSupplierResponse).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<SupplierResponse> createSupplier(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toSupplierResponse(supplierService.create(request)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public SupplierResponse updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        return dtoMapperService.toSupplierResponse(supplierService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
