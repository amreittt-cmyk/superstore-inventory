package com.superstore.inventory.service;

import com.superstore.inventory.model.Customer;
import com.superstore.inventory.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> search(String query) {
        if (query == null || query.isBlank()) {
            return customerRepository.findAll().stream().limit(10).toList();
        }
        return customerRepository.findTop10ByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByNameAsc(query, query);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }
}
