package com.app.production.customer;

import com.app.production.customer.enums.CustomerTitle;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private CustomerTitle title;
    @Column(nullable = false, length = 180)
    private String fullName;
    @Column(length = 40)
    private String phone;
    @Column(length = 180)
    private String email;
    /** Birthday without a year; both null when not given. */
    private Integer birthMonth;
    private Integer birthDay;
}
