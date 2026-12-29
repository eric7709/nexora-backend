package com.app.production.productionOrder;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long>,
    JpaSpecificationExecutor<ProductionOrder> {
    @org.springframework.data.jpa.repository.Query("select o.orderStatus, count(o) from ProductionOrder o group by o.orderStatus")
    java.util.List<Object[]> countByStatus();

    boolean existsByCustomerIdAndCreatedAtAndTotal(Long customerId, java.time.LocalDateTime createdAt, java.math.BigDecimal total);

    boolean existsByCustomer_Id(Long customerId);
}
