package com.app.production.category.utils;

import com.app.production.category.Category;
import com.app.production.category.dto.*;
import org.springframework.stereotype.Component;
@Component
public class CategoryMapper {
    public CategoryResponseDTO response(Category e) {
        return new CategoryResponseDTO(e.getId(), e.getName(), e.getDescription());
    }
    public Category entity(CategoryRequestDTO d) {
        Category e = new Category();
        e.setName(d.name());
        e.setDescription(d.description());
        return e;
    }
}
