package com.superstore.inventory.controller;

import com.superstore.inventory.dto.SaleRequest;
import com.superstore.inventory.dto.SaleResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.SaleService;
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
@RequestMapping(path = {"/api/sales", "/sales"}, produces = MediaType.APPLICATION_JSON_VALUE)
public class ApiSalesController {

    private final SaleService saleService;
    private final DtoMapperService dtoMapperService;

    public ApiSalesController(SaleService saleService, DtoMapperService dtoMapperService) {
        this.saleService = saleService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<SaleResponse> getSales() {
        return saleService.findAll().stream().map(dtoMapperService::toSaleResponse).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SaleResponse> createSale(@Valid @RequestBody SaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toSaleResponse(saleService.createSale(request)));
    }
}
