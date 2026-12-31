package com.app.production.productionOrder.utils;

import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.productionOrder.dto.ProductionOrderItemResponse;

import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.dto.ProductionOrderResponseDTO;
import org.springframework.stereotype.Component;

@Component
@lombok.RequiredArgsConstructor
public class ProductionOrderMapper {
    private final com.app.production.workOrder.WorkOrderRepository workOrders;

    public ProductionOrderResponseDTO response(ProductionOrder order) {
        var work = workOrders.findByProductionOrder_Id(order.getId());
        return new ProductionOrderResponseDTO(
            order.getId(),
            order.getPaymentStatus(),
            order.getAmountPaid(),
            order.getTotal(),
            order.getDeliveryFee(),
            order.getTotal().subtract(order.getAmountPaid()),
            order.getDeliveryStatus(),
            order.getDeliveryAddress(),
            order.getCustomer().getId(),
            order.getCustomer().getFullName(),
            order.getItems().stream().map(this::item).toList(),
            order.getReceiptUrl(),
            order.getFundReceiptUrl(),
            order.getOrderStatus(),
            work.map(w -> w.getStartDate()).orElse(null),
            work.map(w -> w.getEndDate()).orElse(null),
            order.getRejectionReason(),
            Boolean.TRUE.equals(order.getLowDepositApproved()),
            order.getSalesPerson() == null ? null : order.getSalesPerson().getFullName(),
            Boolean.TRUE.equals(order.getMdCustomer()),
            order.getFundRejectionReason()
        );
    }

    private ProductionOrderItemResponse item(ProductionOrderItem item) {
        var product = item.getProduct();
        return new ProductionOrderItemResponse(
            item.getId(),
            product.getId(),
            product.getProductName(),
            item.getQuantity(),
            item.getPricePerUnit(),
            item.lineTotal()
        );
    }
}
