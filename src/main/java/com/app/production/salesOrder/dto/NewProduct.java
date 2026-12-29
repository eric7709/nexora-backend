package com.app.production.salesOrder.dto;

import com.app.production.product.enums.Measurement;
import com.app.production.product.enums.ProductForm;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record NewProduct(
    @NotBlank String productName,
    Long categoryId,
    @Size(max = 50) String nafdacNumber,
    @NotNull @DecimalMin("0.001") BigDecimal unit,
    @NotNull @DecimalMin("0.00") BigDecimal price,
    @NotNull Measurement measurement,
    ProductForm form
) {}
