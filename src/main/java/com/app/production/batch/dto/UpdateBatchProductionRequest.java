package com.app.production.batch.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateBatchProductionRequest(
    @NotNull @DecimalMin("0.00") BigDecimal numberProduced
) {}
