package com.app.production.billOfMaterials;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bill_of_materials_items")
@Getter
@Setter
@NoArgsConstructor
public class BillOfMaterialsItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_of_materials_id", nullable = false)
    private BillOfMaterials billOfMaterials;

    @Column(nullable = false, length = 180)
    private String materialName;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, length = 40)
    private String unit;

    @Column(precision = 19, scale = 2)
    private BigDecimal estimatedUnitCost;
}
