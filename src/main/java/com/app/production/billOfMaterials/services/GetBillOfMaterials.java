package com.app.production.billOfMaterials.services;

import com.app.production.billOfMaterials.BillOfMaterials;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetBillOfMaterials {
    private final BillOfMaterialsRepository repository;

    public BillOfMaterials getByOrder(Long orderId) {
        return repository.findByProductionOrder_Id(orderId)
            .orElseThrow(() -> new NotFoundException("Bill of materials not found for order: " + orderId));
    }
}
