package com.app.production.batch;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BatchRepository extends JpaRepository<Batch, Long>, JpaSpecificationExecutor<Batch> {
    boolean existsByBatchNumber(String batchNumber);
    List<Batch> findByWorkOrder_IdOrderByIdAsc(Long workOrderId);
    List<Batch> findByProductionOrderItem_Id(Long productionOrderItemId);
}
