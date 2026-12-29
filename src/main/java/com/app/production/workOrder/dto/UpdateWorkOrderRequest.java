package com.app.production.workOrder.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public record UpdateWorkOrderRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate) {}
