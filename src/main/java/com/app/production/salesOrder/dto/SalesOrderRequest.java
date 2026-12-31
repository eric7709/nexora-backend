package com.app.production.salesOrder.dto;

import com.app.production.customer.dto.CustomerRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Send customerId or newCustomer, and companyId or newCompany. */
public record SalesOrderRequest(
    Long salesPersonId,
    Long customerId,
    @Valid CustomerRequestDTO newCustomer,
    Long companyId,
    @Valid NewCompany newCompany,
    @NotNull @Valid ProductLine product,
    @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
    @jakarta.validation.constraints.Size(max = 500)
    @jakarta.validation.constraints.Pattern(regexp = "^https://.+", message = "Receipt URL must be https")
    String receiptUrl,
    Boolean mdCustomer,
    @jakarta.validation.constraints.Size(max = 500) String deliveryAddress
) {}
