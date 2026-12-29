package com.app.production.salesOrder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Send productId or newProduct. pricePerUnit defaults to the product's price. */
public record ProductLine(
    Long productId,
    @Valid NewProduct newProduct,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    @DecimalMin("0.00") BigDecimal pricePerUnit
) {}
