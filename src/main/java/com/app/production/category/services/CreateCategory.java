package com.app.production.category.services;

import com.app.production.category.*;
import com.app.production.category.dto.*;
import com.app.production.category.utils.CategoryMapper;
import com.app.production.common.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class CreateCategory {
    private final CategoryRepository repo;
    private final CategoryMapper mapper;
    @Transactional
    public Category create(CategoryRequestDTO d) {
        if (repo.existsByNameIgnoreCase(d.name())) throw new BadRequestException("Category name already exists");
        return repo.save(mapper.entity(d));
    }
}
