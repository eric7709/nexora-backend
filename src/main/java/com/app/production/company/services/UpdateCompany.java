package com.app.production.company.services;

import com.app.production.common.*;
import com.app.production.company.*;
import com.app.production.company.dto.CompanyRequestDTO;
import com.app.production.customer.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCompany {
    private final CompanyRepository repo;
    private final CustomerRepository customers;

    @Transactional
    public Company update(Long id, CompanyRequestDTO d) {
        Company e = repo.findById(id).orElseThrow(() -> new NotFoundException("Company not found"));
        e.setName(d.name());
        e.setAddress(d.address());
        e.setEmail(d.email());
        e.setPhone(d.phone());
        e.setCustomer(d.customerId() == null ? null : customers.findById(d.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not found")));
        return e;
    }
}
