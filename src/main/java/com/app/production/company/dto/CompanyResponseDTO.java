package com.app.production.company.dto;

public record CompanyResponseDTO(Long id,
String name,
String address,
String email,
String phone,
Long customerId,
String customerName) {
}
