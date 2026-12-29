package com.app.production.auth.dto;

import com.app.production.staff.enums.StaffRole;

public record StaffProfileResponse(
        Long staffId,
        String fullName,
        String email,
        StaffRole role,
        boolean active
) {
}
