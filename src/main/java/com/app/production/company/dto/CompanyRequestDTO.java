package com.app.production.company.dto;

import jakarta.validation.constraints.NotBlank;
public record CompanyRequestDTO(
@NotBlank String name, String address, String email, String phone, Long customerId) {
}
