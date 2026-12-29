package com.app.production.category.services;

import com.app.production.category.*;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class GetCategoryById {
    private final CategoryRepository repo;
    public Category get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }
}
