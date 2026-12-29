package com.app.production.auth.services;

import com.app.production.auth.dto.StaffProfileResponse;
import com.app.production.staff.Staff;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCurrentStaff {

    private final FindActiveStaff findActiveStaff;

    @Transactional(readOnly = true)
    public StaffProfileResponse execute(String email) {
        Staff staff = findActiveStaff.execute(email);

        return new StaffProfileResponse(
                staff.getId(),
                staff.getFullName(),
                staff.getEmail(),
                staff.getRole(),
                staff.isActive()
        );
    }
}
