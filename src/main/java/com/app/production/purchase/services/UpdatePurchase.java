package com.app.production.purchase.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.purchase.*;
import com.app.production.purchase.dto.UpdatePurchaseRequest;
import com.app.production.purchase.enums.PurchaseStatus;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdatePurchase {
    private final PurchaseRepository repository;
    private final NotifyRoles notifyRoles;

    @Transactional
    public Purchase update(Long id, UpdatePurchaseRequest request) {
        Purchase purchase = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Purchase not found"));
        if (purchase.getStatus() == PurchaseStatus.PURCHASED
            && request.status() != PurchaseStatus.PURCHASED) {
            throw new BadRequestException("A completed purchase cannot be moved backwards");
        }
        purchase.setStatus(request.status());
        if (request.supplierName() != null) purchase.setSupplierName(request.supplierName());
        if (request.actualCost() != null) purchase.setActualCost(request.actualCost());
        if (request.purchaseDate() != null) purchase.setPurchaseDate(request.purchaseDate());
        Purchase saved = repository.save(purchase);
        if (request.status() == PurchaseStatus.PURCHASED) {
            notifyRoles.send(new StaffRole[] {StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER},
                "Material purchased", saved.getMaterialName() + " has been purchased for order "
                    + saved.getProductionOrder().getId() + ".", "PRODUCTION_ORDER", saved.getProductionOrder().getId());
        }
        return saved;
    }
}
