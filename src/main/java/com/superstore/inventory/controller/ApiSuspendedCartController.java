package com.superstore.inventory.controller;

import com.superstore.inventory.dto.SuspendedCartRequest;
import com.superstore.inventory.dto.SuspendedCartResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.SuspendedCartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/suspended-carts")
public class ApiSuspendedCartController {

    private final SuspendedCartService suspendedCartService;
    private final DtoMapperService dtoMapperService;

    public ApiSuspendedCartController(SuspendedCartService suspendedCartService, DtoMapperService dtoMapperService) {
        this.suspendedCartService = suspendedCartService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<SuspendedCartResponse> getSuspendedCarts() {
        return suspendedCartService.findActive().stream().map(dtoMapperService::toSuspendedCartResponse).toList();
    }

    @PostMapping
    public ResponseEntity<SuspendedCartResponse> suspend(@Valid @RequestBody SuspendedCartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toSuspendedCartResponse(suspendedCartService.suspend(request)));
    }

    @PostMapping("/{id}/resume")
    public SuspendedCartResponse resume(@PathVariable Long id) {
        return dtoMapperService.toSuspendedCartResponse(suspendedCartService.resume(id));
    }
}
