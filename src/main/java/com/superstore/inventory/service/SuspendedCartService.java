package com.superstore.inventory.service;

import com.superstore.inventory.dto.SuspendedCartRequest;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.SuspendedCart;
import com.superstore.inventory.repository.SuspendedCartRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SuspendedCartService {

    private final SuspendedCartRepository suspendedCartRepository;

    public SuspendedCartService(SuspendedCartRepository suspendedCartRepository) {
        this.suspendedCartRepository = suspendedCartRepository;
    }

    public SuspendedCart suspend(SuspendedCartRequest request) {
        SuspendedCart cart = new SuspendedCart();
        cart.setCartCode("SC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        cart.setCustomerName(blankToNull(request.customerName()));
        cart.setCashierName(blankToNull(request.cashierName()));
        cart.setPayloadJson(request.payloadJson());
        cart.setEstimatedTotal(request.estimatedTotal());
        return suspendedCartRepository.save(cart);
    }

    public List<SuspendedCart> findActive() {
        return suspendedCartRepository.findTop10ByResumedFalseOrderByCreatedAtDesc();
    }

    public SuspendedCart resume(Long id) {
        SuspendedCart cart = suspendedCartRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Suspended cart not found: " + id));
        cart.setResumed(true);
        cart.setResumedAt(LocalDateTime.now());
        return suspendedCartRepository.save(cart);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
