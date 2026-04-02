package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ReturnRequest;
import com.superstore.inventory.dto.ReturnResponse;
import com.superstore.inventory.service.DtoMapperService;
import com.superstore.inventory.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/returns")
public class ApiReturnController {

    private final ReturnService returnService;
    private final DtoMapperService dtoMapperService;

    public ApiReturnController(ReturnService returnService, DtoMapperService dtoMapperService) {
        this.returnService = returnService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<ReturnResponse> getReturns() {
        return returnService.findAll().stream().map(dtoMapperService::toReturnResponse).toList();
    }

    @PostMapping
    public ResponseEntity<ReturnResponse> processReturn(@Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(dtoMapperService.toReturnResponse(returnService.processReturn(request)));
    }
}
