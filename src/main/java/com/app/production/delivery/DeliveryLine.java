package com.app.production.delivery;

import com.app.production.productionOrder.ProductionOrderItem;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "delivery_lines")
@Getter
@Setter
@NoArgsConstructor
public class DeliveryLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_order_item_id", nullable = false)
    private ProductionOrderItem orderItem;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;
}
