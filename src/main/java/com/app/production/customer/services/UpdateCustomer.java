package com.app.production.customer.services;

import com.app.production.customer.Customer;
import com.app.production.customer.CustomerRepository;
import com.app.production.customer.dto.CustomerRequestDTO;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCustomer {
    private final CustomerRepository customers;

    @Transactional
    public Customer update(Long id, CustomerRequestDTO d) {
        var e = customers.findById(id).orElseThrow(() -> new NotFoundException("Customer not found"));
        e.setTitle(d.title());
        e.setFullName(d.fullName());
        e.setPhone(d.phone());
        e.setEmail(d.email());
        return e;
    }
}
