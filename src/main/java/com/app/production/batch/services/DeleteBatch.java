package com.app.production.batch.services;

import com.app.production.common.BadRequestException;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteBatch {
    private final BatchRepository batches;

    @Transactional
    public void delete(Long id) {
        var e = batches.findById(id).orElseThrow(() -> new NotFoundException("Batch not found"));
        if (e.getStatus() != BatchStatus.CREATED && e.getStatus() != BatchStatus.CANCELLED) {
            throw new BadRequestException("Only a new or cancelled batch can be deleted");
        }
        var order = e.getProductionOrderItem().getProductionOrder();
        boolean otherActive = batches.findByProductionOrderItem_Id(e.getProductionOrderItem().getId()).stream()
            .anyMatch(b -> !b.getId().equals(e.getId()) && b.getStatus() != BatchStatus.CANCELLED);
        if (!otherActive && e.getStatus() != BatchStatus.CANCELLED) {
            if (order.getOrderStatus().isAfter(com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED)) {
                throw new BadRequestException("This order has moved past batches, so its only batch cannot be removed");
            }
            if (order.getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED) {
                order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.WORK_ORDER_ISSUED);
            }
        }
        batches.delete(e);
    }
}
