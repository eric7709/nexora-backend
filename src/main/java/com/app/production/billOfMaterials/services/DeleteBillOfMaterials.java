package com.app.production.billOfMaterials.services;

import com.app.production.common.BadRequestException;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteBillOfMaterials {
    private final BillOfMaterialsRepository boms;

    @Transactional
    public void delete(Long id) {
        var e = boms.findById(id).orElseThrow(() -> new NotFoundException("Bill of materials not found"));
        if (e.getProductionOrder().getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.BOM_PREPARED) {
            throw new BadRequestException("This list was already sent to the accountant, so it is locked");
        }
        e.getProductionOrder().setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED);
        boms.delete(e);
    }
}
