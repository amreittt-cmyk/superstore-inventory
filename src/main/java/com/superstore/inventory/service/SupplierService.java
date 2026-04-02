package com.superstore.inventory.service;

import com.superstore.inventory.dto.SupplierRequest;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.Supplier;
import com.superstore.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public Supplier getById(Long id) {
        return supplierRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
    }

    public Supplier create(SupplierRequest request) {
        Supplier supplier = new Supplier();
        supplier.setName(request.name());
        supplier.setContact(request.contact());
        supplier.setAddress(request.address());
        return supplierRepository.save(supplier);
    }

    public Supplier update(Long id, SupplierRequest request) {
        Supplier supplier = getById(id);
        supplier.setName(request.name());
        supplier.setContact(request.contact());
        supplier.setAddress(request.address());
        return supplierRepository.save(supplier);
    }

    public void delete(Long id) {
        supplierRepository.delete(getById(id));
    }
}
