package com.app.production.productionOrder.services;

import com.app.production.common.BadRequestException;
import java.util.List;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.common.NotFoundException;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.dto.ProductionOrderItemRequest;
import com.app.production.productionOrder.ProductionOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.productionOrder.dto.UpdateProductionOrderRequest;
import com.app.production.workOrder.WorkOrderRepository;

@Service
@RequiredArgsConstructor
public class UpdateProductionOrder {
    private final ProductionOrderRepository orders;
    private final WorkOrderRepository workOrders;

    @Transactional
    public ProductionOrder update(Long id, UpdateProductionOrderRequest d) {
        var order = orders.findById(id).orElseThrow(() -> new NotFoundException("Production order not found"));
        if (d.deliveryAddress() != null) order.setDeliveryAddress(d.deliveryAddress());
        if (d.items() != null) replaceItems(order, d.items());
        // Money is only recorded through the payment endpoint, which applies the 70% rule.
        if (d.amountPaid() != null && d.amountPaid().compareTo(order.getAmountPaid()) != 0) {
            throw new BadRequestException("Record payments on the payment page");
        }
        order.recalculateTotal();
        if (order.getAmountPaid().compareTo(order.getTotal()) > 0) {
            throw new BadRequestException("Amount paid cannot exceed total");
        }
        order.refreshPaymentStatus();
        return order;
    }

    private void replaceItems(ProductionOrder order, List<ProductionOrderItemRequest> requested) {
        if (order.getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.REJECTED || order.getOrderStatus().isAfter(OrderStatus.PAYMENT_ACCEPTED) || workOrders.existsByProductionOrder_Id(order.getId())) {
            throw new BadRequestException("Items cannot change once work has started on this order");
        }
        if (requested.size() != 1) {
            throw new BadRequestException("An order takes one product");
        }
        var line = requested.get(0);
        var item = order.getItems().get(0);
        if (!item.getProduct().getId().equals(line.productId())) {
            throw new BadRequestException("A different product needs its own order");
        }
        item.setQuantity(line.quantity());
        if (line.pricePerUnit() != null) item.setPricePerUnit(line.pricePerUnit());
    }
}
