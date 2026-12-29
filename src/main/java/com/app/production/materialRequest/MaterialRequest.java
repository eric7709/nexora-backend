package com.app.production.materialRequest;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Materials added after the money for the bill of materials was already sent. */
@Entity
@Table(name = "material_requests")
@Getter
@Setter
@NoArgsConstructor
public class MaterialRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MaterialRequestStatus status = MaterialRequestStatus.PENDING;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "material_request_items", joinColumns = @JoinColumn(name = "material_request_id"))
    @OrderColumn(name = "line_number")
    private List<MaterialRequestItem> items = new ArrayList<>();

    @Column(length = 500)
    private String receiptUrl;

    @Column(length = 500)
    private String rejectionReason;

    /** Set once procurement has bought a paid request. */
    private LocalDateTime purchasedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public BigDecimal total() {
        return items.stream()
            .map(i -> i.getQuantity().multiply(i.getEstimatedUnitCost()))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
