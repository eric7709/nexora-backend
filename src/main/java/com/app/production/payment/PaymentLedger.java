package com.app.production.payment;

import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentLedger {
    private final PaymentRepository payments;
    private final StaffRepository staff;

    public void customer(Long orderId, BigDecimal amount, String receiptUrl) {
        record(orderId, PaymentType.CUSTOMER, amount, receiptUrl, null);
    }

    /** Delivery money from a customer so far. */
    public BigDecimal deliveryReceived(Long orderId) {
        return payments.findByOrderIdAndType(orderId, PaymentType.DELIVERY).stream()
            .filter(p -> !Boolean.TRUE.equals(p.getOutgoing()))
            .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void delivery(Long orderId, BigDecimal amount, String receiptUrl, boolean outgoing,
                         String courierName, BigDecimal appliedToOrder) {
        Payment payment = create(orderId, PaymentType.DELIVERY, amount, receiptUrl);
        payment.setOutgoing(outgoing);
        payment.setCourierName(courierName);
        payment.setAppliedToOrder(appliedToOrder);
        payments.save(payment);
    }

    public void disbursement(Long orderId, BigDecimal amount, String receiptUrl, Long materialRequestId) {
        record(orderId, PaymentType.DISBURSEMENT, amount, receiptUrl, materialRequestId);
    }

    public void resetCustomer(Long orderId) {
        payments.deleteByOrderIdAndType(orderId, PaymentType.CUSTOMER);
        // Delivery money paid separately from the order, and courier payments, are kept.
        payments.deleteAll(payments.findByOrderIdAndType(orderId, PaymentType.DELIVERY).stream()
            .filter(p -> p.countedOnOrder().signum() > 0).toList());
    }

    private void record(Long orderId, PaymentType type, BigDecimal amount, String receiptUrl, Long materialRequestId) {
        if (amount == null || amount.signum() <= 0) return;
        Payment payment = create(orderId, type, amount, receiptUrl);
        payment.setMaterialRequestId(materialRequestId);
        payments.save(payment);
    }

    private Payment create(Long orderId, PaymentType type, BigDecimal amount, String receiptUrl) {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setType(type);
        payment.setAmount(amount);
        payment.setReceiptUrl(receiptUrl);
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            payment.setRecordedBy(staff.findByEmailIgnoreCase(authentication.getName())
                .map(Staff::getFullName).orElse(authentication.getName()));
        }
        return payment;
    }
}
