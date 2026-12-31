package com.app.production.batch.dto;

import com.app.production.batch.enums.BatchStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BatchResponse(
    Long id,
    String batchNumber,
    Long productionOrderId,
    Long productionOrderItemId,
    String productName,
    String customerName,
    LocalDate batchDate,
    BigDecimal quantity,
    BigDecimal numberProduced,
    BigDecimal total,
    LocalDate productionStartDate,
    LocalDate productionEndDate,
    String design,
    BatchStatus status,
    Long createdById,
    Long assignedToId,
    Long customerId
) {}
