package com.app.production.productionOrder;


import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductionOrderItemRepository extends JpaRepository<ProductionOrderItem, Long> {
    boolean existsByProduct_Id(Long productId);
}
