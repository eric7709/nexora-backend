package com.app.production.productionOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.productionOrder.ProductionOrder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.security.core.context.SecurityContextHolder;

/** The first payment must be at least 70% of the total, unless the MD allows less. */
final class FirstPaymentRule {
    private static final BigDecimal MINIMUM_SHARE = new BigDecimal("0.70");

    private FirstPaymentRule() {}

    static void check(ProductionOrder order, BigDecimal amount) {
        if (Boolean.TRUE.equals(order.getLowDepositApproved()) || isMd()) return;
        require(order, amount);
    }

    /** The 70% minimum with no exemptions, for money entered on a new order. */
    static void require(ProductionOrder order, BigDecimal amount) {
        BigDecimal minimum = order.getTotal().multiply(MINIMUM_SHARE).setScale(2, RoundingMode.UP);
        if (amount.compareTo(minimum) < 0) {
            throw new BadRequestException("The first payment must be at least 70% (" + minimum.toPlainString()
                + "). A lower amount needs the MD's approval.");
        }
    }

    static boolean isMd() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_MD"));
    }
}
