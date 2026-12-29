package com.app.production.auth.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FindActiveStaff {

    private final StaffRepository staffRepository;

    public Staff execute(String email) {
        Staff staff = staffRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Staff account not found"));

        if (!staff.isActive()) {
            throw new BadRequestException("This staff account is inactive");
        }

        return staff;
    }
}
