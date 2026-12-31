package com.app.production.productionOrder.dto;


import com.app.production.productionOrder.enums.OrderDeliveryStatus;
import java.util.List;

import com.app.production.productionOrder.enums.PaymentStatus;
import java.math.BigDecimal;

public record ProductionOrderResponseDTO(
    Long id,
    PaymentStatus paymentStatus,
    BigDecimal amountPaid,
    BigDecimal total,
    BigDecimal deliveryFee,
    BigDecimal balance,
    OrderDeliveryStatus deliveryStatus,
    String deliveryAddress,
    Long customerId,
    String customerName,
    List<ProductionOrderItemResponse> items,
    String receiptUrl,
    String fundReceiptUrl,
    com.app.production.productionOrder.enums.OrderStatus orderStatus,
    java.time.LocalDate productionStartDate,
    java.time.LocalDate productionEndDate,
    String rejectionReason,
    boolean lowDepositApproved,
    String salesPersonName,
    boolean mdCustomer,
    String fundRejectionReason
) {}
