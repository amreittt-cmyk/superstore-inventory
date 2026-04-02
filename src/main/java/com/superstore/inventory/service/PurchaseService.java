package com.superstore.inventory.service;

import com.superstore.inventory.dto.PurchaseItemRequest;
import com.superstore.inventory.dto.PurchaseRequest;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Purchase;
import com.superstore.inventory.model.PurchaseItem;
import com.superstore.inventory.model.StockChangeType;
import com.superstore.inventory.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final ProductService productService;

    public PurchaseService(PurchaseRepository purchaseRepository, ProductService productService) {
        this.purchaseRepository = purchaseRepository;
        this.productService = productService;
    }

    public List<Purchase> findAll() {
        return purchaseRepository.findAll();
    }

    @Transactional
    public Purchase createPurchase(PurchaseRequest request) {
        Purchase purchase = new Purchase();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PurchaseItemRequest itemRequest : request.items()) {
            Product product = productService.getById(itemRequest.productId());

            PurchaseItem item = new PurchaseItem();
            item.setPurchase(purchase);
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setCost(itemRequest.cost());
            purchase.getItems().add(item);

            totalAmount = totalAmount.add(itemRequest.cost().multiply(itemRequest.quantity()));
            productService.adjustStock(product, itemRequest.quantity(), StockChangeType.PURCHASE, "Purchase recorded");
        }

        purchase.setTotalAmount(totalAmount);
        purchase.setPurchaseDate(LocalDateTime.now());
        return purchaseRepository.save(purchase);
    }
}
