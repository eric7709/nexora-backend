package com.app.production.salesOrder.dto;

import jakarta.validation.constraints.NotBlank;

public record NewCompany(@NotBlank String name, String address, String email, String phone) {}
