package com.app.production.productionOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RejectOrder {
    private final ProductionOrderRepository orders;
    private final NotifyRoles notifyRoles;

    @Transactional
    public ProductionOrder reject(Long id, String reason) {
        ProductionOrder order = orders.findById(id)
            .orElseThrow(() -> new NotFoundException("Production order not found: " + id));
        if (order.getOrderStatus() != OrderStatus.ORDER_RECEIVED
                && order.getOrderStatus() != OrderStatus.PAYMENT_ACCEPTED) {
            throw new BadRequestException("Only an order without a work order can be rejected");
        }
        order.setOrderStatus(OrderStatus.REJECTED);
        order.setRejectionReason(reason.trim());
        notifyRoles.send(new StaffRole[] {StaffRole.SALES, StaffRole.OPERATIONS}, "Order rejected",
            "Order " + id + " was rejected.", "PRODUCTION_ORDER", id);
        return order;
    }
}
