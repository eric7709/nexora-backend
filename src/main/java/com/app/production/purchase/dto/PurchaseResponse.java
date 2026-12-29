package com.app.production.purchase.dto;

import com.app.production.purchase.enums.PurchaseStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseResponse(Long id, Long productionOrderId, String materialName,
    BigDecimal quantity, String unit, BigDecimal estimatedCost, BigDecimal actualCost,
    String supplierName, LocalDate purchaseDate, PurchaseStatus status) {}
