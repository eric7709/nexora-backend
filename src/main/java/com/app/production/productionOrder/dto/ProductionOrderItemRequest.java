package com.app.production.productionOrder.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductionOrderItemRequest(
    @NotNull Long productId,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    /* Optional: defaults to the product's price. */
    @DecimalMin("0.00") BigDecimal pricePerUnit
) {}
