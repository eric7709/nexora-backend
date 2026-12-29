package com.app.production.workOrder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long>, JpaSpecificationExecutor<WorkOrder> {
    boolean existsByProductionOrder_Id(Long productionOrderId);
    java.util.Optional<WorkOrder> findByProductionOrder_Id(Long productionOrderId);
}
