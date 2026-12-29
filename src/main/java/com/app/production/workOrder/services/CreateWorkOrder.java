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
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.staff.StaffRepository;
import com.app.production.workOrder.dto.CreateWorkOrderRequest;

@Service
@RequiredArgsConstructor
public class CreateWorkOrder {
    private final WorkOrderRepository workOrders;
    private final ProductionOrderRepository orders;
    private final StaffRepository staff;
    private final NotifyRoles notifyRoles;

    @Transactional
    public WorkOrder create(CreateWorkOrderRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        var order = orders.findById(request.productionOrderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        if (workOrders.existsByProductionOrder_Id(order.getId())) {
            throw new BadRequestException("This production order already has a work order");
        }
        if (order.getOrderStatus() != com.app.production.productionOrder.enums.OrderStatus.PAYMENT_ACCEPTED) {
            throw new BadRequestException("Record a payment before issuing a work order");
        }
        WorkOrder workOrder = new WorkOrder();
        workOrder.setProductionOrder(order);
        workOrder.setStartDate(request.startDate());
        workOrder.setEndDate(request.endDate());
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        staff.findByEmailIgnoreCase(email).ifPresent(workOrder::setCreatedBy);

        WorkOrder saved = workOrders.save(workOrder);
        order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.WORK_ORDER_ISSUED);
        notifyRoles.send(new StaffRole[] {StaffRole.MD, StaffRole.OPERATIONS}, "New work order",
            "A work order for order " + order.getId() + " is waiting for batch numbers.",
            "WORK_ORDER", saved.getId());
        return saved;
    }
}
