package com.app.production.purchase.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EditPurchaseRequest(
    @NotBlank String materialName,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    @NotBlank String unit,
    @DecimalMin("0.00") BigDecimal estimatedCost
) {}
