package com.app.production.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record ProductRequestDTO(
@NotBlank String productName,
@NotNull Long companyId, Long categoryId,
    @jakarta.validation.constraints.Size(max = 50) String nafdacNumber,
    @NotNull @jakarta.validation.constraints.DecimalMin("0.001") java.math.BigDecimal unit,
    @NotNull @jakarta.validation.constraints.DecimalMin("0.00") java.math.BigDecimal price,
    @NotNull com.app.production.product.enums.Measurement measurement,
    com.app.production.product.enums.ProductForm form) {
}
