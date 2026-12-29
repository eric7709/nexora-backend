package com.app.production.category.services;

import com.app.production.category.Category;
import com.app.production.category.CategoryRepository;
import com.app.production.category.dto.CategoryRequestDTO;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCategory {
    private final CategoryRepository repo;

    @Transactional
    public Category update(Long id, CategoryRequestDTO d) {
        Category category = repo.findById(id).orElseThrow(() -> new NotFoundException("Category not found"));
        if (repo.existsByNameIgnoreCaseAndIdNot(d.name(), id)) {
            throw new BadRequestException("Category name already exists");
        }
        category.setName(d.name());
        category.setDescription(d.description());
        return category;
    }
}
