package com.app.production.staff;

import com.app.production.staff.enums.StaffRole;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.production.common.BadRequestException;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {
    private final StaffRepository staff;
    private final com.app.production.notification.NotificationRepository notifications;

    public record Member(Long id, String fullName, String email, StaffRole role, boolean active,
                         Integer birthMonth, Integer birthDay) {}

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('MD')")
    public List<Member> list() {
        return staff.findAll().stream().map(s -> new Member(s.getId(), s.getFullName(), s.getEmail(), s.getRole(), s.isActive(),
            s.getBirthMonth(), s.getBirthDay())).toList();
    }

    public record Change(String fullName, String email, StaffRole role, Boolean active,
                         Integer birthMonth, Integer birthDay) {}

    @org.springframework.web.bind.annotation.PatchMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('MD')")
    @org.springframework.transaction.annotation.Transactional
    public void update(@org.springframework.web.bind.annotation.PathVariable Long id,
                       @org.springframework.web.bind.annotation.RequestBody Change change, java.security.Principal me) {
        Staff member = find(id);
        boolean losesAccess = Boolean.FALSE.equals(change.active())
            || (change.role() != null && change.role() != member.getRole());
        if (losesAccess && member.getEmail().equalsIgnoreCase(me.getName())) {
            throw new BadRequestException("You cannot deactivate yourself or change your own role");
        }
        if (change.fullName() != null && !change.fullName().isBlank()) member.setFullName(change.fullName().trim());
        if (change.email() != null && !change.email().isBlank()) {
            String email = change.email().trim().toLowerCase();
            if (!email.equalsIgnoreCase(member.getEmail())) {
                if (member.getEmail().equalsIgnoreCase(me.getName())) {
                    throw new BadRequestException("Ask another MD to change your email");
                }
                if (staff.existsByEmailIgnoreCase(email)) throw new BadRequestException("That email is already used");
                member.setEmail(email);
            }
        }
        if (change.role() != null) member.setRole(change.role());
        if (change.active() != null) member.setActive(change.active());
        // Left out: unchanged. Both zero: remove the birthday.
        if (change.birthMonth() != null || change.birthDay() != null) {
            boolean clear = Integer.valueOf(0).equals(change.birthMonth()) && Integer.valueOf(0).equals(change.birthDay());
            if (!clear) com.app.production.common.Birthday.check(change.birthMonth(), change.birthDay());
            member.setBirthMonth(clear ? null : change.birthMonth());
            member.setBirthDay(clear ? null : change.birthDay());
        }
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('MD')")
    @org.springframework.transaction.annotation.Transactional
    public void delete(@org.springframework.web.bind.annotation.PathVariable Long id, java.security.Principal me) {
        Staff member = find(id);
        if (member.getEmail().equalsIgnoreCase(me.getName())) {
            throw new BadRequestException("You cannot delete your own account");
        }
        try {
            notifications.deleteAll(notifications.findAllByRecipient(member));
            staff.delete(member);
            staff.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new BadRequestException("This person has records in the system. Deactivate the account instead");
        }
    }

    private Staff find(Long id) {
        return staff.findById(id).orElseThrow(() -> new BadRequestException("Staff not found"));
    }

    public record SalesPerson(Long id, String fullName) {}

    @GetMapping("/sales")
    public List<SalesPerson> sales() {
        return staff.findAllByRoleAndActiveTrue(StaffRole.SALES).stream()
            .map(s -> new SalesPerson(s.getId(), s.getFullName()))
            .toList();
    }
}
