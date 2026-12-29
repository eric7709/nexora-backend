package com.app.production.productionOrder.dto;

import com.app.production.productionOrder.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
    @NotNull OrderStatus orderStatus,
    @jakarta.validation.constraints.Size(max = 500) String fundReceiptUrl
) {}
