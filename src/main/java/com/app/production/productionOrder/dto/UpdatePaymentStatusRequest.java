package com.app.production.productionOrder.dto;

import com.app.production.productionOrder.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
public record UpdatePaymentStatusRequest(
@NotNull PaymentStatus paymentStatus,
/* The money received now. Required for the first part payment. */
@jakarta.validation.constraints.DecimalMin("0.01") java.math.BigDecimal amount,
@jakarta.validation.constraints.Size(max = 500)
@jakarta.validation.constraints.Pattern(regexp = "^https?://.+", message = "Receipt URL must start with http or https")
String receiptUrl) {
}
