package com.app.production.auth.services;

import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import com.app.production.staff.enums.StaffRole;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Sends new staff their password in the background, so adding staff does not wait for mail.
 * The password is made at send time, so it is never stored readable.
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class PasswordEmailWorker {
    private static final int MAX_ATTEMPTS = 5;

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mail;
    private final NotifyRoles notifyRoles;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${spring.mail.username:}")
    private String sender;

    @Scheduled(fixedDelay = 5000)
    public void sendWaiting() {
        LocalDateTime now = LocalDateTime.now();
        for (Staff staff : staffRepository.findByPasswordEmailDueAtLessThanEqualAndActiveTrue(now)) {
            send(staff);
        }
    }

    private void send(Staff staff) {
        String password = RegisterStaff.randomPassword();
        var message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(staff.getEmail());
        message.setSubject("Your Nexora account");
        message.setText("Hello " + staff.getFullName() + ",\n\nSign in at " + frontendUrl + "/login\nEmail: "
            + staff.getEmail() + "\nPassword: " + password + "\n");
        boolean sent = true;
        try {
            mail.send(message);
        } catch (MailException e) {
            sent = false;
            log.warn("Password email to staff {} failed: {}", staff.getId(), e.getMessage());
        }

        // Read again, so an edit made while the mail was sending is not overwritten.
        Staff current = staffRepository.findById(staff.getId()).orElse(null);
        if (current == null) return;
        if (sent) {
            current.setPassword(passwordEncoder.encode(password));
            current.setPasswordEmailDueAt(null);
        } else {
            int attempts = current.getPasswordEmailAttempts() == null ? 1 : current.getPasswordEmailAttempts() + 1;
            current.setPasswordEmailAttempts(attempts);
            current.setPasswordEmailDueAt(attempts < MAX_ATTEMPTS ? LocalDateTime.now().plusMinutes(attempts * 2L) : null);
        }
        staffRepository.save(current);
        if (!sent && current.getPasswordEmailDueAt() == null) {
            notifyRoles.send(new StaffRole[0], "Password email not sent",
                "We could not email " + current.getFullName() + " (" + current.getEmail()
                    + "). Delete the account and add it again.", "STAFF", current.getId());
        }
    }
}
