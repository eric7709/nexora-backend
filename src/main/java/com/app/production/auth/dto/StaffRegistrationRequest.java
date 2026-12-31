package com.app.production.auth.dto;

import com.app.production.staff.enums.StaffRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record StaffRegistrationRequest(
@NotBlank String fullName,
@NotBlank
@Email String email,
@NotNull StaffRole role,
Integer birthMonth,
Integer birthDay) {
}
