package com.app.production.billOfMaterials.services;

import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;

import com.app.production.billOfMaterials.*;
import com.app.production.billOfMaterials.dto.SaveBillOfMaterialsRequest;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaveBillOfMaterials {
    private final BillOfMaterialsRepository repository;
    private final ProductionOrderRepository orders;
    private final NotifyRoles notifyRoles;

    @Transactional
    public BillOfMaterials save(SaveBillOfMaterialsRequest request) {
        ProductionOrder order = orders.findById(request.productionOrderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        if (repository.existsByProductionOrder_Id(order.getId())) {
            throw new BadRequestException("A bill of materials already exists for this order");
        }
        if (order.getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED) {
            throw new BadRequestException("Create the batches before preparing the bill of materials");
        }
        BillOfMaterials bom = new BillOfMaterials();
        bom.setProductionOrder(order);
        bom.setNotes(request.notes());
        request.items().forEach(item -> {
            BillOfMaterialsItem line = new BillOfMaterialsItem();
            line.setBillOfMaterials(bom);
            line.setMaterialName(item.materialName());
            line.setQuantity(item.quantity());
            line.setUnit(item.unit());
            line.setEstimatedUnitCost(item.estimatedUnitCost());
            bom.getItems().add(line);
        });
        BillOfMaterials saved = repository.save(bom);
        order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.BOM_PREPARED);
        notifyRoles.send(new StaffRole[] {StaffRole.PRODUCTION_MANAGER},
            "Bill of materials saved", "A bill of materials has been saved for "
                + "order " + order.getId() + ".", "BOM", saved.getId());
        return saved;
    }
}
