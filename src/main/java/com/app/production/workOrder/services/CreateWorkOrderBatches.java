package com.app.production.workOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.enums.StaffRole;
import com.app.production.workOrder.WorkOrder;
import com.app.production.workOrder.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.staff.StaffRepository;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateWorkOrderBatches {
    private final WorkOrderRepository workOrders;
    private final BatchRepository batches;
    private final StaffRepository staff;
    private final NotifyRoles notifyRoles;

    /** One batch, with its own number, for the order line if it has no active batch. */
    @Transactional
    public WorkOrder create(Long workOrderId) {
        WorkOrder workOrder = workOrders.findById(workOrderId)
            .orElseThrow(() -> new NotFoundException("Work order not found: " + workOrderId));
        if (workOrder.getProductionOrder().getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.WORK_ORDER_ISSUED) {
            throw new BadRequestException("Batches can only be created while the order status is Work order issued");
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        var creator = staff.findByEmailIgnoreCase(email).orElse(null);

        List<Batch> created = new ArrayList<>();
        for (ProductionOrderItem item : workOrder.getProductionOrder().getItems()) {
            List<Batch> active = batches.findByProductionOrderItem_Id(item.getId()).stream()
                .filter(batch -> batch.getStatus() != BatchStatus.CANCELLED)
                .toList();
            if (!active.isEmpty()) {
                // Attach batches that were made without a work order, so they are not left hidden.
                for (Batch existing : active) {
                    if (existing.getWorkOrder() != null) continue;
                    existing.setWorkOrder(workOrder);
                    created.add(batches.save(existing));
                }
                continue;
            }

            Batch batch = new Batch();
            batch.setWorkOrder(workOrder);
            batch.setProductionOrderItem(item);
            batch.setBatchNumber(generateBatchNumber());
            batch.setBatchDate(LocalDate.now());
            batch.setQuantity(item.getQuantity());
            batch.setTotal(item.lineTotal());
            batch.setProductionStartDate(workOrder.getStartDate());
            batch.setProductionEndDate(workOrder.getEndDate());
            batch.setCreatedBy(creator);
            created.add(batches.save(batch));
        }
        if (created.isEmpty()) {
            throw new BadRequestException("This work order already has a batch");
        }
        for (Batch batch : created) {
            notifyRoles.send(new StaffRole[] {StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER},
                "New production batch", "Batch " + batch.getBatchNumber()
                    + " has been created.", "BATCH", batch.getId());
        }
        workOrder.getProductionOrder().setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED);
        return workOrder;
    }

    private String generateBatchNumber() {
        String number;
        do {
            number = "BTH-" + Year.now() + "-" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (batches.existsByBatchNumber(number));
        return number;
    }
}
