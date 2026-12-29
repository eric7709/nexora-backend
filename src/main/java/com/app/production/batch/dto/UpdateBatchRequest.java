package com.app.production.batch.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public record UpdateBatchRequest(
    @NotNull LocalDate batchDate,
    LocalDate productionStartDate,
    LocalDate productionEndDate,
    Long assignedToId
) {}
