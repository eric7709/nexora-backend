package com.app.production.product.services;

import com.app.production.product.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class GetProductById {
    private final ProductRepository repo;
    public Product get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }
}
