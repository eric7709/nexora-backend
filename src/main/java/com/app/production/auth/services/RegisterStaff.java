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

    private final org.springframework.mail.javamail.JavaMailSender mail;

    /** Off while testing; turn on when live. */
    @Value("${app.auth.email-passwords:false}")
    private boolean emailPasswords;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${spring.mail.username:}")
    private String sender;

    @Value("${app.auth.default-password:Password@123}")
    private String defaultStaffPassword;

    @Transactional
    public AuthResponse execute(StaffRegistrationRequest request) {
        String email = request.email().trim().toLowerCase();

        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("A staff account with this email already exists");
        }

        Staff staff = new Staff();
        staff.setFullName(request.fullName().trim());
        staff.setEmail(email);
        String password = emailPasswords ? randomPassword() : defaultStaffPassword;
        staff.setPassword(passwordEncoder.encode(password));
        staff.setRole(request.role());
        staff.setActive(true);

        Staff saved = staffRepository.save(staff);
        // A failed send undoes the account, so nobody is left without their password.
        if (emailPasswords) send(saved, password);
        return createAuthResponse.execute(saved);
    }

    private void send(Staff staff, String password) {
        var message = new org.springframework.mail.SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(staff.getEmail());
        message.setSubject("Your Nexora account");
        message.setText("Hello " + staff.getFullName() + ",\n\nSign in at " + frontendUrl + "/login\nEmail: "
            + staff.getEmail() + "\nPassword: " + password + "\n");
        try {
            mail.send(message);
        } catch (org.springframework.mail.MailException e) {
            throw new BadRequestException("The password email could not be sent, so the account was not created");
        }
    }

    private static String randomPassword() {
        // Leaves out look-alike characters such as 0/O and 1/l.
        String letters = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        var random = new java.security.SecureRandom();
        var password = new StringBuilder();
        for (int i = 0; i < 14; i++) password.append(letters.charAt(random.nextInt(letters.length())));
        return password.toString();
    }
}
