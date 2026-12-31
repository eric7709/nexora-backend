package com.app.production.batch.utils;

import com.app.production.batch.Batch;
import com.app.production.batch.dto.BatchResponse;
import org.springframework.stereotype.Component;

@Component
public class BatchMapper {
    public BatchResponse response(Batch batch) {
        return new BatchResponse(
            batch.getId(),
            batch.getBatchNumber(),
            batch.getProductionOrderItem().getProductionOrder().getId(),
            batch.getProductionOrderItem().getId(),
            batch.getProductionOrderItem().getProduct().getProductName(),
            batch.getProductionOrderItem().getProductionOrder().getCustomer().getFullName(),
            batch.getBatchDate(),
            batch.getQuantity(),
            batch.getNumberProduced(),
            batch.getTotal(),
            batch.getProductionStartDate(),
            batch.getProductionEndDate(),
            batch.getDesign(),
            batch.getStatus(),
            batch.getCreatedBy() == null ? null : batch.getCreatedBy().getId(),
            batch.getAssignedTo() == null ? null : batch.getAssignedTo().getId(),
            batch.getProductionOrderItem().getProductionOrder().getCustomer().getId()
        );
    }
}
