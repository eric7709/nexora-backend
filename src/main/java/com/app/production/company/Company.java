package com.app.production.company;

import com.app.production.customer.Customer;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 180)
    private String name;
    @Column(length = 255)
    private String address;
    @Column(length = 180)
    private String email;
    @Column(length = 40)
    private String phone;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
