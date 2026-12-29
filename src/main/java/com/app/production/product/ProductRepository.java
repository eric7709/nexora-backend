package com.app.production.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface ProductRepository extends JpaRepository<Product, Long>,
    JpaSpecificationExecutor<Product> {
    java.util.List<Product> findByCategory_Id(Long categoryId);
    boolean existsByCompany_Id(Long companyId);
}
