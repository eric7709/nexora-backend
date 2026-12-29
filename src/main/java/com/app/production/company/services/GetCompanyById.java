package com.app.production.company.services;

import com.app.production.company.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class GetCompanyById {
    private final CompanyRepository repo;
    public Company get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Company not found: " + id));
    }
}
