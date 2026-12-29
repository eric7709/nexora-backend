package com.app.production.customer.services;

import com.app.production.customer.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class GetCustomerById {
    private final CustomerRepository repo;
    public Customer get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }
}
