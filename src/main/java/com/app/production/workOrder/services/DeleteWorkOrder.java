package com.app.production.workOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.workOrder.WorkOrderRepository;

@Service
@RequiredArgsConstructor
public class DeleteWorkOrder {
    private final WorkOrderRepository workOrders;
    private final BatchRepository batches;

    @Transactional
    public void delete(Long id) {
        var e = workOrders.findById(id).orElseThrow(() -> new NotFoundException("Work order not found"));
        var own = batches.findByWorkOrder_IdOrderByIdAsc(id);
        if (own.stream().anyMatch(b -> b.getStatus() == BatchStatus.IN_PRODUCTION
            || b.getStatus() == BatchStatus.COMPLETED)) {
            throw new BadRequestException("Production has started, so this work order cannot be deleted.");
        }
        var order = e.getProductionOrder();
        if (order.getOrderStatus().isAfter(com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED)) {
            throw new BadRequestException("This order has moved past batches, so the work order cannot be deleted.");
        }
        order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.ORDER_RECEIVED);
        order.refreshPaymentStatus();
        batches.deleteAll(own);
        batches.flush();
        workOrders.delete(e);
    }
}
