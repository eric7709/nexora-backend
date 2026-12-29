package com.app.production.workOrder.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateWorkOrderRequest(
    @NotNull Long productionOrderId,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate
) {}
