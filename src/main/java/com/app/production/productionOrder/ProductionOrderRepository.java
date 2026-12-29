package com.app.production.productionOrder;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long>,
    JpaSpecificationExecutor<ProductionOrder> {
    boolean existsByCustomerIdAndCreatedAtAndTotal(Long customerId, java.time.LocalDateTime createdAt, java.math.BigDecimal total);

    boolean existsByCustomer_Id(Long customerId);
}
