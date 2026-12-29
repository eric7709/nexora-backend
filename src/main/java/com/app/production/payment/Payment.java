package com.app.production.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One movement of money: in from a customer, or out for materials. */
@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(length = 500)
    private String receiptUrl;

    private String recordedBy;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** True for money paid out to a courier. Null otherwise. */
    private Boolean outgoing;

    @Column(length = 180)
    private String courierName;

    /** For a customer's delivery payment, the part that reduced the order balance. */
    @Column(precision = 19, scale = 2)
    private BigDecimal appliedToOrder;

    /** How much of this customer money is inside the order's amount paid. */
    public BigDecimal countedOnOrder() {
        if (type == PaymentType.DISBURSEMENT || Boolean.TRUE.equals(outgoing)) return BigDecimal.ZERO;
        return appliedToOrder != null ? appliedToOrder : amount;
    }

    /** Set when the money was for additional materials. */
    private Long materialRequestId;
}
