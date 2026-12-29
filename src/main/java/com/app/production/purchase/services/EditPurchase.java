package com.app.production.purchase.services;

import com.app.production.common.BadRequestException;
import com.app.production.purchase.dto.EditPurchaseRequest;
import com.app.production.common.NotFoundException;
import com.app.production.purchase.Purchase;
import com.app.production.purchase.PurchaseRepository;
import com.app.production.purchase.enums.PurchaseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EditPurchase {
    private final PurchaseRepository purchases;

    @Transactional
    public Purchase update(Long id, EditPurchaseRequest d) {
        var e = purchases.findById(id).orElseThrow(() -> new NotFoundException("Purchase not found"));
        if (e.getStatus() == PurchaseStatus.PURCHASED) {
            throw new BadRequestException("A completed purchase cannot be changed or deleted");
        }
        e.setMaterialName(d.materialName());
        e.setQuantity(d.quantity());
        e.setUnit(d.unit());
        e.setEstimatedCost(d.estimatedCost());
        return e;
    }
}
