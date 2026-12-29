package com.app.production.productionOrder.dto;

import java.math.BigDecimal;

public record ProductionOrderItemResponse(
    Long id,
    Long productId,
    String productName,
    BigDecimal quantity,
    BigDecimal pricePerUnit,
    BigDecimal lineTotal
) {}
