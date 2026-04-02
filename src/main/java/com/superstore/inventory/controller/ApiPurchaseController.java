package com.superstore.inventory.controller;

import com.superstore.inventory.dto.PurchaseRequest;
import com.superstore.inventory.dto.PurchaseResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = {"/api/purchases", "/purchases"}, produces = MediaType.APPLICATION_JSON_VALUE)
public class ApiPurchaseController {

    private final PurchaseService purchaseService;
    private final DtoMapperService dtoMapperService;

    public ApiPurchaseController(PurchaseService purchaseService, DtoMapperService dtoMapperService) {
        this.purchaseService = purchaseService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<PurchaseResponse> getPurchases() {
        return purchaseService.findAll().stream().map(dtoMapperService::toPurchaseResponse).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PurchaseResponse> createPurchase(@Valid @RequestBody PurchaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toPurchaseResponse(purchaseService.createPurchase(request)));
    }
}
