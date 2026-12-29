package com.app.production.billOfMaterials;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillOfMaterialsRepository extends JpaRepository<BillOfMaterials, Long> {
    Optional<BillOfMaterials> findByProductionOrder_Id(Long productionOrderId);
    boolean existsByProductionOrder_Id(Long productionOrderId);
}
