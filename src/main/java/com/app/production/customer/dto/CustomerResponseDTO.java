package com.app.production.customer.dto;

import com.app.production.customer.enums.CustomerTitle;
public record CustomerResponseDTO(Long id, CustomerTitle title, String fullName, String phone,
    String email, Integer birthMonth, Integer birthDay) {
}
