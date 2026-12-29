package com.app.production.product.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.product.ProductRepository;
import com.app.production.productionOrder.ProductionOrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteProduct {
    private final ProductRepository repo;
    private final ProductionOrderItemRepository orderItems;

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Product not found");
        if (orderItems.existsByProduct_Id(id)) {
            throw new BadRequestException("This product is on a production order, so it cannot be deleted.");
        }
        repo.deleteById(id);
    }
}
