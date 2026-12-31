package com.app.production.productionOrder;

import com.app.production.productionOrder.enums.OrderStatus;

import com.app.production.productionOrder.enums.OrderDeliveryStatus;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

import com.app.production.customer.Customer;
import com.app.production.productionOrder.enums.PaymentStatus;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "production_orders")
@Getter
@Setter
@NoArgsConstructor
public class ProductionOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null on orders made before this was added. */
    @Column(updatable = false)
    private java.time.LocalDateTime createdAt;

    /** When each step was first reached; used for response times. */
    @ElementCollection
    @CollectionTable(name = "order_status_times", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "status", length = 40)
    @Column(name = "reached_at")
    private java.util.Map<OrderStatus, java.time.LocalDateTime> statusTimes = new java.util.HashMap<>();

    @PrePersist
    void stampCreated() {
        if (createdAt == null) createdAt = java.time.LocalDateTime.now();
    }

    public void setOrderStatus(OrderStatus status) {
        orderStatus = status;
        statusTimes.putIfAbsent(status, java.time.LocalDateTime.now());
        if (status == OrderStatus.BOM_SENT_TO_ACCOUNTANT) fundRejectionReason = null;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 500)
    private String rejectionReason;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrderStatus orderStatus = OrderStatus.ORDER_RECEIVED;

    @Column(length = 500)
    private String deliveryAddress;

    /** Set by the MD to allow a first payment below 70%. Null on older orders means no. */
    private Boolean lowDepositApproved;

    /** The MD's own customer: work can start with nothing paid. Null on older orders means no. */
    private Boolean mdCustomer;

    /** Link to the receipt for the latest payment. */
    @Column(length = 500)
    private String receiptUrl;

    /** The accountant's proof that material funds were sent. */
    @Column(length = 500)
    private String fundReceiptUrl;

    /** Why the accountant turned down the bill of materials. Cleared when it is sent again. */
    @Column(length = 500)
    private String fundRejectionReason;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderDeliveryStatus deliveryStatus = OrderDeliveryStatus.NOT_DELIVERED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /** The sales person who brought the customer. Null on older orders. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_person_id")
    private com.app.production.staff.Staff salesPerson;

    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ProductionOrderItem> items = new ArrayList<>();

    public void addItem(ProductionOrderItem item) {
        item.setProductionOrder(this);
        items.add(item);
    }

    public void recalculateTotal() {
        total = items.stream()
            .map(ProductionOrderItem::lineTotal)
            .reduce(deliveryFee, BigDecimal::add);
    }

    public void refreshPaymentStatus() {
        paymentStatus = amountPaid.compareTo(total) >= 0
            ? PaymentStatus.PAID
            : amountPaid.signum() > 0 ? PaymentStatus.PART_PAYMENT : PaymentStatus.PENDING;
        boolean received = amountPaid.signum() > 0 || receiptUrl != null || Boolean.TRUE.equals(mdCustomer);
        if (received && orderStatus == OrderStatus.ORDER_RECEIVED) {
            setOrderStatus(OrderStatus.PAYMENT_ACCEPTED);
        } else if (!received && orderStatus == OrderStatus.PAYMENT_ACCEPTED) {
            setOrderStatus(OrderStatus.ORDER_RECEIVED);
        }
    }
}
