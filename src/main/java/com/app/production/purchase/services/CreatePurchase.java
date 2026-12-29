package com.app.production.purchase.services;

import com.app.production.productionOrder.ProductionOrderRepository;

import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.purchase.*;
import com.app.production.purchase.dto.CreatePurchaseRequest;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreatePurchase {
    private final PurchaseRepository repository;
    private final ProductionOrderRepository orders;
    private final NotifyRoles notifyRoles;

    @Transactional
    public Purchase create(CreatePurchaseRequest request) {
        var order = orders.findById(request.productionOrderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        Purchase purchase = new Purchase();
        purchase.setProductionOrder(order);
        purchase.setMaterialName(request.materialName());
        purchase.setQuantity(request.quantity());
        purchase.setUnit(request.unit());
        purchase.setEstimatedCost(request.estimatedCost());
        Purchase saved = repository.save(purchase);
        notifyRoles.send(new StaffRole[] {StaffRole.PROCUREMENT}, "Material purchase requested",
            request.materialName() + " is required for order " + order.getId() + ".",
            "PURCHASE", saved.getId());
        return saved;
    }
}
