package com.app.production.productionOrder;

import com.app.production.product.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "production_order_items", uniqueConstraints = @UniqueConstraint(
    name = "uk_order_product", columnNames = {"production_order_id", "product_id"}
))
@Getter
@Setter
@NoArgsConstructor
public class ProductionOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    /** Copied at order time, so later price-list changes do not alter old orders. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal pricePerUnit;

    public BigDecimal lineTotal() {
        return quantity.multiply(pricePerUnit).setScale(2, RoundingMode.HALF_UP);
    }
}
