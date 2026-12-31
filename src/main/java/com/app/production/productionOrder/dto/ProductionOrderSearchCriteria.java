package com.app.production.productionOrder.dto;

import com.app.production.common.SearchCriteria;
import com.app.production.productionOrder.enums.PaymentStatus;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductionOrderSearchCriteria extends SearchCriteria {
    private PaymentStatus paymentStatus;
    private com.app.production.productionOrder.enums.OrderStatus orderStatus;
    private com.app.production.productionOrder.enums.OrderDeliveryStatus deliveryStatus;
    private boolean excludeRejected;
    /** Lists orders still waiting for a work order before all others. */
    private boolean awaitingWorkOrderFirst;
    /** Orders with customer money recorded between these dates. */
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    private java.time.LocalDate paidFrom;
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    private java.time.LocalDate paidTo;
    private Long productId;
    private Long customerId;
    private BigDecimal exactTotal;
    private BigDecimal minTotal;
    private BigDecimal maxTotal;
    private BigDecimal exactPricePerUnit;
    private BigDecimal minPricePerUnit;
    private BigDecimal maxPricePerUnit;
}
