package com.app.production.batch.dto;

import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.SearchCriteria;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchSearchCriteria extends SearchCriteria {
    private String batchNumber;
    private String customerName;
    private String phone;
    private String productName;
    private BatchStatus status;
    private Long productionOrderId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal exactTotal;
    private BigDecimal minTotal;
    private BigDecimal maxTotal;
    private BigDecimal exactQuantity;
    private BigDecimal minQuantity;
    private BigDecimal maxQuantity;
    private BigDecimal minNumberProduced;
    private BigDecimal maxNumberProduced;
}
