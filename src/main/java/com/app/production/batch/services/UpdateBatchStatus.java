package com.app.production.batch.services;


import com.app.production.batch.*;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.BadRequestException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.enums.StaffRole;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBatchStatus {
    private static final Map<BatchStatus, BatchStatus> NEXT = Map.of(
        BatchStatus.CREATED, BatchStatus.IN_PRODUCTION,
        BatchStatus.IN_PRODUCTION, BatchStatus.COMPLETED
    );
    private final BatchRepository batches;
    private final NotifyRoles notifyRoles;

    @Transactional
    public Batch update(Long id, BatchStatus requested) {
        Batch batch = batches.findById(id).orElseThrow(() ->
            new com.app.production.common.NotFoundException("Batch not found: " + id));
        verifyRole(requested);
        if (requested == BatchStatus.IN_PRODUCTION
            && batch.getProductionOrderItem().getProductionOrder().getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.MATERIALS_PURCHASED
            && batch.getProductionOrderItem().getProductionOrder().getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.PRODUCTION_STARTED) {
            throw new BadRequestException("Materials for this order must be purchased before production starts");
        }
        if (requested == BatchStatus.COMPLETED && batch.getNumberProduced().signum() <= 0) {
            throw new BadRequestException("Record the number produced before completing this batch");
        }
        if (requested == BatchStatus.CANCELLED) {
            if (batch.getStatus() == BatchStatus.COMPLETED) {
                throw new BadRequestException("A completed batch cannot be cancelled");
            }
        } else if (NEXT.get(batch.getStatus()) != requested) {
            throw new BadRequestException("Invalid batch transition from " + batch.getStatus() + " to " + requested);
        }
        if (requested == BatchStatus.CANCELLED) {
        var order = batch.getProductionOrderItem().getProductionOrder();
        boolean otherActive = batches.findByProductionOrderItem_Id(batch.getProductionOrderItem().getId()).stream()
            .anyMatch(b -> !b.getId().equals(batch.getId()) && b.getStatus() != BatchStatus.CANCELLED);
        if (!otherActive && batch.getStatus() != BatchStatus.CANCELLED) {
            if (order.getOrderStatus().isAfter(com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED)) {
                throw new BadRequestException("This order has moved past batches, so its only batch cannot be removed");
            }
            if (order.getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.BATCHES_CREATED) {
                order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.WORK_ORDER_ISSUED);
            }
        }
        }
        batch.setStatus(requested);
        var current = batch.getProductionOrderItem().getProductionOrder();
        if (requested == BatchStatus.IN_PRODUCTION) {
            current.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.PRODUCTION_STARTED);
        } else if (requested == BatchStatus.COMPLETED && batches
                .findByProductionOrderItem_Id(batch.getProductionOrderItem().getId()).stream()
                .allMatch(b -> b.getStatus() == BatchStatus.COMPLETED || b.getStatus() == BatchStatus.CANCELLED)) {
            current.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.PRODUCTION_COMPLETED);
        }
        Batch saved = batches.save(batch);
        notifyNextRole(saved, requested);
        return saved;
    }

    private void verifyRole(BatchStatus status) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean md = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_MD"));
        if (md) return;
        String role = switch (status) {
            case IN_PRODUCTION, COMPLETED -> "ROLE_FACTORY";
            case CANCELLED -> "ROLE_OPERATIONS";
            case CREATED -> "ROLE_OPERATIONS";
        };
        if (authentication.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals(role))) {
            throw new AccessDeniedException("You are not allowed to perform this batch transition");
        }
    }

    private void notifyNextRole(Batch batch, BatchStatus status) {
        StaffRole[] roles = switch (status) {
            case IN_PRODUCTION -> new StaffRole[] {StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER};
            case COMPLETED -> new StaffRole[] {StaffRole.MD, StaffRole.OPERATIONS, StaffRole.DELIVERY};
            case CANCELLED -> new StaffRole[] {StaffRole.MD, StaffRole.OPERATIONS, StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER};
            case CREATED -> new StaffRole[] {StaffRole.PRODUCTION_MANAGER};
        };
        notifyRoles.send(roles, "Batch status updated", "Batch " + batch.getBatchNumber()
            + " is now " + status.name().replace('_', ' ').toLowerCase() + ".", "BATCH", batch.getId());
    }
}
