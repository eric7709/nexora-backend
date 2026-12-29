package com.app.production.product.services;

import com.app.production.category.CategoryRepository;
import com.app.production.common.NotFoundException;
import com.app.production.company.CompanyRepository;
import com.app.production.product.Product;
import com.app.production.product.ProductRepository;
import com.app.production.product.dto.ProductRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateProduct {
    private final ProductRepository repo;
    private final CompanyRepository companies;
    private final CategoryRepository categories;

    @Transactional
    public Product update(Long id, ProductRequestDTO d) {
        Product product = repo.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        product.setProductName(d.productName());
        product.setCompany(companies.findById(d.companyId())
                .orElseThrow(() -> new NotFoundException("Company not found")));
        product.setCategory(d.categoryId() == null ? null : categories.findById(d.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found")));
        product.setNafdacNumber(d.nafdacNumber() == null || d.nafdacNumber().isBlank() ? null : d.nafdacNumber().trim());
        product.setUnit(d.unit());
        product.setPrice(d.price());
        product.setMeasurement(d.measurement());
        product.setForm(d.form());
        return product;
    }
}
