package com.app.production.company.utils;

import com.app.production.company.Company;
import com.app.production.company.dto.*;
import org.springframework.stereotype.Component;
@Component
public class CompanyMapper {
    public CompanyResponseDTO response(Company e) {
        return new CompanyResponseDTO(e.getId(),
        e.getName(),
        e.getAddress(),
        e.getEmail(),
        e.getPhone(),
        e.getCustomer() == null ? null : e.getCustomer().getId(),
        e.getCustomer() == null ? null : e.getCustomer().getFullName());
    }
}
