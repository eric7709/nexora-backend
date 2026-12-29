package com.app.production.company.dto;

import com.app.production.common.SearchCriteria;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class CompanySearchCriteria extends SearchCriteria {
    private String name;
    private String address;
    private String email;
    private String phone;
    private Long customerId;
}
