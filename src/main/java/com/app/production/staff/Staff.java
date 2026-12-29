package com.app.production.staff;

import com.app.production.staff.enums.StaffRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name = "staff", uniqueConstraints = {
    @UniqueConstraint(name = "uk_staff_email", columnNames = "email")
}
)
@Getter
@Setter
@NoArgsConstructor
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 180)
    private String fullName;
    @Column(nullable = false, unique = true, length = 180)
    private String email;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private StaffRole role;
    @Column(nullable = false)
    private boolean active = true;
}
