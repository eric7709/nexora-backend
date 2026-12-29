package com.app.production.category;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 120)
    private String name;
    @Column(columnDefinition = "TEXT", nullable = true)
    private String description;
}
