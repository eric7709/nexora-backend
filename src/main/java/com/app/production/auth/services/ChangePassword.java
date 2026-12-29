package com.app.production.auth.services;

import com.app.production.auth.dto.ChangePasswordRequest;
import com.app.production.common.BadRequestException;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChangePassword {
    private final FindActiveStaff findActiveStaff;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void execute(String email, ChangePasswordRequest request) {
        var staff = findActiveStaff.execute(email);
        if (!passwordEncoder.matches(request.currentPassword(), staff.getPassword())) {
            throw new BadRequestException("Your current password is wrong");
        }
        if (passwordEncoder.matches(request.newPassword(), staff.getPassword())) {
            throw new BadRequestException("Choose a password different from the current one");
        }
        staff.setPassword(passwordEncoder.encode(request.newPassword()));
        staffRepository.save(staff);
    }
}
