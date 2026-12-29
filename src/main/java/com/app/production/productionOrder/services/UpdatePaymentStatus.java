package com.app.production.productionOrder.services;

import com.app.production.payment.PaymentLedger;
import com.app.production.productionOrder.*;
import com.app.production.productionOrder.dto.*;
import com.app.production.productionOrder.enums.PaymentStatus;
import com.app.production.common.*;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.enums.StaffRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class UpdatePaymentStatus {
    private final ProductionOrderRepository repo;
    private final NotifyRoles notifyRoles;
    private final PaymentLedger ledger;
    @Transactional
    public ProductionOrder update(Long id, UpdatePaymentStatusRequest d) {
        ProductionOrder e = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Production order not found: " + id));
        if (e.getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.REJECTED) {
            throw new BadRequestException("This order was rejected");
        }
        var before = e.getAmountPaid();
        boolean firstPayment = before.signum() == 0;
        if (d.paymentStatus() == PaymentStatus.PENDING) {
            // Otherwise a reset would let the first payment be entered again.
            if (!FirstPaymentRule.isMd()) {
                throw new BadRequestException("Only the MD can reset payments");
            }
            e.setAmountPaid(java.math.BigDecimal.ZERO);
            e.setReceiptUrl(null);
            ledger.resetCustomer(id);
        } else {
            if (d.amount() != null) {
                var paid = e.getAmountPaid().add(d.amount());
                if (paid.compareTo(e.getTotal()) > 0) {
                    throw new BadRequestException("Amount is more than the balance");
                }
                if (firstPayment) FirstPaymentRule.check(e, paid);
                e.setAmountPaid(paid);
            } else if (d.paymentStatus() == PaymentStatus.PAID) {
                e.setAmountPaid(e.getTotal());
            } else if (e.getAmountPaid().signum() <= 0) {
                throw new BadRequestException("Enter the amount received");
            }
            if (d.receiptUrl() != null) e.setReceiptUrl(d.receiptUrl());
        }
        ledger.customer(id, e.getAmountPaid().subtract(before), d.receiptUrl());
        // The amounts decide the status, so a completed balance always reads PAID.
        e.refreshPaymentStatus();
        ProductionOrder saved = repo.save(e);
        notifyRoles.send(
            new StaffRole[] {StaffRole.MD, StaffRole.OPERATIONS},
            "Payment status updated",
            "Payment status for " +
                "order " + saved.getId() +
                " is now " + saved.getPaymentStatus() + ".",
            "PRODUCTION_ORDER",
            saved.getId()
        );
        return saved;
    }
}
