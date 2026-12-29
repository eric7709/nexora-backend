package com.app.production.workOrder.dto;

import com.app.production.common.SearchCriteria;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderSearchCriteria extends SearchCriteria {
    private Long productionOrderId;
    private LocalDate fromDate;
    private LocalDate toDate;
}
