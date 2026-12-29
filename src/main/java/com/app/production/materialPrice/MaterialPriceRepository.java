package com.app.production.materialPrice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MaterialPriceRepository extends JpaRepository<MaterialPrice, Long> {
    Optional<MaterialPrice> findByNameIgnoreCase(String name);
}
