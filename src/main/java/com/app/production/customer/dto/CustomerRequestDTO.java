package com.app.production.customer.dto;

import com.app.production.customer.enums.CustomerTitle;
import jakarta.validation.constraints.NotBlank;
public record CustomerRequestDTO(CustomerTitle title,
@NotBlank String fullName, String phone, String email,
Integer birthMonth, Integer birthDay) {
}
