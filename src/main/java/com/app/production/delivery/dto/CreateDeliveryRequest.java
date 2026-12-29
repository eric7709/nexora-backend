package com.app.production.delivery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateDeliveryRequest(
    @NotNull Long productionOrderId,
    @NotBlank String address,
    @NotNull LocalDate scheduledDate,
    @NotNull @DecimalMin("0.00") BigDecimal fee,
    @NotEmpty List<@NotNull @Valid Line> lines
) {
    public record Line(@NotNull Long orderItemId, @NotNull @DecimalMin("0.001") BigDecimal quantity) {}
}
