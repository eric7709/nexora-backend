package com.app.production.productionOrder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ProductionOrderRequestDTO(
    @NotEmpty @jakarta.validation.constraints.Size(max = 1, message = "An order takes one product") List<@NotNull @Valid ProductionOrderItemRequest> items,
    @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
    String deliveryAddress,
    @NotNull Long customerId
) {}
