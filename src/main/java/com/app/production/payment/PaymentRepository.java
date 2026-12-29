package com.app.production.payment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderByCreatedAtDesc();
    List<Payment> findByOrderIdAndType(Long orderId, PaymentType type);
    void deleteByOrderIdAndType(Long orderId, PaymentType type);
}
