package com.app.production.billOfMaterials.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.util.List;

public record SaveBillOfMaterialsRequest(
    @NotNull Long productionOrderId,
    String notes,
    @NotEmpty List<@Valid Item> items
) {
    public record Item(
        @NotBlank String materialName,
        @NotNull @DecimalMin("0.001") BigDecimal quantity,
        @NotBlank String unit,
        @DecimalMin("0.00") BigDecimal estimatedUnitCost
    ) {}
}
