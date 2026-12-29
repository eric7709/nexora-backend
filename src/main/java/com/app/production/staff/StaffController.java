package com.app.production.staff;

import com.app.production.staff.enums.StaffRole;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {
    private final StaffRepository staff;

    public record Member(Long id, String fullName, String email, StaffRole role) {}

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('MD')")
    public List<Member> list() {
        return staff.findAll().stream().map(s -> new Member(s.getId(), s.getFullName(), s.getEmail(), s.getRole())).toList();
    }

    public record SalesPerson(Long id, String fullName) {}

    @GetMapping("/sales")
    public List<SalesPerson> sales() {
        return staff.findAllByRoleAndActiveTrue(StaffRole.SALES).stream()
            .map(s -> new SalesPerson(s.getId(), s.getFullName()))
            .toList();
    }
}
