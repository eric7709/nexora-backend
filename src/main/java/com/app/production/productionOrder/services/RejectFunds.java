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

/** Sends a bill of materials back to the production manager, with the reason. */
@Service
@RequiredArgsConstructor
public class RejectFunds {
    private final ProductionOrderRepository orders;
    private final NotifyRoles notifyRoles;

    @Transactional
    public ProductionOrder reject(Long id, String reason) {
        ProductionOrder order = orders.findById(id)
            .orElseThrow(() -> new NotFoundException("Production order not found: " + id));
        if (order.getOrderStatus() != OrderStatus.BOM_SENT_TO_ACCOUNTANT) {
            throw new BadRequestException("This order is not waiting for funds");
        }
        order.setOrderStatus(OrderStatus.BOM_PREPARED);
        order.setFundRejectionReason(reason.trim());
        notifyRoles.send(new StaffRole[] {StaffRole.PRODUCTION_MANAGER}, "Bill of materials rejected",
            "The bill of materials for order " + id + " was rejected: " + reason.trim(), "BOM", id);
        return order;
    }
}
