package com.app.production.customer.services;

import com.app.production.customer.*;
import com.app.production.customer.dto.*;
import com.app.production.customer.utils.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class CreateCustomer {
    private final CustomerRepository repo;
    private final CustomerMapper mapper;
    public Customer create(CustomerRequestDTO d) {
        return repo.save(mapper.entity(d));
    }
}
