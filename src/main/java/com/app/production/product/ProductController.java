package com.app.production.product;

import com.app.production.product.services.UpdateProduct;
import com.app.production.product.services.DeleteProduct;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.app.production.common.PageResponse;
import com.app.production.product.dto.ProductRequestDTO;
import com.app.production.product.dto.ProductResponseDTO;
import com.app.production.product.dto.ProductSearchCriteria;
import com.app.production.product.services.CreateProduct;
import com.app.production.product.services.GetProductById;
import com.app.production.product.services.SearchProducts;
import com.app.production.product.utils.ProductMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProduct create;
    private final GetProductById get;
    private final SearchProducts search;
    private final ProductMapper mapper;
    private final UpdateProduct update;
    private final DeleteProduct remove;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO request) {
        return mapper.response(create.create(request));
    }

    @GetMapping
    public PageResponse<ProductResponseDTO> search(ProductSearchCriteria criteria) {
        Page<Product> products = search.search(criteria);
        return PageResponse.of(products, mapper::response);
    }

    @GetMapping("/{id}")
    public ProductResponseDTO get(@PathVariable Long id) {
        return mapper.response(get.get(id));
    }

    @PutMapping("/{id}")
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return mapper.response(update.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        remove.delete(id);
    }
}
