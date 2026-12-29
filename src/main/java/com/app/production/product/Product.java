package com.app.production.product;

import com.app.production.category.Category;
import com.app.production.company.Company;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 180)
    private String productName;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(length = 50)
    private String nafdacNumber;

    @Column(nullable = false)
    private java.math.BigDecimal unit;

    @Column(nullable = false, precision = 19, scale = 2)
    private java.math.BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private com.app.production.product.enums.Measurement measurement;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private com.app.production.product.enums.ProductForm form;
}
