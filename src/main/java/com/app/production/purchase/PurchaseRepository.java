package com.app.production.purchase;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByProductionOrder_IdOrderByIdAsc(Long productionOrderId);
}
