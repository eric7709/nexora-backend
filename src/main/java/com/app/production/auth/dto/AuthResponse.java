package com.app.production.auth.dto;

import com.app.production.staff.enums.StaffRole;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        Long staffId,
        String fullName,
        String email,
        StaffRole role
) {
}
