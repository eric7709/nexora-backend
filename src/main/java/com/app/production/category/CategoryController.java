package com.app.production.category;

import com.app.production.category.services.UpdateCategory;
import com.app.production.category.services.DeleteCategory;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.app.production.category.dto.*;
import com.app.production.category.services.*;
import com.app.production.category.utils.*;
import com.app.production.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CreateCategory create;
    private final GetCategoryById get;
    private final SearchCategories search;
    private final CategoryMapper mapper;
    private final UpdateCategory update;
    private final DeleteCategory remove;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDTO create(
    @Valid @RequestBody CategoryRequestDTO d) {
        return mapper.response(create.create(d));
    }
    @GetMapping
    public PageResponse<CategoryResponseDTO> search(CategorySearchCriteria c) {
        Page<Category> p = search.search(c);
        return PageResponse.of(p, mapper::response);
    }
    @GetMapping("/{id}")
    public CategoryResponseDTO get(
    @PathVariable Long id) {
        return mapper.response(get.get(id));
    }

    @PutMapping("/{id}")
    public CategoryResponseDTO update(@PathVariable Long id, @Valid @RequestBody CategoryRequestDTO request) {
        return mapper.response(update.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        remove.delete(id);
    }
}
