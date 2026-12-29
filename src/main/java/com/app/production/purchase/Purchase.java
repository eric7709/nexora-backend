package com.app.production.purchase;

import com.app.production.productionOrder.ProductionOrder;

import com.app.production.purchase.enums.PurchaseStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "batch_purchases")
@Getter
@Setter
@NoArgsConstructor
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Column(nullable = false, length = 180)
    private String materialName;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, length = 40)
    private String unit;

    @Column(precision = 19, scale = 2)
    private BigDecimal estimatedCost;

    @Column(precision = 19, scale = 2)
    private BigDecimal actualCost;

    @Column(length = 180)
    private String supplierName;

    private LocalDate purchaseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PurchaseStatus status = PurchaseStatus.REQUESTED;
}
