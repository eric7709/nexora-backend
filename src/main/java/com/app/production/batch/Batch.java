package com.app.production.batch;

import com.app.production.batch.enums.BatchStatus;
import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.staff.Staff;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "production_batches", uniqueConstraints = @UniqueConstraint(
    name = "uk_batch_number", columnNames = "batch_number"
))
@Getter
@Setter
@NoArgsConstructor
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "batch_number", nullable = false, unique = true, length = 60)
    private String batchNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_order_item_id", nullable = false)
    private ProductionOrderItem productionOrderItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_order_id")
    private com.app.production.workOrder.WorkOrder workOrder;

    @Column(nullable = false)
    private LocalDate batchDate;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal numberProduced = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    private LocalDate productionStartDate;
    private LocalDate productionEndDate;

    @Column(length = 500)
    private String design;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private BatchStatus status = BatchStatus.CREATED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private Staff createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private Staff assignedTo;

    @PrePersist
    @PreUpdate
    void calculateTotal() {
        if (quantity != null && productionOrderItem != null
            && productionOrderItem.getPricePerUnit() != null) {
            total = quantity.multiply(productionOrderItem.getPricePerUnit());
        }
        if (numberProduced == null) {
            numberProduced = BigDecimal.ZERO;
        }
    }
}
