package com.app.production.batch.dto;

import com.app.production.batch.enums.BatchStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateBatchStatusRequest(@NotNull BatchStatus status) {}
