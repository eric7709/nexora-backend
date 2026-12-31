package com.app.production.product.utils;

import com.app.production.product.Product;
import com.app.production.product.dto.*;
import org.springframework.stereotype.Component;
@Component
public class ProductMapper {
    public ProductResponseDTO response(Product e) {
        return new ProductResponseDTO(e.getId(),
        e.getProductName(),
        e.getCompany().getId(),
        e.getCompany().getName(),
        e.getCompany().getCustomer() == null ? null : e.getCompany().getCustomer().getFullName(),
        e.getCategory() == null ? null : e.getCategory().getId(),
        e.getCategory() == null ? null : e.getCategory().getName(),
        e.getNafdacNumber(), e.getUnit(), e.getPrice(), e.getMeasurement(), e.getForm(),
        e.getCompany().getCustomer() == null ? null : e.getCompany().getCustomer().getId());
    }
}
