package com.app.production.auth.services;

import com.app.production.auth.dto.AuthResponse;
import com.app.production.auth.dto.StaffRegistrationRequest;
import com.app.production.common.BadRequestException;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterStaff {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final CreateAuthResponse createAuthResponse;

    /** Off while testing; turn on when live. */
    @Value("${app.auth.email-passwords:false}")
    private boolean emailPasswords;

    @Value("${app.auth.default-password:Password@123}")
    private String defaultStaffPassword;

    @Transactional
    public AuthResponse execute(StaffRegistrationRequest request) {
        String email = request.email().trim().toLowerCase();

        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("A staff account with this email already exists");
        }

        com.app.production.common.Birthday.check(request.birthMonth(), request.birthDay());

        Staff staff = new Staff();
        staff.setFullName(request.fullName().trim());
        staff.setEmail(email);
        String password = emailPasswords ? randomPassword() : defaultStaffPassword;
        staff.setPassword(passwordEncoder.encode(password));
        // PasswordEmailWorker picks this up, sets the password it emails, and retries if needed.
        if (emailPasswords) staff.setPasswordEmailDueAt(java.time.LocalDateTime.now());
        staff.setRole(request.role());
        staff.setActive(true);
        staff.setBirthMonth(request.birthMonth());
        staff.setBirthDay(request.birthDay());

        Staff saved = staffRepository.save(staff);
        return createAuthResponse.execute(saved);
    }

    static String randomPassword() {
        // Leaves out look-alike characters such as 0/O and 1/l.
        String letters = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        var random = new java.security.SecureRandom();
        var password = new StringBuilder();
        for (int i = 0; i < 14; i++) password.append(letters.charAt(random.nextInt(letters.length())));
        return password.toString();
    }
}
