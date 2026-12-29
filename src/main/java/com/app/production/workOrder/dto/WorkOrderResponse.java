package com.app.production.workOrder.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record WorkOrderResponse(
    Long id, Long productionOrderId, LocalDate startDate, LocalDate endDate, List<Batch> batches
) {
    public record Batch(Long id, String batchNumber, String productName, BigDecimal quantity) {}
}
