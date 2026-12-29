package com.app.production.materialRequest;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRequestRepository extends JpaRepository<MaterialRequest, Long> {
    List<MaterialRequest> findAllByOrderByIdDesc();
    List<MaterialRequest> findByOrderIdOrderByIdDesc(Long orderId);
}
