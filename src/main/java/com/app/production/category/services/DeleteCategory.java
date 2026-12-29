package com.app.production.category.services;

import com.app.production.category.CategoryRepository;
import com.app.production.common.NotFoundException;
import com.app.production.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteCategory {
    private final CategoryRepository repo;
    private final ProductRepository products;

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Category not found");
        // Category is optional on a product, so those products stay and lose the category.
        products.findByCategory_Id(id).forEach(product -> product.setCategory(null));
        repo.deleteById(id);
    }
}
