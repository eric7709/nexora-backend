package com.app.production.productionOrder.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApproveLowDeposit {
    private final ProductionOrderRepository orders;

    @Transactional
    public ProductionOrder approve(Long id) {
        ProductionOrder order = orders.findById(id)
            .orElseThrow(() -> new NotFoundException("Production order not found: " + id));
        if (order.getOrderStatus() == OrderStatus.REJECTED || order.getAmountPaid().signum() > 0) {
            throw new BadRequestException("Approval only applies before the first payment");
        }
        order.setLowDepositApproved(true);
        return order;
    }
}
