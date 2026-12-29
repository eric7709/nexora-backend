package com.app.production.fundRequest;

import com.app.production.staff.Staff;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Money a staff member asks for, such as airtime or a refund. */
@Entity
@Table(name = "fund_requests")
@Getter
@Setter
@NoArgsConstructor
public class FundRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private Staff requester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FundRequestType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(length = 180)
    private String reference;

    /** The requester's own receipt, when they are asking for a refund. */
    @Column(length = 500)
    private String proofUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FundRequestStatus status = FundRequestStatus.PENDING;

    @Column(precision = 19, scale = 2)
    private BigDecimal paidAmount;

    @Column(length = 500)
    private String receiptUrl;

    @Column(length = 500)
    private String rejectionReason;

    private String respondedBy;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime respondedAt;
}
