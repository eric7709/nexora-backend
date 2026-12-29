package com.app.production.delivery.dto;

import com.app.production.common.SearchCriteria;
import com.app.production.delivery.enums.DeliveryStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverySearchCriteria extends SearchCriteria {
    private Long productionOrderId;
    private DeliveryStatus status;
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal minFee;
    private BigDecimal maxFee;
}
