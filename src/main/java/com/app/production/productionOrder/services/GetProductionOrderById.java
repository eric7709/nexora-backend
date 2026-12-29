package com.app.production.productionOrder.services;

import com.app.production.productionOrder.*;
import com.app.production.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class GetProductionOrderById {
    private final ProductionOrderRepository repo;
    public ProductionOrder get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Production order not found: " + id));
    }
}
