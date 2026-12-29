package com.app.production.productionOrder.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import java.util.List;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;

public record UpdateProductionOrderRequest(
    String deliveryAddress,
    @DecimalMin("0.00") BigDecimal amountPaid,
    @jakarta.validation.constraints.Size(max = 1, message = "An order takes one product") List<@NotNull @Valid ProductionOrderItemRequest> items
) {}
