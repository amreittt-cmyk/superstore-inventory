package com.superstore.inventory.controller;

import com.superstore.inventory.dto.CustomerResponse;
import com.superstore.inventory.service.CustomerService;
import com.superstore.inventory.service.DtoMapperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class ApiCustomerController {

    private final CustomerService customerService;
    private final DtoMapperService dtoMapperService;

    public ApiCustomerController(CustomerService customerService, DtoMapperService dtoMapperService) {
        this.customerService = customerService;
        this.dtoMapperService = dtoMapperService;
    }

    @GetMapping
    public List<CustomerResponse> searchCustomers(@RequestParam(required = false) String q) {
        return customerService.search(q).stream().map(dtoMapperService::toCustomerResponse).toList();
    }
}
