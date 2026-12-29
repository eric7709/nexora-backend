package com.app.production.delivery.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateDeliveryRequest(
    @NotBlank String address,
    @NotNull LocalDate scheduledDate,
    @NotNull @DecimalMin("0.00") BigDecimal fee
) {}
