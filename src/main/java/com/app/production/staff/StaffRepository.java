package com.app.production.staff;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    java.util.List<Staff> findAllByRoleAndActiveTrue(com.app.production.staff.enums.StaffRole role);
    java.util.List<Staff> findByPasswordEmailDueAtLessThanEqualAndActiveTrue(java.time.LocalDateTime time);
}
