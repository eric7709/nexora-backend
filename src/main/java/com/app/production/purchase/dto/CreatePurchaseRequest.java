package com.app.production.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreatePurchaseRequest(
    @NotNull Long productionOrderId,
    @NotBlank String materialName,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    @NotBlank String unit,
    @DecimalMin("0.00") BigDecimal estimatedCost
) {}
