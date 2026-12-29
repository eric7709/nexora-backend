package com.app.production.billOfMaterials.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BillOfMaterialsResponse(
    Long id,
    Long productionOrderId,
    String notes,
    LocalDateTime createdAt,
    List<Item> items
) {
    public record Item(Long id, String materialName, BigDecimal quantity,
                       String unit, BigDecimal estimatedUnitCost) {}
}
