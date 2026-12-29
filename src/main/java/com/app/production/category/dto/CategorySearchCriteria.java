package com.app.production.category.dto;

import com.app.production.common.SearchCriteria;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class CategorySearchCriteria extends SearchCriteria {
    private String name;
    private String description;
}
