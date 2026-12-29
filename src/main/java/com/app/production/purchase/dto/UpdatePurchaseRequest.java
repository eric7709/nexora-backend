package com.app.production.purchase.dto;

import com.app.production.purchase.enums.PurchaseStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdatePurchaseRequest(
    @NotNull PurchaseStatus status,
    String supplierName,
    BigDecimal actualCost,
    LocalDate purchaseDate
) {}
