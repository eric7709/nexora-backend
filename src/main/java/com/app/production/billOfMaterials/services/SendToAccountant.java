package com.app.production.billOfMaterials.services;

import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Hands a saved bill of materials to the accountant, in the caller's transaction. */
@Service
@RequiredArgsConstructor
public class SendToAccountant {
    private final NotifyRoles notifyRoles;

    public void send(ProductionOrder order) {
        order.setOrderStatus(OrderStatus.BOM_SENT_TO_ACCOUNTANT);
        // The title is what the frontend uses to open the funds page from the notification.
        notifyRoles.send(new StaffRole[] {StaffRole.ACCOUNTANT}, "BOM sent to accountant",
            "The bill of materials for order " + order.getId() + " is waiting for funds.",
            "PRODUCTION_ORDER", order.getId());
    }
}
