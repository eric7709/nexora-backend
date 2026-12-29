package com.app.production.customer.dto;

import com.app.production.customer.enums.CustomerTitle;
import com.app.production.common.SearchCriteria;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class CustomerSearchCriteria extends SearchCriteria {
    private String fullName;
    private String phone;
    private String email;
    private CustomerTitle title;
}
