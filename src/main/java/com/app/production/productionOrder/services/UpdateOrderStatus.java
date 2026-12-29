package com.app.production.productionOrder.services;

import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.purchase.PurchaseRepository;
import com.app.production.purchase.enums.PurchaseStatus;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateOrderStatus {
    private final ProductionOrderRepository orders;
    private final BillOfMaterialsRepository billOfMaterials;
    private final PurchaseRepository purchases;
    private final NotifyRoles notifyRoles;
    private final com.app.production.payment.PaymentLedger ledger;

    @Transactional
    public ProductionOrder update(Long id, OrderStatus requested, String fundReceiptUrl) {
        ProductionOrder order = orders.findById(id)
            .orElseThrow(() -> new NotFoundException("Production order not found: " + id));
        // Only these three steps are set by hand. Each must follow the one before it.
        OrderStatus previous = switch (requested) {
            case BOM_SENT_TO_ACCOUNTANT -> OrderStatus.BOM_PREPARED;
            case PAYMENT_DISBURSED -> OrderStatus.BOM_SENT_TO_ACCOUNTANT;
            case MATERIALS_PURCHASED -> OrderStatus.PAYMENT_DISBURSED;
            default -> throw new BadRequestException("This status is set automatically");
        };
        verifyRole(requested);
        if (order.getOrderStatus() != previous) {
            throw new BadRequestException(
                "Invalid status change from " + order.getOrderStatus() + " to " + requested);
        }
        if (requested == OrderStatus.MATERIALS_PURCHASED) {
            var lines = purchases.findByProductionOrder_IdOrderByIdAsc(id);
            if (lines.isEmpty()
                || lines.stream().anyMatch(line -> line.getStatus() != PurchaseStatus.PURCHASED)) {
                throw new BadRequestException("All materials for this order must be marked as purchased first");
            }
        }
        if (requested == OrderStatus.PAYMENT_DISBURSED) {
            if (fundReceiptUrl == null || !fundReceiptUrl.startsWith("https://")) {
                throw new BadRequestException("Upload the receipt of the money sent before releasing funds");
            }
            order.setFundReceiptUrl(fundReceiptUrl);
            billOfMaterials.findByProductionOrder_Id(id).ifPresent(bom -> ledger.disbursement(id,
                bom.getItems().stream()
                    .filter(i -> i.getEstimatedUnitCost() != null)
                    .map(i -> i.getQuantity().multiply(i.getEstimatedUnitCost()))
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add)
                    .setScale(2, java.math.RoundingMode.HALF_UP),
                fundReceiptUrl, null));
        }
        order.setOrderStatus(requested);
        StaffRole[] roles = switch (requested) {
            case BOM_SENT_TO_ACCOUNTANT -> new StaffRole[] {StaffRole.ACCOUNTANT};
            case PAYMENT_DISBURSED -> new StaffRole[] {StaffRole.PROCUREMENT};
            default -> new StaffRole[] {StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER};
        };
        notifyRoles.send(roles, "Order status updated", "Order " + id + " is now "
            + requested.name().replace('_', ' ').toLowerCase() + ".", "PRODUCTION_ORDER", id);
        return order;
    }

    private void verifyRole(OrderStatus status) {
        String role = switch (status) {
            case PAYMENT_DISBURSED -> "ROLE_ACCOUNTANT";
            case MATERIALS_PURCHASED -> "ROLE_PROCUREMENT";
            default -> "ROLE_PRODUCTION_MANAGER";
        };
        boolean allowed = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals(role) || a.getAuthority().equals("ROLE_MD"));
        if (!allowed) {
            throw new AccessDeniedException("You are not allowed to perform this materials transition");
        }
    }
}
