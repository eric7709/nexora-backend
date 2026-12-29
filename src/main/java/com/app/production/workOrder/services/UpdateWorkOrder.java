package com.app.production.workOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.workOrder.dto.UpdateWorkOrderRequest;
import com.app.production.workOrder.WorkOrder;
import com.app.production.workOrder.WorkOrderRepository;

@Service
@RequiredArgsConstructor
public class UpdateWorkOrder {
    private final WorkOrderRepository workOrders;
    private final BatchRepository batches;

    @Transactional
    public WorkOrder update(Long id, UpdateWorkOrderRequest d) {
        var e = workOrders.findById(id).orElseThrow(() -> new NotFoundException("Work order not found"));
        if (d.endDate().isBefore(d.startDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        e.setStartDate(d.startDate());
        e.setEndDate(d.endDate());
        for (var batch : batches.findByWorkOrder_IdOrderByIdAsc(id)) {
            if (batch.getStatus() == BatchStatus.COMPLETED || batch.getStatus() == BatchStatus.CANCELLED) continue;
            batch.setProductionStartDate(d.startDate());
            batch.setProductionEndDate(d.endDate());
        }
        return e;
    }
}
