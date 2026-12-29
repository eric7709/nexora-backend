package com.app.production.product.services;

import com.app.production.product.*;
import com.app.production.product.dto.*;
import com.app.production.company.*;
import com.app.production.category.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class CreateProduct {
    private final ProductRepository repo;
    private final CompanyRepository companies;
    private final CategoryRepository categories;
    @Transactional
    public Product create(ProductRequestDTO d) {
        Product e = new Product();
        e.setProductName(d.productName());
        e.setCompany(companies.findById(d.companyId()).orElseThrow(() -> new NotFoundException("Company not found")));
        if (d.categoryId() != null) {
            e.setCategory(categories.findById(d.categoryId())
            .orElseThrow(() -> new NotFoundException("Category not found")));
        }
        e.setNafdacNumber(d.nafdacNumber() == null || d.nafdacNumber().isBlank() ? null : d.nafdacNumber().trim());
        e.setUnit(d.unit());
        e.setPrice(d.price());
        e.setMeasurement(d.measurement());
        e.setForm(d.form());
        return repo.save(e);
    }
}
