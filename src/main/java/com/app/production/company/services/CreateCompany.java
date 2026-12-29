package com.app.production.company.services;

import com.app.production.company.*;
import com.app.production.company.dto.*;
import com.app.production.customer.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class CreateCompany {
    private final CompanyRepository repo;
    private final CustomerRepository customers;
    @Transactional
    public Company create(CompanyRequestDTO d) {
        Company e = new Company();
        e.setName(d.name());
        e.setAddress(d.address());
        e.setEmail(d.email());
        e.setPhone(d.phone());
        if (d.customerId() != null) {
            e.setCustomer(customers.findById(d.customerId())
            .orElseThrow(() -> new NotFoundException("Customer not found")));
        }
        return repo.save(e);
    }
}
