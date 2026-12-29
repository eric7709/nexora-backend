package com.app.production.materialPrice;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "material_prices")
@Getter
@Setter
@NoArgsConstructor
public class MaterialPrice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 180)
    private String name;
    @Column(nullable = false, length = 30)
    private String unit;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitCost;
}
