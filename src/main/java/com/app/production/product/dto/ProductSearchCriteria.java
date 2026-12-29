package com.app.production.product.dto;

import com.app.production.common.SearchCriteria;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class ProductSearchCriteria extends SearchCriteria {
    private String productName;
    private Long companyId;
    private Long categoryId;
}
