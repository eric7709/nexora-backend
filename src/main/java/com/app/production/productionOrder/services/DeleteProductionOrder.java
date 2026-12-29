package com.app.production.productionOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.delivery.DeliveryRepository;
import com.app.production.common.NotFoundException;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.purchase.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.workOrder.WorkOrderRepository;

@Service
@RequiredArgsConstructor
public class DeleteProductionOrder {
    private final ProductionOrderRepository orders;
    private final WorkOrderRepository workOrders;
    private final BillOfMaterialsRepository boms;
    private final PurchaseRepository purchases;
    private final DeliveryRepository deliveries;

    @Transactional
    public void delete(Long id) {
        var e = orders.findById(id).orElseThrow(() -> new NotFoundException("Production order not found"));
        if (workOrders.existsByProductionOrder_Id(id)
            || boms.existsByProductionOrder_Id(id)
            || !purchases.findByProductionOrder_IdOrderByIdAsc(id).isEmpty()
            || !deliveries.findByProductionOrder_Id(id).isEmpty()) {
            throw new BadRequestException("This order has work, materials or deliveries, so it cannot be deleted.");
        }
        orders.delete(e);
    }
}
